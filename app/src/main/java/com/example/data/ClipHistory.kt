package com.example.data

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.mutableStateOf
import org.json.JSONArray
import org.json.JSONObject

data class Clip(val text: String, val pinned: Boolean = false)

/** The last things copied, kept only on this phone and left out of backups. */
class ClipHistory(context: Context) {
    private val app = context.applicationContext
    private val store = app.getSharedPreferences("goat_clips", Context.MODE_PRIVATE)
    val clips = mutableStateOf(load())

    /** Adds what is on the clipboard now, unless the app that copied it marked it secret. */
    fun capture() {
        runCatching {
            val manager = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val data = manager.primaryClip ?: return
            val secret = Build.VERSION.SDK_INT >= 24 &&
                data.description.extras?.getBoolean(
                    if (Build.VERSION.SDK_INT >= 33) ClipDescription.EXTRA_IS_SENSITIVE else "android.content.extra.IS_SENSITIVE",
                ) == true
            if (secret || data.itemCount == 0) return
            val text = data.getItemAt(0).coerceToText(app)?.toString()?.takeIf { it.isNotBlank() && it.length <= 5_000 } ?: return
            val pinned = clips.value.firstOrNull { it.text == text }?.pinned == true
            save(listOf(Clip(text, pinned)) + clips.value.filter { it.text != text })
        }
    }

    fun togglePin(clip: Clip) = save(clips.value.map { if (it.text == clip.text) it.copy(pinned = !it.pinned) else it })

    fun remove(clip: Clip) = save(clips.value.filter { it.text != clip.text })

    fun clear() = save(clips.value.filter { it.pinned })

    private fun save(all: List<Clip>) {
        val kept = all.filter { it.pinned } + all.filter { !it.pinned }.take(20)
        clips.value = kept
        val array = JSONArray()
        kept.forEach { array.put(JSONObject().put("t", it.text).put("p", it.pinned)) }
        store.edit().putString("clips", array.toString()).apply()
    }

    private fun load(): List<Clip> = runCatching {
        val array = JSONArray(store.getString("clips", "[]"))
        (0 until array.length()).map { Clip(array.getJSONObject(it).getString("t"), array.getJSONObject(it).optBoolean("p")) }
    }.getOrDefault(emptyList())
}
