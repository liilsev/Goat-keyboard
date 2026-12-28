package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HapticProfile
import com.example.data.KeyboardSettings
import com.example.haptics.HapticEngine
import com.example.haptics.KeyFeedbackType
import com.example.ime.ImeActivationState
import com.example.ime.ImeStatusHelper
import com.example.keyboard.LanguageRegistry
import com.example.keyboard.ui.GoatGlassKeyboard
import com.example.keyboard.ui.clearGlassCard
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.EmeraldFrost
import com.example.ui.theme.FrostSecondary
import com.example.ui.theme.FrostTertiary

@Composable
fun StudioPlaygroundScreen(
    settings: KeyboardSettings,
    playgroundText: String,
    currentToken: String,
    imeStatus: ImeActivationState,
    hapticEngine: HapticEngine,
    onCommitText: (String) -> Unit,
    onCommitSuggestion: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    onClearText: () -> Unit,
    onSamplePhrase: () -> Unit,
    onSwitchLanguage: (String) -> Unit,
    onCycleBackdrop: () -> Unit,
    onCycleHaptic: () -> Unit,
    onOpenGlassTab: () -> Unit,
    onOpenLanguagesTab: () -> Unit,
    modifier: Modifier = Modifier,
    previousWord: String = "",
    onSwipeWord: ((String) -> Unit)? = null,
    lastAutoCorrection: Pair<String, String>? = null,
    onUpdateSettings: (((KeyboardSettings) -> KeyboardSettings) -> Unit)? = null,
    onEditAction: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val view = LocalView.current
    val activeLang = remember(settings.activeLanguageCode) {
        LanguageRegistry.getByCode(settings.activeLanguageCode)
    }

    val cursorTransition = rememberInfiniteTransition(label = "cursor_blink")
    val cursorAlpha by cursorTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(560),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ─── TOP GLASS HEADER ──────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 4.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrystalWhite,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val statusColor = when (imeStatus) {
                        ImeActivationState.ACTIVE_DEFAULT -> EmeraldFrost
                        ImeActivationState.ENABLED_NOT_DEFAULT -> settings.tint.accent
                        ImeActivationState.DISABLED -> FrostSecondary
                    }
                    val statusText = when (imeStatus) {
                        ImeActivationState.ACTIVE_DEFAULT -> stringResource(R.string.ime_status_enabled)
                        ImeActivationState.ENABLED_NOT_DEFAULT -> stringResource(R.string.ime_status_ready)
                        ImeActivationState.DISABLED -> stringResource(R.string.ime_status_disabled)
                    }
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable {
                            hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                            when (imeStatus) {
                                ImeActivationState.DISABLED -> ImeStatusHelper.openImeSettings(context)
                                ImeActivationState.ENABLED_NOT_DEFAULT -> ImeStatusHelper.showImePicker(context)
                                ImeActivationState.ACTIVE_DEFAULT -> onOpenLanguagesTab()
                            }
                        }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                    onClick = {
                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                        onCycleBackdrop()
                    },
                    modifier = Modifier.testTag("studio_cycle_backdrop_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = stringResource(R.string.cd_backdrop_cycle),
                        tint = settings.tint.accent
                    )
                }
                IconButton(
                    onClick = {
                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                        onOpenLanguagesTab()
                    },
                    modifier = Modifier.testTag("studio_open_languages_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = stringResource(R.string.cd_switch_language),
                        tint = CrystalWhite
                    )
                }
            }
        }

        // ─── CLEAR GLASS LIVE TYPING PLAYGROUND ────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clearGlassCard(
                    tint = settings.tint,
                    opacity = (settings.glassOpacity * 0.92f).coerceIn(0.06f, 0.34f),
                    borderGlow = settings.borderGlow,
                    cornerRadius = 24.dp
                )
                .padding(14.dp)
                .testTag("playground_glass_card")
        ) {
            // Card top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(settings.tint.accent.copy(alpha = 0.18f))
                            .border(0.8.dp, settings.tint.rimGlow.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${activeLang.nativeName}${if (activeLang.isRtl) " · RTL" else ""}",
                            style = MaterialTheme.typography.labelMedium,
                            color = settings.tint.accent,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "${playgroundText.length} ch",
                        style = MaterialTheme.typography.labelSmall,
                        color = FrostTertiary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                            onSamplePhrase()
                        },
                        modifier = Modifier.testTag("playground_sample_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Try sample phrase",
                            tint = settings.tint.accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Goat Keyboard", playgroundText))
                            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("playground_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_text),
                            tint = CrystalWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            hapticEngine.perform(KeyFeedbackType.DELETE_TAP, settings, view)
                            onClearText()
                        },
                        modifier = Modifier.testTag("playground_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_clear_text),
                            tint = CrystalWhite.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Editable preview output honoring RTL scripts
            val direction = if (activeLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopStart
                ) {
                    if (playgroundText.isEmpty()) {
                        Text(
                            text = stringResource(R.string.placeholder_type_here),
                            style = MaterialTheme.typography.titleLarge,
                            color = FrostSecondary.copy(alpha = 0.65f),
                            lineHeight = 28.sp
                        )
                    } else {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = playgroundText,
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp, lineHeight = 30.sp),
                                color = CrystalWhite,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(24.dp)
                                    .alpha(cursorAlpha)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(settings.tint.accent)
                            )
                        }
                    }
                }
            }

            // Bottom subtle hint row inside card
            if (lastAutoCorrection != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Auto-corrected \"${lastAutoCorrection.first}\" → \"${lastAutoCorrection.second}\" · Backspace to undo",
                    style = MaterialTheme.typography.bodySmall,
                    color = settings.tint.accent
                )
            } else if (activeLang.inputHint != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${activeLang.englishName} · ${activeLang.inputHint} engine active",
                    style = MaterialTheme.typography.bodySmall,
                    color = FrostSecondary.copy(alpha = 0.78f)
                )
            }
        }

        // ─── QUICK TACTILE / GLASS PILL BAR ────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickGlassChip(
                icon = Icons.Default.SportsEsports,
                label = if (settings.gamingModeEnabled) "RGB: ON" else "RGB Gaming",
                accent = if (settings.gamingModeEnabled) Color(0xFF00F0FF) else CrystalWhite,
                onClick = {
                    val next = !settings.gamingModeEnabled
                    hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings.copy(gamingModeEnabled = next), view)
                    onUpdateSettings?.invoke { it.copy(gamingModeEnabled = next) }
                }
            )
            QuickGlassChip(
                icon = Icons.Default.BlurOn,
                label = "Blur ${settings.blurRadiusDp.toInt()}dp",
                accent = settings.tint.accent,
                onClick = {
                    hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                    onOpenGlassTab()
                }
            )
            QuickGlassChip(
                icon = Icons.Default.Vibration,
                label = settings.hapticProfile.label,
                accent = if (settings.hapticProfile == HapticProfile.OFF) FrostTertiary else settings.tint.accent,
                onClick = {
                    onCycleHaptic()
                }
            )
            QuickGlassChip(
                icon = Icons.Default.Language,
                label = "${settings.enabledLanguageCodes.size}/${LanguageRegistry.totalCount} langs",
                accent = settings.tint.accent,
                onClick = {
                    hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                    onOpenLanguagesTab()
                }
            )
            QuickGlassChip(
                icon = Icons.Default.Keyboard,
                label = if (imeStatus == ImeActivationState.ACTIVE_DEFAULT) "IME Active" else "Set System IME",
                accent = if (imeStatus == ImeActivationState.ACTIVE_DEFAULT) EmeraldFrost else CrystalWhite,
                onClick = {
                    hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                    if (imeStatus == ImeActivationState.DISABLED) {
                        ImeStatusHelper.openImeSettings(context)
                    } else {
                        ImeStatusHelper.showImePicker(context)
                    }
                }
            )
        }

        // ─── LIVE CLEAR GLASS & BLUR KEYBOARD ──────────────────
        GoatGlassKeyboard(
            onSwipeWord = onSwipeWord,
            settings = settings,
            hapticEngine = hapticEngine,
            currentToken = currentToken,
            onCommitText = onCommitText,
            onCommitSuggestion = onCommitSuggestion,
            onBackspace = onBackspace,
            onEnter = onEnter,
            onSwitchLanguage = onSwitchLanguage,
            onOpenLanguageManager = onOpenLanguagesTab,
            previousWord = previousWord,
            onUpdateSettings = onUpdateSettings,
            onOpenSettings = onOpenGlassTab,
            onEditAction = onEditAction,
            showInternalBackdrop = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .testTag("studio_live_keyboard")
        )
    }
}

@Composable
private fun QuickGlassChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = CrystalWhite,
            maxLines = 1
        )
    }
}
