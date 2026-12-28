package com.example.keyboard.ui

import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GlassBackdrop
import com.example.data.GlassStyle
import com.example.data.GlassTint
import com.example.data.KeyboardSettings
import com.example.data.OneHandedMode
import com.example.data.ThemePresets
import com.example.haptics.HapticEngine
import com.example.haptics.KeyFeedbackType
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.FrostSecondary
import com.example.ui.theme.FrostTertiary
import com.example.ui.theme.ObsidianDeep
import kotlin.math.roundToInt

enum class KeyboardPanel {
    ACCOUNT,
    NONE,
    SHORTCUTS,
    RESIZE,
    THEME,
    LANGUAGES,
    CLIPBOARD,
    CURSOR,
    NUMPAD,
    SNIPPETS
}

@Composable
private fun PanelHeader(
    title: String,
    settings: KeyboardSettings,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = CrystalWhite,
            fontWeight = FontWeight.Bold
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            trailing?.invoke()
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Close, contentDescription = "Back to keys", tint = CrystalWhite, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun ShortcutsGridPanel(
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    onOpenPanel: (KeyboardPanel) -> Unit,
    onOpenSettings: () -> Unit,
    onCycleOneHand: () -> Unit,
    onCycleHaptic: () -> Unit,
    onToggleAutoCorrect: () -> Unit,
    onToggleGamingMode: () -> Unit,
    onCycleSimpleTheme: () -> Unit,
    onHideKeyboard: (() -> Unit)?,
    onClose: () -> Unit
) {
    val view = LocalView.current
    val items = listOf(
        ShortcutTileData("Settings", Icons.Default.Settings, "shortcut_settings", onClick = onOpenSettings),
        ShortcutTileData("Resize", Icons.Default.Height, "shortcut_resize", onClick = { onOpenPanel(KeyboardPanel.RESIZE) }),
        ShortcutTileData("Themes", Icons.Default.Palette, "shortcut_theme", onClick = { onOpenPanel(KeyboardPanel.THEME) }),
        ShortcutTileData("Languages", Icons.Default.Language, "shortcut_languages", onClick = { onOpenPanel(KeyboardPanel.LANGUAGES) }),
        ShortcutTileData(
            label = if (settings.gamingModeEnabled) "RGB: ON" else "Gaming RGB",
            icon = Icons.Default.SportsEsports,
            tag = "shortcut_gaming_rgb",
            active = settings.gamingModeEnabled,
            onClick = onToggleGamingMode
        ),
        ShortcutTileData(
            label = when (settings.glassStyle) {
                GlassStyle.SIMPLE_LIGHT -> "Simple Lt"
                GlassStyle.SIMPLE_DARK -> "Simple Dk"
                else -> "Simple"
            },
            icon = Icons.Default.Contrast,
            tag = "shortcut_simple_theme",
            active = settings.glassStyle == GlassStyle.SIMPLE_DARK || settings.glassStyle == GlassStyle.SIMPLE_LIGHT,
            onClick = onCycleSimpleTheme
        ),
        ShortcutTileData("Clipboard", Icons.Default.ContentPaste, "shortcut_clipboard", onClick = { onOpenPanel(KeyboardPanel.CLIPBOARD) }),
        ShortcutTileData("Cursor", Icons.Default.OpenWith, "shortcut_cursor", onClick = { onOpenPanel(KeyboardPanel.CURSOR) }),
        ShortcutTileData("Numpad", Icons.Default.Dialpad, "shortcut_numpad", onClick = { onOpenPanel(KeyboardPanel.NUMPAD) }),
        ShortcutTileData("Snippets", Icons.Default.Bolt, "shortcut_snippets", onClick = { onOpenPanel(KeyboardPanel.SNIPPETS) }),
        ShortcutTileData(
            label = "1-Hand: ${settings.oneHandedMode.label}",
            icon = Icons.Default.PhoneAndroid,
            tag = "shortcut_one_hand",
            active = settings.oneHandedMode != OneHandedMode.FULL,
            onClick = onCycleOneHand
        ),
        ShortcutTileData(
            label = settings.hapticProfile.label.substringBefore(" "),
            icon = Icons.Default.Vibration,
            tag = "shortcut_haptics",
            active = settings.hapticProfile.baseDurationMs > 0L,
            onClick = onCycleHaptic
        ),
        ShortcutTileData(
            label = if (settings.autoCorrectEnabled) "Auto: ON" else "Auto: OFF",
            icon = Icons.Default.AutoFixHigh,
            tag = "shortcut_autocorrect",
            active = settings.autoCorrectEnabled,
            onClick = onToggleAutoCorrect
        ),
        ShortcutTileData(
            label = "Hide",
            icon = Icons.Default.KeyboardHide,
            tag = "shortcut_hide",
            onClick = {
                if (onHideKeyboard != null) onHideKeyboard() else onClose()
            }
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((settings.keyHeightDp * 4.35f).dp)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianDeep.copy(alpha = 0.56f))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PanelHeader(title = "Keyboard Shortcuts", settings = settings, onBack = onClose)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.chunked(4).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { tile ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clearGlassKeySurface(
                                    tint = settings.tint,
                                    opacity = if (tile.active) 0.24f else settings.glassOpacity,
                                    borderGlow = settings.borderGlow,
                                    cornerRadius = 14.dp,
                                    pressed = false,
                                    glassStyle = if (settings.glassStyle == GlassStyle.SIMPLE_LIGHT) GlassStyle.SIMPLE_DARK else settings.glassStyle,
                                    isAccent = tile.active
                                )
                                .clickable {
                                    hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                    tile.onClick()
                                }
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                .testTag(tile.tag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tile.icon,
                                contentDescription = tile.label,
                                tint = if (tile.active) CrystalWhite else settings.tint.accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tile.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = CrystalWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    repeat(4 - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private data class ShortcutTileData(
    val label: String,
    val icon: ImageVector,
    val tag: String,
    val active: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun InlineResizePanel(
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    onClose: () -> Unit
) {
    val view = LocalView.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((settings.keyHeightDp * 4.35f).coerceAtLeast(210f).dp)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianDeep.copy(alpha = 0.62f))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        PanelHeader(
            title = "Resize & One-Handed",
            settings = settings,
            onBack = onClose,
            trailing = {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelSmall,
                    color = settings.tint.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                            onUpdateSettings {
                                it.copy(
                                    keyHeightDp = 48f,
                                    keySpacingDp = 5f,
                                    bottomLiftDp = 0f,
                                    oneHandedMode = OneHandedMode.FULL
                                )
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Height presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Compact" to 42f, "Normal" to 48f, "Tall" to 54f, "XL" to 58f).forEach { (label, h) ->
                    val selected = settings.keyHeightDp.roundToInt() == h.roundToInt()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) settings.tint.accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f))
                            .border(0.8.dp, if (selected) settings.tint.accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .clickable {
                                hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                onUpdateSettings { it.copy(keyHeightDp = h) }
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) settings.tint.accent else CrystalWhite, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // One-Handed mode switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OneHandedMode.entries.forEach { mode ->
                    val selected = settings.oneHandedMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) settings.tint.accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f))
                            .border(0.8.dp, if (selected) settings.tint.accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .clickable {
                                hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                onUpdateSettings { it.copy(oneHandedMode = mode) }
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (mode == OneHandedMode.FULL) "Full Width" else "${mode.label} Hand",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) settings.tint.accent else CrystalWhite
                        )
                    }
                }
            }

            MiniSlider("Key Height", "${settings.keyHeightDp.roundToInt()}dp", settings.keyHeightDp, 40f..60f, settings.tint.accent) { v ->
                onUpdateSettings { it.copy(keyHeightDp = v) }
            }
            MiniSlider("Key Spacing", "${settings.keySpacingDp.roundToInt()}dp", settings.keySpacingDp, 2f..8f, settings.tint.accent) { v ->
                onUpdateSettings { it.copy(keySpacingDp = v) }
            }
            MiniSlider("Bottom Lift", "${settings.bottomLiftDp.roundToInt()}dp", settings.bottomLiftDp, 0f..44f, settings.tint.accent) { v ->
                onUpdateSettings { it.copy(bottomLiftDp = v) }
            }
        }
    }
}

@Composable
fun InlineThemePanel(
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    onOpenFullCustomize: () -> Unit,
    onClose: () -> Unit
) {
    val view = LocalView.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((settings.keyHeightDp * 4.5f).coerceAtLeast(220f).dp)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianDeep.copy(alpha = 0.62f))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        PanelHeader(
            title = "Quick Glass & Theme",
            settings = settings,
            onBack = onClose,
            trailing = {
                Text(
                    text = "More →",
                    style = MaterialTheme.typography.labelSmall,
                    color = settings.tint.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                            onOpenFullCustomize()
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Quick Gaming RGB toggle bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (settings.gamingModeEnabled) Color(0xFF00F0FF).copy(alpha = 0.20f) else Color.White.copy(alpha = 0.07f))
                    .border(
                        1.dp,
                        if (settings.gamingModeEnabled) Color(0xFF00F0FF) else Color.White.copy(alpha = 0.14f),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
                        onUpdateSettings { it.copy(gamingModeEnabled = !it.gamingModeEnabled) }
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = if (settings.gamingModeEnabled) Color(0xFF00F0FF) else CrystalWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (settings.gamingModeEnabled) "Gaming RGB + Mechanical ON" else "Enable Gaming Mode (RGB + Sound)",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrystalWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = if (settings.gamingModeEnabled) "ON" else "OFF",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (settings.gamingModeEnabled) Color(0xFF00F0FF) else FrostSecondary,
                    fontWeight = FontWeight.Bold
                )
            }

            // One-tap presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ThemePresets.all.forEach { preset ->
                    val active = settings.backdrop == preset.backdrop && settings.tint == preset.tint && settings.glassStyle == preset.style
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) preset.tint.accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f))
                            .border(0.9.dp, if (active) preset.tint.accent else Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                            .clickable {
                                hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
                                onUpdateSettings {
                                    it.copy(
                                        backdrop = preset.backdrop,
                                        tint = preset.tint,
                                        glassStyle = preset.style,
                                        glassOpacity = preset.opacity,
                                        blurRadiusDp = preset.blur,
                                        borderGlow = preset.glow,
                                        keyCornerRadiusDp = preset.cornerRadius,
                                        gamingModeEnabled = when (preset.id) {
                                            "cyber_neon" -> true
                                            "simple_dark", "simple_light" -> false
                                            else -> it.gamingModeEnabled
                                        }
                                    )
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(preset.name, style = MaterialTheme.typography.labelSmall, color = CrystalWhite, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Glass styles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlassStyle.entries.forEach { style ->
                    val selected = style == settings.glassStyle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) settings.tint.accent.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.07f))
                            .border(0.8.dp, if (selected) settings.tint.accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .clickable {
                                hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                onUpdateSettings { it.copy(glassStyle = style) }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(style.label, style = MaterialTheme.typography.labelSmall, color = if (selected) settings.tint.accent else CrystalWhite)
                    }
                }
            }

            // 12 color dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassTint.entries.forEach { tint ->
                    val selected = tint == settings.tint
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(tint.accent)
                            .border(if (selected) 2.2.dp else 1.dp, if (selected) CrystalWhite else Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable {
                                hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                onUpdateSettings { it.copy(tint = tint) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Default.Check, null, tint = Color(0xFF060A14), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Wallpapers strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlassBackdrop.entries.forEach { bp ->
                    val selected = bp == settings.backdrop
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(if (selected) 2.dp else 0.8.dp, if (selected) settings.tint.accent else Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                            .clickable {
                                hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                onUpdateSettings { it.copy(backdrop = bp) }
                            }
                    ) {
                        GlassBackdropImage(backdrop = bp, blurRadiusDp = 0f, scrimAlpha = 0.08f, modifier = Modifier.fillMaxSize())
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(bp.label.substringBefore(" "), fontSize = 8.sp, color = CrystalWhite, maxLines = 1)
                        }
                    }
                }
            }

            MiniSlider("Blur", "${settings.blurRadiusDp.roundToInt()}dp", settings.blurRadiusDp, 0f..32f, settings.tint.accent) { v ->
                onUpdateSettings { it.copy(blurRadiusDp = v) }
            }
            MiniSlider("Glass Opacity", "${(settings.glassOpacity * 100).roundToInt()}%", settings.glassOpacity, 0.05f..0.52f, settings.tint.accent) { v ->
                onUpdateSettings { it.copy(glassOpacity = v) }
            }
        }
    }
}

@Composable
fun InlineClipboardPanel(
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    onPasteText: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val clipText = remember {
        try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((settings.keyHeightDp * 4.2f).dp)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianDeep.copy(alpha = 0.62f))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PanelHeader(title = "Clipboard", settings = settings, onBack = onClose)
        if (clipText == null) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("Copy any text to paste it here quickly", style = MaterialTheme.typography.bodySmall, color = FrostSecondary)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clearGlassKeySurface(
                        tint = settings.tint,
                        opacity = 0.18f,
                        borderGlow = settings.borderGlow,
                        cornerRadius = 14.dp,
                        pressed = false,
                        glassStyle = settings.glassStyle
                    )
                    .clickable {
                        hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                        onPasteText(clipText)
                        onClose()
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.ContentPaste, null, tint = settings.tint.accent, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Latest copied clip", style = MaterialTheme.typography.labelSmall, color = settings.tint.accent)
                    Text(clipText, style = MaterialTheme.typography.bodyMedium, color = CrystalWhite, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Text("Tap any clip above to paste instantly", style = MaterialTheme.typography.labelSmall, color = FrostTertiary)
    }
}

@Composable
fun InlineCursorEditPanel(
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    onEditAction: (String) -> Unit,
    onClose: () -> Unit
) {
    val view = LocalView.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((settings.keyHeightDp * 4.2f).dp)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianDeep.copy(alpha = 0.62f))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PanelHeader(title = "Text Editing & Cursor", settings = settings, onBack = onClose)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Directional arrows pad
            Column(
                modifier = Modifier.weight(1.3f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CursorButton(Icons.Default.KeyboardArrowUp, "Up", settings, hapticEngine, Modifier.fillMaxWidth(0.6f)) {
                    onEditAction("move_up")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CursorButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Left", settings, hapticEngine, Modifier.weight(1f)) {
                        onEditAction("move_left")
                    }
                    CursorButton(Icons.Default.KeyboardArrowDown, "Down", settings, hapticEngine, Modifier.weight(1f)) {
                        onEditAction("move_down")
                    }
                    CursorButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Right", settings, hapticEngine, Modifier.weight(1f)) {
                        onEditAction("move_right")
                    }
                }
            }

            // Edit actions
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EditActionPill("Select All", Icons.Default.SelectAll, settings, hapticEngine) { onEditAction("select_all") }
                EditActionPill("Copy", Icons.Default.ContentCopy, settings, hapticEngine) { onEditAction("copy") }
                EditActionPill("Cut", Icons.Default.ContentCut, settings, hapticEngine) { onEditAction("cut") }
                EditActionPill("Paste", Icons.Default.ContentPaste, settings, hapticEngine) { onEditAction("paste") }
            }
        }
    }
}

@Composable
private fun CursorButton(
    icon: ImageVector,
    cd: String,
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val view = LocalView.current
    Box(
        modifier = modifier
            .height(50.dp)
            .clearGlassKeySurface(
                tint = settings.tint,
                opacity = settings.glassOpacity + 0.06f,
                borderGlow = settings.borderGlow,
                cornerRadius = 14.dp,
                pressed = false,
                glassStyle = settings.glassStyle
            )
            .clickable {
                hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = cd, tint = CrystalWhite, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun EditActionPill(
    label: String,
    icon: ImageVector,
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    onClick: () -> Unit
) {
    val view = LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clearGlassKeySurface(
                tint = settings.tint,
                opacity = settings.glassOpacity,
                borderGlow = settings.borderGlow,
                cornerRadius = 10.dp,
                pressed = false,
                glassStyle = settings.glassStyle,
                isModifier = true
            )
            .clickable {
                hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                onClick()
            }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, null, tint = settings.tint.accent, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = CrystalWhite)
    }
}

@Composable
fun InlineNumpadPanel(
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    onCommitText: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    onClose: () -> Unit
) {
    val view = LocalView.current
    val rows = listOf(
        listOf("1", "2", "3", "-"),
        listOf("4", "5", "6", "+"),
        listOf("7", "8", "9", "BKSP"),
        listOf(".", "0", " ", "ENTER")
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((settings.keyHeightDp * 4.35f).dp)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianDeep.copy(alpha = 0.56f))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        PanelHeader(title = "Number Pad", settings = settings, onBack = onClose)
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { item ->
                    val isAccent = item == "ENTER"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clearGlassKeySurface(
                                tint = settings.tint,
                                opacity = settings.glassOpacity,
                                borderGlow = settings.borderGlow,
                                cornerRadius = settings.keyCornerRadiusDp.dp,
                                pressed = false,
                                glassStyle = settings.glassStyle,
                                isAccent = isAccent,
                                isModifier = item in setOf("-", "+", "BKSP")
                            )
                            .clickable {
                                when (item) {
                                    "BKSP" -> {
                                        hapticEngine.perform(KeyFeedbackType.DELETE_TAP, settings, view)
                                        onBackspace()
                                    }
                                    "ENTER" -> {
                                        hapticEngine.perform(KeyFeedbackType.SPACE_ENTER, settings, view)
                                        onEnter()
                                    }
                                    else -> {
                                        hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                        onCommitText(item)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when (item) {
                            "BKSP" -> Icon(Icons.AutoMirrored.Filled.Backspace, "Delete", tint = CrystalWhite, modifier = Modifier.size(18.dp))
                            "ENTER" -> Icon(Icons.AutoMirrored.Filled.KeyboardReturn, "Enter", tint = CrystalWhite, modifier = Modifier.size(19.dp))
                            " " -> Text("Space", style = MaterialTheme.typography.labelMedium, color = FrostSecondary)
                            else -> Text(item, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = CrystalWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InlineSnippetsPanel(
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    onInsert: (String) -> Unit,
    onClose: () -> Unit
) {
    val view = LocalView.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((settings.keyHeightDp * 4.2f).dp)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianDeep.copy(alpha = 0.62f))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PanelHeader(title = "Quick Snippets", settings = settings, onBack = onClose)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            settings.quickSnippets.forEach { snippet ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearGlassKeySurface(
                            tint = settings.tint,
                            opacity = settings.glassOpacity + 0.04f,
                            borderGlow = settings.borderGlow,
                            cornerRadius = 12.dp,
                            pressed = false,
                            glassStyle = settings.glassStyle
                        )
                        .clickable {
                            hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                            onInsert(snippet)
                            onClose()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(snippet, style = MaterialTheme.typography.bodyMedium, color = CrystalWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun MiniSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = CrystalWhite)
            Text(valueText, style = MaterialTheme.typography.labelSmall, color = accent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = CrystalWhite,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
            ),
            modifier = Modifier.height(28.dp)
        )
    }
}
