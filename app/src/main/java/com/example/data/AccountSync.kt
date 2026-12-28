package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.security.MessageDigest

enum class AccountStatus { CHECKING, NOT_INSTALLED, OUTDATED, SIGNED_OUT, NEEDS_APPROVAL, REVOKED, CONNECTED, OFF }

data class AccountState(
    val status: AccountStatus = AccountStatus.CHECKING,
    val email: String = "",
    val lastBackupAt: Long = 0L,
    val error: String = "",
)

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
        shared.value = AccountState(status, email, last)
        if (status != AccountStatus.CONNECTED) return

        val account = reply?.getString("account").orEmpty()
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
        const val ENABLED = "enabled"
        const val MERGED_ACCOUNT = "merged_account"
        const val LAST_HASH = "last_hash"
        const val LAST_AT = "last_at"
    }
}
