package com.example.ime

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast

/** An invisible page that opens the phone's "speak now" box and passes the words back. */
class VoiceActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return
        val ask = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, intent.getStringExtra(LANGUAGE))
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(ask, 1)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, VoiceInput.NO_VOICE, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    @Deprecated("The framework Activity has no newer way")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (resultCode == RESULT_OK && !words.isNullOrBlank()) {
            VoiceInput.deliver(intent.getStringExtra(TARGET).orEmpty(), words)
        }
        finish()
    }

    companion object {
        const val LANGUAGE = "language"
        const val TARGET = "target"
    }
}
