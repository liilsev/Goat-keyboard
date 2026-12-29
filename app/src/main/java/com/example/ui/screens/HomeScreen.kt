package com.example.ui.screens

import android.text.format.DateUtils
import com.example.ime.ScreenColorService
import androidx.lifecycle.compose.LifecycleResumeEffect
import android.provider.Settings
import android.os.Build
import android.content.Intent
import android.widget.Toast
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.MainActivity
import com.example.data.AccountState
import com.example.data.AccountStatus
import com.example.data.AccountSync
import com.example.data.ClipHistory
import com.example.data.KeyboardSettings
import com.example.data.RgbEffect
import com.example.haptics.HapticEngine
import com.example.ime.ImeActivationState
import com.example.ime.ImeStatusHelper
import com.example.keyboard.ui.AccountDetails
import com.example.keyboard.ui.GoatGlassKeyboard
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.EmeraldFrost
import com.example.ui.theme.FrostSecondary
import com.example.ui.theme.FrostTertiary
import kotlinx.coroutines.launch

/** The first screen: setup, account, RGB and the everyday switches. */
@Composable
fun HomeScreen(
    settings: KeyboardSettings,
    imeStatus: ImeActivationState,
    account: AccountSync,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    onOpenThemes: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Text("Goat Keyboard", style = MaterialTheme.typography.displaySmall, color = CrystalWhite)
            Text(
                if (imeStatus == ImeActivationState.ACTIVE_DEFAULT) "Ready. It is your keyboard." else "Two steps to start typing.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (imeStatus == ImeActivationState.ACTIVE_DEFAULT) EmeraldFrost else FrostSecondary,
            )
        }
        if (imeStatus != ImeActivationState.ACTIVE_DEFAULT) SetupCard(imeStatus)
        val voiceFirst = MainActivity.voiceRequested.value
        if (voiceFirst) VoiceCard()
        AccountCard(account, settings)
        RgbCard(settings, onUpdateSettings)
        TryCard()
        TypingCard(settings, onUpdateSettings)
        if (!voiceFirst) VoiceCard()
        SnippetCard(settings, onUpdateSettings)
        ClipboardCard()
        HomeCard("Look") {
            SwitchRow(
                "Chameleon",
                "The keyboard takes the colour of the app you are typing in.",
                settings.chameleon,
            ) { on -> onUpdateSettings { it.copy(chameleon = on) } }
            if (settings.chameleon) ScreenMatchRow(settings, onUpdateSettings)
            SwitchRow(
                "Transparent blur background",
                "See the app behind the keyboard. Blur needs Android 12 or newer and can be off in battery saver.",
                settings.transparentBlur,
            ) { on -> onUpdateSettings { it.copy(transparentBlur = on) } }
        }
        OutlinedButton(onClick = onOpenThemes, modifier = Modifier.fillMaxWidth()) { Text("Themes, size and sound") }
        Text(
            "Word lists for suggestions come from FrequencyWords by Hermit Dave (CC BY-SA 4.0), built from OpenSubtitles.",
            style = MaterialTheme.typography.bodySmall,
            color = FrostTertiary,
        )
        Spacer(Modifier.height(8.dp))
    }
}

private fun openAccessibility(context: Context) {
    runCatching {
        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        Toast.makeText(context, "Turn on \"Goat chameleon colours\"", Toast.LENGTH_LONG).show()
    }
}

/** The second chameleon mode: colours from inside the app, which needs an Accessibility permission. */
@Composable
private fun ScreenMatchRow(settings: KeyboardSettings, onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit) {
    val context = LocalContext.current
    if (Build.VERSION.SDK_INT < 30) return
    var allowed by remember { mutableStateOf(ScreenColorService.isOn) }
    var asking by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        allowed = ScreenColorService.isOn
        onPauseOrDispose { }
    }
    SwitchRow(
        "Read colours inside the app",
        "Off: follows the app's icon. On: matches what's on the screen.",
        settings.chameleonScreen,
    ) { on ->
        onUpdateSettings { it.copy(chameleonScreen = on) }
        asking = on && !ScreenColorService.isOn
    }
    if (settings.chameleonScreen && !allowed) {
        Hint("Waiting for the Accessibility permission, so it still follows the icon.")
        Hint("If Android says the setting is restricted: open App info for Goat Keyboard, tap ⋮, then Allow restricted settings.")
        OutlinedButton(onClick = { openAccessibility(context) }) { Text("Accessibility settings") }
    }
    if (asking) {
        AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text("Open Accessibility?") },
            text = {
                Text(
                    "Turn on \"Goat chameleon colours\" there. Android will warn that it can see your screen: " +
                        "it keeps only one colour from the strip above the keys, and saves or sends nothing.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    asking = false
                    openAccessibility(context)
                }) { Text("Open") }
            },
            dismissButton = {
                TextButton(onClick = {
                    asking = false
                    onUpdateSettings { it.copy(chameleonScreen = false) }
                }) { Text("Not now") }
            },
        )
    }
}

@Composable
internal fun HomeCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.055f))
            .border(1.dp, Color.White.copy(alpha = 0.09f), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = CrystalWhite)
        content()
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = FrostSecondary)
}

@Composable
private fun SetupCard(status: ImeActivationState) {
    val context = LocalContext.current
    HomeCard("Set up") {
        val enabled = status != ImeActivationState.DISABLED
        Hint("1. Turn Goat Keyboard on in Android settings.")
        if (enabled) {
            Text("Done", color = EmeraldFrost, style = MaterialTheme.typography.labelLarge)
        } else {
            Button(onClick = { ImeStatusHelper.openImeSettings(context) }, modifier = Modifier.testTag("home_enable")) {
                Text("Turn on")
            }
        }
        Hint("2. Choose it as your keyboard.")
        Button(onClick = { ImeStatusHelper.showImePicker(context) }, enabled = enabled, modifier = Modifier.testTag("home_select")) {
            Text("Choose keyboard")
        }
    }
}

@Composable
private fun AccountCard(account: AccountSync, settings: KeyboardSettings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state: AccountState by account.state.collectAsState()
    var backup by remember { mutableStateOf(account.enabled) }
    val approve = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        scope.launch { account.sync() }
    }
    fun manage() {
        runCatching { context.startActivity(account.manageIntent()) }
    }
    HomeCard("Goat Account") {
        when (state.status) {
            AccountStatus.CHECKING -> Hint("Looking for your account…")
            AccountStatus.NOT_INSTALLED -> Hint("Install the Goat Account app to keep your themes, words and snippets safe.")
            AccountStatus.OUTDATED -> Hint("Update the Goat Account app to link this keyboard.")
            AccountStatus.SIGNED_OUT -> {
                Hint("Sign in once in Goat Account and this keyboard links by itself.")
                Button(onClick = ::manage) { Text("Sign in") }
            }
            AccountStatus.NEEDS_APPROVAL -> {
                Hint("This build is not signed with the Goat key, so Goat Account asks once.")
                Button(onClick = { runCatching { approve.launch(account.approvalIntent()) } }) { Text("Link") }
            }
            AccountStatus.REVOKED -> {
                Hint("You removed this keyboard's access in Goat Account.")
                OutlinedButton(onClick = ::manage) { Text("Manage account") }
            }
            AccountStatus.CONNECTED, AccountStatus.OFF -> {
                AccountDetails(state, settings.tint.accent, CrystalWhite)
                if (state.lastBackupAt > 0L) {
                    Hint("Backed up ${DateUtils.getRelativeTimeSpanString(state.lastBackupAt)}")
                }
                SwitchRow("Back up this keyboard", "Themes, settings, words and snippets. Never what you type.", backup) {
                    backup = it
                    account.enabled = it
                    scope.launch { account.sync() }
                }
                OutlinedButton(onClick = ::manage) { Text("Manage account") }
            }
        }
        if (state.error.isNotEmpty()) {
            Text(state.error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun RgbCard(settings: KeyboardSettings, update: ((KeyboardSettings) -> KeyboardSettings) -> Unit) {
    val context = LocalContext.current
    val haptics = remember { HapticEngine(context.applicationContext) }
    HomeCard("RGB") {
        SwitchRow("Key lighting", "Light under every key", settings.gamingModeEnabled) { on ->
            update { it.copy(gamingModeEnabled = on) }
        }
        if (settings.gamingModeEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RgbEffect.entries.forEach { effect ->
                    val selected = effect == settings.rgbEffect
                    Text(
                        effect.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color(0xFF07090F) else CrystalWhite,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) settings.tint.accent else Color.White.copy(alpha = 0.08f))
                            .clickable { update { it.copy(rgbEffect = effect) } }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("home_rgb_${effect.id}"),
                    )
                }
            }
            Hint(settings.rgbEffect.subtitle)
            LabeledSlider("Speed", settings.rgbSpeed, 0.4f..2.5f) { value -> update { it.copy(rgbSpeed = value) } }
            LabeledSlider("Brightness", settings.rgbGlow, 0.25f..1f) { value -> update { it.copy(rgbGlow = value) } }
            // The real keyboard, so what you see is what you type on. Tap it to try the touch effects.
            GoatGlassKeyboard(
                settings = settings.copy(bottomLiftDp = 0f, keyHeightDp = 42f, predictionsEnabled = false),
                hapticEngine = haptics,
                currentToken = "",
                onCommitText = {},
                onCommitSuggestion = {},
                onBackspace = {},
                onEnter = {},
                onSwitchLanguage = {},
                showInternalBackdrop = false,
            )
        }
    }
}

@Composable
private fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    // Saved when the finger lifts, so dragging stays smooth.
    var dragged by remember(value) { mutableStateOf(value) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = FrostSecondary, modifier = Modifier.padding(end = 12.dp))
        Slider(value = dragged, onValueChange = { dragged = it }, onValueChangeFinished = { onChange(dragged) }, valueRange = range)
    }
}

@Composable
private fun TryCard() {
    var text by remember { mutableStateOf("") }
    HomeCard("Try it") {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text("Type or swipe here") },
            modifier = Modifier.fillMaxWidth().testTag("home_try"),
        )
    }
}

@Composable
private fun TypingCard(settings: KeyboardSettings, update: ((KeyboardSettings) -> KeyboardSettings) -> Unit) {
    HomeCard("Typing") {
        SwitchRow("Swipe typing", "Slide over the letters. English, French and Arabic.", settings.swipeTyping) { on ->
            update { it.copy(swipeTyping = on) }
        }
        SwitchRow("Auto-correct", "Fix mistakes on space. Backspace undoes.", settings.autoCorrectEnabled) { on ->
            update { it.copy(autoCorrectEnabled = on) }
        }
        SwitchRow("Double-space period", "Tap space twice to insert a period and a space.", settings.doubleSpacePeriod) { on ->
            update { it.copy(doubleSpacePeriod = on) }
        }
        SwitchRow("Suggestions", "Words above the keys", settings.predictionsEnabled) { on ->
            update { it.copy(predictionsEnabled = on) }
        }
        SwitchRow("Tunisian Arabizi", "Knows words like 3aslema, chnowa, barcha", settings.arabizi) { on ->
            update { it.copy(arabizi = on) }
        }
        SwitchRow("Number row", "Numbers above the letters", settings.showNumberRow) { on ->
            update { it.copy(showNumberRow = on) }
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = CrystalWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = FrostTertiary)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SnippetCard(settings: KeyboardSettings, update: ((KeyboardSettings) -> KeyboardSettings) -> Unit) {
    var draft by remember { mutableStateOf("") }
    HomeCard("Snippets") {
        Hint("Sentences you type often, one tap away on the keyboard.")
        settings.quickSnippets.forEach { snippet ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(snippet, style = MaterialTheme.typography.bodyMedium, color = CrystalWhite, modifier = Modifier.weight(1f))
                IconButton(onClick = { update { it.copy(quickSnippets = it.quickSnippets - snippet) } }) {
                    Icon(Icons.Default.Close, "Delete snippet", tint = FrostSecondary)
                }
            }
        }
        OutlinedTextField(
            value = draft,
            // "|" separates saved snippets.
            onValueChange = { draft = it.replace("|", "") },
            placeholder = { Text("New snippet") },
            modifier = Modifier.fillMaxWidth().testTag("home_snippet"),
        )
        TextButton(
            enabled = draft.isNotBlank(),
            onClick = {
                val added = draft.trim()
                update { it.copy(quickSnippets = it.quickSnippets + added) }
                draft = ""
            },
        ) { Text("Add") }
    }
}

@Composable
private fun ClipboardCard() {
    val context = LocalContext.current
    var cleared by remember { mutableStateOf(false) }
    HomeCard("Clipboard") {
        Hint("The keyboard keeps your last 20 copies on this phone only. Passwords marked secret are skipped.")
        OutlinedButton(onClick = {
            ClipHistory(context).clear()
            cleared = true
        }) { Text(if (cleared) "Cleared" else "Clear history (keeps pinned)") }
    }
}
