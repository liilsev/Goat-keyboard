package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.FrostSecondary
import com.example.ui.theme.FrostTertiary
import com.example.voice.VoiceModels

/** Microphone permission and the speech downloads for Goat voice typing. */
@Composable
fun VoiceCard() {
    val context = LocalContext.current
    var allowed by remember {
        mutableStateOf(context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }
    var deleted by remember { mutableIntStateOf(0) }
    HomeCard("Voice typing") {
        Text(
            "Hold the . key and talk. It works offline and your voice stays on the phone. " +
                "Download each language once, on Wi-Fi if you can.",
            style = MaterialTheme.typography.bodyMedium,
            color = FrostSecondary,
        )
        if (!allowed) {
            Button(onClick = { ask.launch(Manifest.permission.RECORD_AUDIO) }) { Text("Allow the microphone") }
        }
        VoiceModels.all.forEach { model ->
            val percent = VoiceModels.progress[model.language]
            // Reading both makes the row redraw after a download or a delete.
            val ready = deleted >= 0 && percent == null && VoiceModels.isReady(context, model)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(model.title, style = MaterialTheme.typography.titleMedium, color = CrystalWhite)
                    Text(
                        when {
                            percent != null -> "Downloading $percent%"
                            ready -> "Ready"
                            else -> "${model.sizeMb} MB"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = FrostTertiary,
                    )
                }
                when {
                    percent != null -> TextButton(onClick = { VoiceModels.cancel(model) }) { Text("Cancel") }
                    ready -> TextButton(onClick = {
                        VoiceModels.delete(context, model)
                        deleted++
                    }) { Text("Delete") }
                    else -> OutlinedButton(onClick = { VoiceModels.download(context, model) }) { Text("Download") }
                }
            }
            if (percent != null) LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
            VoiceModels.problems[model.language]?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
