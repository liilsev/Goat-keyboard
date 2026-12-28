package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.security.MessageDigest

enum class AccountStatus { CHECKING, NOT_INSTALLED, OUTDATED, SIGNED_OUT, NEEDS_APPROVAL, REVOKED, CONNECTED, OFF }

/** What the account app lets this keyboard show about its owner. */
class AccountProfile(
    val name: String,
    val handle: String,
    val number: Long,
    val phone: String,
    val bio: String,
    val createdAt: Long,
    val avatar: ByteArray?,
)

data class AccountState(
    val status: AccountStatus = AccountStatus.CHECKING,
    val email: String = "",
    val lastBackupAt: Long = 0L,
    val error: String = "",
    val profile: AccountProfile? = null,
) {
    val signedIn: Boolean get() = status == AccountStatus.CONNECTED || status == AccountStatus.OFF
}

/**
 * Keeps themes, settings, personal words and snippets in the user's Goat account,
 * through the Goat Account app. Typed text and the clipboard are never sent.
 */
class AccountSync(private val context: Context) {
    private val store = context.getSharedPreferences("goat_account_sync", Context.MODE_PRIVATE)
    private val preferences = KeyboardPreferencesRepository(context)

    val state = shared.asStateFlow()

    var enabled: Boolean
        get() = store.getBoolean(ENABLED, true)
        set(value) {
            store.edit().putBoolean(ENABLED, value).apply()
        }

    fun approvalIntent(): Intent = Intent(ACTION_APPROVE).setPackage(ACCOUNT_PACKAGE)

    /** The account app has no launcher icon, so this is how it is opened. */
    fun manageIntent(): Intent = Intent(ACTION_MANAGE).setPackage(ACCOUNT_PACKAGE)

    /** At most once a minute: called every time the keyboard closes. */
    suspend fun syncIfStale() {
        if (System.currentTimeMillis() - lastRun > 60_000L) sync()
    }

    suspend fun sync() = withContext(Dispatchers.IO) {
        lock.withLock {
            lastRun = System.currentTimeMillis()
            runCatching { syncLocked() }.onFailure {
                shared.value = shared.value.copy(error = it.message ?: "Backup failed")
            }
        }
        Unit
    }

    private suspend fun syncLocked() {
        val last = store.getLong(LAST_AT, 0L)
        if (context.packageManager.resolveContentProvider(AUTHORITY, 0)?.packageName != ACCOUNT_PACKAGE) {
            store.edit().remove(PROFILE).apply()
            shared.value = AccountState(AccountStatus.NOT_INSTALLED, lastBackupAt = last)
            return
        }
        val reply = call(METHOD_STATUS)
        val status = when (reply?.getString("state")) {
            null -> AccountStatus.OUTDATED
            "signed_out" -> AccountStatus.SIGNED_OUT
            "needs_approval" -> AccountStatus.NEEDS_APPROVAL
            "revoked" -> AccountStatus.REVOKED
            else -> if (enabled) AccountStatus.CONNECTED else AccountStatus.OFF
        }
        val email = reply?.getString("email").orEmpty()
        val account = reply?.getString("account").orEmpty()
        val signedIn = status == AccountStatus.CONNECTED || status == AccountStatus.OFF
        // The last profile is shown at once, then refreshed.
        val known = if (signedIn) cachedProfile(account) else null
        if (!signedIn) store.edit().remove(PROFILE).apply()
        shared.value = AccountState(status, email, last, profile = known)
        if (!signedIn) return
        fetchProfile(account)?.let { shared.value = shared.value.copy(profile = it) }
        if (status != AccountStatus.CONNECTED) return

        if (store.getString(MERGED_ACCOUNT, null) != account) {
            checked(call(METHOD_LOAD)).getByteArray("data")?.let {
                preferences.importRaw(JSONObject(it.decodeToString()).getJSONObject("settings"))
            }
            store.edit().putString(MERGED_ACCOUNT, account).remove(LAST_HASH).apply()
        }

        val data = JSONObject().put("version", 1).put("settings", preferences.exportRaw()).toString().toByteArray()
        val hash = account + MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }
        if (hash != store.getString(LAST_HASH, null)) {
            checked(call(METHOD_SAVE, Bundle().apply { putByteArray("data", data) }))
            val now = System.currentTimeMillis()
            store.edit().putString(LAST_HASH, hash).putLong(LAST_AT, now).apply()
            shared.value = shared.value.copy(lastBackupAt = now)
        }
    }

    private fun fetchProfile(account: String): AccountProfile? {
        val reply = runCatching { call(METHOD_PROFILE) }.getOrNull()
        if (reply?.getBoolean("ok") != true) return null
        val person = AccountProfile(
            name = reply.getString("display_name").orEmpty(),
            handle = reply.getString("goat_handle").orEmpty(),
            number = reply.getLong("user_number"),
            phone = reply.getString("phone").orEmpty(),
            bio = reply.getString("bio").orEmpty(),
            createdAt = reply.getLong("created_at"),
            avatar = reply.getByteArray("avatar"),
        )
        val json = JSONObject().put("account", account).put("name", person.name).put("handle", person.handle)
            .put("number", person.number).put("phone", person.phone).put("bio", person.bio).put("created", person.createdAt)
        person.avatar?.let { json.put("avatar", Base64.encodeToString(it, Base64.NO_WRAP)) }
        store.edit().putString(PROFILE, json.toString()).apply()
        return person
    }

    private fun cachedProfile(account: String): AccountProfile? = runCatching {
        val json = JSONObject(store.getString(PROFILE, null) ?: return null)
        if (json.getString("account") != account) return null
        AccountProfile(
            name = json.getString("name"),
            handle = json.getString("handle"),
            number = json.getLong("number"),
            phone = json.getString("phone"),
            bio = json.getString("bio"),
            createdAt = json.getLong("created"),
            avatar = json.optString("avatar").takeIf { it.isNotEmpty() }?.let { Base64.decode(it, Base64.NO_WRAP) },
        )
    }.getOrNull()

    private fun call(method: String, extras: Bundle? = null): Bundle? =
        context.contentResolver.call(Uri.parse("content://$AUTHORITY"), method, null, extras)

    private fun checked(reply: Bundle?): Bundle {
        check(reply?.getBoolean("ok") == true) { reply?.getString("error") ?: "Goat Account did not answer" }
        return reply!!
    }

    private companion object {
        /** One state and one lock for the keyboard and the app, which share a process. */
        val shared = MutableStateFlow(AccountState())
        val lock = Mutex()
        var lastRun = 0L

        const val ACCOUNT_PACKAGE = "com.goat.account"
        const val AUTHORITY = "$ACCOUNT_PACKAGE.provider"
        const val ACTION_APPROVE = "com.goat.account.action.APPROVE_BACKUP"
        const val ACTION_MANAGE = "com.goat.account.action.MANAGE"
        const val METHOD_STATUS = "backup_status"
        const val METHOD_SAVE = "backup_save"
        const val METHOD_LOAD = "backup_load"
        const val METHOD_PROFILE = "backup_profile"
        const val PROFILE = "profile"
        const val ENABLED = "enabled"
        const val MERGED_ACCOUNT = "merged_account"
        const val LAST_HASH = "last_hash"
        const val LAST_AT = "last_at"
    }
}
