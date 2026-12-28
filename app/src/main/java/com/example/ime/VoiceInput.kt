package com.example.ime

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.mutableStateOf
import com.example.MainActivity

/** Voice typing through the phone's own speech service. */
class VoiceInput(private val context: Context, private val onText: (String) -> Unit) {
    /** What to show while listening or after a problem; empty when idle. */
    val status = mutableStateOf("")
    private var recognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var heard = ""
    private var finishing = false

    // Some speech services never say they are done, so silence ends it here.
    private val timeUp = Runnable { finish() }
    private val clearStatus = Runnable { status.value = "" }

    fun toggle(language: String) {
        if (recognizer != null) {
            finish()
            return
        }
        handler.removeCallbacks(clearStatus)
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            context.startActivity(
                Intent(context, MainActivity::class.java)
                    .putExtra(MainActivity.ASK_MICROPHONE, true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            )
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            show("No speech service on this phone")
            return
        }
        val speech = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = speech
        speech.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                status.value = "Listening… tap here to stop"
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val text = first(partialResults) ?: return
                if (text == heard) return
                heard = text
                status.value = text
                if (!finishing) waitFor(3_000)
            }
            override fun onResults(results: Bundle?) {
                deliver(first(results) ?: heard)
            }
            override fun onError(error: Int) {
                if (heard.isNotEmpty()) deliver(heard) else {
                    stop()
                    show(problem(error))
                }
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                if (!finishing) waitFor(3_000)
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        heard = ""
        finishing = false
        status.value = "Starting…"
        waitFor(8_000)
        speech.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true),
        )
    }

    private fun first(bundle: Bundle?): String? =
        bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.takeIf { it.isNotBlank() }

    /** Asks for the words so far; if the service stays silent, uses what was already heard. */
    private fun finish() {
        val speech = recognizer ?: return
        if (finishing) {
            deliver(heard)
            return
        }
        finishing = true
        status.value = "Finishing…"
        speech.runCatching { stopListening() }
        waitFor(2_500)
    }

    private fun deliver(text: String) {
        stop()
        if (text.isNotEmpty()) onText(text) else show("Did not catch that")
    }

    private fun waitFor(millis: Long) {
        handler.removeCallbacks(timeUp)
        handler.postDelayed(timeUp, millis)
    }

    private fun show(message: String) {
        status.value = message
        handler.removeCallbacks(clearStatus)
        handler.postDelayed(clearStatus, 3_000)
    }

    private fun problem(error: Int) = when (error) {
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Voice typing needs internet"
        SpeechRecognizer.ERROR_AUDIO -> "The microphone is busy"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Allow the microphone for your speech app"
        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Did not catch that"
        // 12 and 13 are the language errors added in Android 12.
        12, 13 -> "Voice typing does not have this language"
        else -> "Voice typing failed (error $error)"
    }

    fun stop() {
        handler.removeCallbacks(timeUp)
        handler.removeCallbacks(clearStatus)
        recognizer?.runCatching { destroy() }
        recognizer = null
        heard = ""
        status.value = ""
    }
}
