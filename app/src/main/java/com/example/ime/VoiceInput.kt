package com.example.ime

import android.content.ActivityNotFoundException
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.mutableStateOf

/**
 * Voice typing is left to the phone, which records and recognises better than a keyboard can.
 * Its voice keyboard is used when there is one, otherwise its "speak now" box.
 */
class VoiceInput(private val service: InputMethodService) {
    /** A short note when voice typing cannot start; empty otherwise. */
    val status = mutableStateOf("")
    private val handler = Handler(Looper.getMainLooper())
    private val clearStatus = Runnable { status.value = "" }

    fun start(language: String, targetPackage: String) {
        if (switchToVoiceKeyboard()) return
        try {
            service.startActivity(
                Intent(service, VoiceActivity::class.java)
                    .putExtra(VoiceActivity.LANGUAGE, language)
                    .putExtra(VoiceActivity.TARGET, targetPackage)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
            )
        } catch (e: ActivityNotFoundException) {
            show(NO_VOICE)
        }
    }

    /** Google voice typing and the like show their own microphone and switch back when done. */
    private fun switchToVoiceKeyboard(): Boolean {
        if (Build.VERSION.SDK_INT < 28) return false
        val manager = service.getSystemService(InputMethodManager::class.java) ?: return false
        for (method in manager.enabledInputMethodList) {
            if (method.packageName == service.packageName) continue
            val voice = manager.getEnabledInputMethodSubtypeList(method, true).firstOrNull { it.mode == "voice" }
                ?: continue
            if (runCatching { service.switchInputMethod(method.id, voice) }.isSuccess) return true
        }
        return false
    }

    fun show(message: String) {
        status.value = message
        handler.removeCallbacks(clearStatus)
        handler.postDelayed(clearStatus, 4_000)
    }

    fun clear() {
        handler.removeCallbacks(clearStatus)
        status.value = ""
    }

    companion object {
        const val NO_VOICE = "No voice typing found: turn on Google voice typing"

        /** Words from the "speak now" box, waiting for the text box to come back. */
        private var waiting: Triple<String, String, Long>? = null

        fun deliver(targetPackage: String, words: String) {
            waiting = Triple(targetPackage, words, SystemClock.elapsedRealtime())
        }

        /** The words meant for [targetPackage], handed out once and only while still fresh. */
        fun take(targetPackage: String): String? {
            val (target, words, at) = waiting ?: return null
            if (target != targetPackage) return null
            waiting = null
            return words.takeIf { SystemClock.elapsedRealtime() - at < 60_000 }
        }
    }
}
