package com.example.ime

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateOf
import com.example.MainActivity
import com.example.voice.VoiceModel
import com.example.voice.VoiceModels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService

/**
 * Goat's own voice typing. The microphone is read and understood on the phone itself,
 * so no other app is needed and no sound leaves it.
 */
class VoiceInput(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onText: (String) -> Unit,
) {
    /** What to show while listening or after a problem; empty when idle. */
    val status = mutableStateOf("")
    private val handler = Handler(Looper.getMainLooper())
    private var loading: Job? = null
    private var service: SpeechService? = null
    private var recognizer: Recognizer? = null
    private var model: Pair<String, Model>? = null

    private val quiet = Runnable { finish() }
    private val clearStatus = Runnable { status.value = "" }
    private val forgetModel = Runnable {
        model?.second?.close()
        model = null
    }

    private val busy get() = loading?.isActive == true || service != null

    fun toggle(language: String) {
        if (busy) {
            if (service != null) finish() else stop()
            return
        }
        val wanted = VoiceModels.forLanguage(language)
        when {
            wanted == null -> show("Voice typing has English, French and Arabic")
            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED ->
                openSetup()
            !VoiceModels.isReady(context, wanted) -> openSetup()
            else -> load(wanted)
        }
    }

    /** The keyboard cannot ask for the microphone or show a download, so the app does. */
    private fun openSetup() {
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.SET_UP_VOICE, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
    }

    private fun load(wanted: VoiceModel) {
        handler.removeCallbacks(clearStatus)
        handler.removeCallbacks(forgetModel)
        status.value = "Getting ready…"
        loading = scope.launch {
            val ready = model?.takeIf { it.first == wanted.file }?.second ?: withContext(Dispatchers.Default) {
                runCatching { Model(VoiceModels.folder(context, wanted).absolutePath) }.getOrNull()
            }
            if (ready == null) {
                show("The voice model is damaged: delete it and download it again")
                return@launch
            }
            if (model?.second !== ready) model?.second?.close()
            model = wanted.file to ready
            // Closed or cancelled while the model was loading.
            if (status.value.isEmpty()) return@launch
            listen(ready)
        }
    }

    private fun listen(ready: Model) {
        try {
            val words = Recognizer(ready, SAMPLE_RATE)
            recognizer = words
            val speech = SpeechService(words, SAMPLE_RATE)
            service = speech
            speech.startListening(object : RecognitionListener {
                override fun onPartialResult(hypothesis: String?) {
                    val text = read(hypothesis, "partial")
                    if (text.isEmpty() || service !== speech || text == status.value) return
                    status.value = text
                    stopAfter(QUIET_MS)
                }

                // A pause in speech: type that sentence and keep listening.
                override fun onResult(hypothesis: String?) {
                    val text = read(hypothesis, "text")
                    if (text.isEmpty() || service !== speech) return
                    onText(text)
                    status.value = LISTENING
                    stopAfter(QUIET_MS)
                }

                override fun onFinalResult(hypothesis: String?) {
                    val text = read(hypothesis, "text")
                    if (text.isNotEmpty()) onText(text)
                }

                override fun onError(exception: Exception?) {
                    stop()
                    show("The microphone is busy")
                }

                override fun onTimeout() = Unit
            })
            status.value = LISTENING
            stopAfter(FIRST_WORDS_MS)
        } catch (e: Exception) {
            stop()
            show("The microphone is busy")
        }
    }

    private fun read(hypothesis: String?, key: String): String =
        runCatching { JSONObject(hypothesis.orEmpty()).optString(key) }.getOrDefault("").trim()

    private fun stopAfter(millis: Long) {
        handler.removeCallbacks(quiet)
        handler.postDelayed(quiet, millis)
    }

    /** Stops listening and types whatever was still being worked out. */
    private fun finish() {
        val speech = service ?: return
        val words = recognizer
        handler.removeCallbacks(quiet)
        speech.stop()
        // The last words arrive on the main thread; tidy up after them.
        handler.post {
            speech.shutdown()
            words?.close()
            if (service === speech) {
                service = null
                recognizer = null
                status.value = ""
                handler.postDelayed(forgetModel, KEEP_MODEL_MS)
            }
        }
    }

    private fun show(message: String) {
        status.value = message
        handler.removeCallbacks(clearStatus)
        handler.postDelayed(clearStatus, 4_000)
    }

    /** Drops everything, typing nothing more: the text box is gone. */
    fun stop() {
        handler.removeCallbacks(quiet)
        handler.removeCallbacks(clearStatus)
        status.value = ""
        service?.let {
            it.cancel()
            it.shutdown()
            recognizer?.close()
        }
        service = null
        recognizer = null
        handler.removeCallbacks(forgetModel)
        handler.postDelayed(forgetModel, KEEP_MODEL_MS)
    }

    fun release() {
        loading?.cancel()
        stop()
        handler.removeCallbacks(forgetModel)
        // A model still loading is left for the system to reclaim.
        forgetModel.run()
    }

    private companion object {
        const val SAMPLE_RATE = 16000f
        const val LISTENING = "Listening… tap here to stop"
        const val FIRST_WORDS_MS = 8_000L
        const val QUIET_MS = 5_000L
        const val KEEP_MODEL_MS = 60_000L
    }
}
