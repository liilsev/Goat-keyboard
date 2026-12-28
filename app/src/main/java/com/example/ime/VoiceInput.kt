package com.example.ime

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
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

    fun toggle(language: String) {
        if (recognizer != null) {
            stop()
            return
        }
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            context.startActivity(
                Intent(context, MainActivity::class.java)
                    .putExtra(MainActivity.ASK_MICROPHONE, true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            )
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            status.value = "No speech service on this phone"
            return
        }
        val speech = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = speech
        speech.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.value = "Listening… tap the mic to stop" }
            override fun onPartialResults(partialResults: Bundle?) {
                first(partialResults)?.let { status.value = it }
            }
            override fun onResults(results: Bundle?) {
                first(results)?.let(onText)
                stop()
            }
            override fun onError(error: Int) {
                stop()
                status.value = "Did not catch that"
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        status.value = "Starting…"
        speech.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true),
        )
    }

    private fun first(bundle: Bundle?): String? =
        bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.takeIf { it.isNotBlank() }

    fun stop() {
        recognizer?.runCatching { destroy() }
        recognizer = null
        status.value = ""
    }
}
