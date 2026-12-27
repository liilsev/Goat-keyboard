package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GlassBackdrop
import com.example.data.GlassStyle
import com.example.data.GlassTint
import com.example.data.HapticProfile
import com.example.data.KeyboardSettings
import com.example.data.LatinLayoutVariant
import com.example.data.MechanicalSoundProfile
import com.example.data.RgbEffect
import com.example.data.ThemePreset
import com.example.data.ThemePresets
import com.example.haptics.HapticEngine
import com.example.haptics.KeyFeedbackType
import com.example.keyboard.ui.GlassBackdropImage
import com.example.keyboard.ui.clearGlassCard
import com.example.keyboard.ui.clearGlassKeySurface
import com.example.keyboard.ui.keyboardKeyTextColor
import com.example.keyboard.ui.rgbColorAt
import com.example.keyboard.ui.rgbGlassDeckReflection
import com.example.keyboard.ui.rgbLegendColor
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.FrostSecondary
import com.example.ui.theme.FrostTertiary
import kotlin.math.roundToInt

private enum class CustomCategory(val label: String) {
    PRESETS("Presets"),
    GAMING("Gaming RGB"),
    GLASS("Glass"),
    COLORS("Colors"),
    WALLPAPERS("Wallpapers"),
    HAPTICS("Haptics"),
    SMART("Smart & Dict")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlassTuningScreen(
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    onApplyPreset: (ThemePreset) -> Unit,
    onSetBackdrop: (GlassBackdrop) -> Unit,
    onSetTint: (GlassTint) -> Unit,
    onSetGlassStyle: (GlassStyle) -> Unit,
    onSetOpacity: (Float) -> Unit,
    onSetBlur: (Float) -> Unit,
    onSetBorderGlow: (Float) -> Unit,
    onSetCornerRadius: (Float) -> Unit,
    onSetKeyHeight: (Float) -> Unit,
    onSetKeySpacing: (Float) -> Unit,
    onSetHapticProfile: (HapticProfile) -> Unit,
    onSetHapticStrength: (Float) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetGamingMode: (Boolean) -> Unit,
    onSetRgbEffect: (RgbEffect) -> Unit,
    onSetRgbSpeed: (Float) -> Unit,
    onSetRgbGlow: (Float) -> Unit,
    onSetMechanicalSound: (MechanicalSoundProfile) -> Unit,
    onSetNumberRow: (Boolean) -> Unit,
    onSetKeyPopup: (Boolean) -> Unit,
    onSetAutoCap: (Boolean) -> Unit,
    onSetAutoCorrect: (Boolean) -> Unit,
    onSetPredictions: (Boolean) -> Unit,
    onSetDoubleSpacePeriod: (Boolean) -> Unit,
    onSetSpaceSwipe: (Boolean) -> Unit,
    onSetLatinVariant: (LatinLayoutVariant) -> Unit,
    onAddPersonalWord: (String) -> Unit,
    onRemovePersonalWord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    var activeCategory by remember { mutableStateOf(CustomCategory.PRESETS) }
    var newDictWord by remember { mutableStateOf("") }

    val previewRgbPhase = if (settings.gamingModeEnabled && settings.rgbEffect != RgbEffect.STATIC_NEON) {
        val durationMs = (2800f / settings.rgbSpeed.coerceIn(0.4f, 2.5f)).toInt().coerceIn(850, 7000)
        val infinite = rememberInfiniteTransition(label = "preview_rgb")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "preview_rgb_phase"
        )
        p
    } else 0f

    Column(modifier = modifier.fillMaxSize()) {
        // ─── FIXED HEADER + LIVE PREVIEW ──────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Customization Center",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrystalWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${settings.glassStyle.label} · ${settings.tint.label} · ${settings.backdrop.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = settings.tint.accent
                )
            }

            // Live mini optical glass / RGB gaming keyboard preview
            val previewIsLight = settings.glassStyle == GlassStyle.SIMPLE_LIGHT && !settings.gamingModeEnabled
            val previewTextColor = if (previewIsLight) Color(0xFF111827) else CrystalWhite
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = when {
                            settings.gamingModeEnabled -> 1.8.dp
                            settings.glassStyle == GlassStyle.PRISM_IRIDESCENT -> 1.4.dp
                            else -> 1.dp
                        },
                        brush = when {
                            settings.gamingModeEnabled -> Brush.horizontalGradient(
                                listOf(
                                    rgbColorAt(settings.rgbEffect, previewRgbPhase, 0.0f, settings.tint),
                                    rgbColorAt(settings.rgbEffect, previewRgbPhase, 0.5f, settings.tint),
                                    rgbColorAt(settings.rgbEffect, previewRgbPhase, 1.0f, settings.tint)
                                )
                            )
                            settings.glassStyle == GlassStyle.PRISM_IRIDESCENT -> Brush.linearGradient(
                                listOf(Color(0xFF67E8F9), Color(0xFFC084FC), Color(0xFFFB7185), Color(0xFFFDE68A))
                            )
                            else -> Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.45f * settings.borderGlow),
                                    settings.tint.rimGlow.copy(alpha = 0.25f * settings.borderGlow)
                                )
                            )
                        },
                        shape = RoundedCornerShape(22.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                GlassBackdropImage(
                    backdrop = settings.backdrop,
                    blurRadiusDp = if (settings.gamingModeEnabled) settings.blurRadiusDp.coerceAtLeast(14f) else settings.blurRadiusDp,
                    scrimAlpha = if (settings.gamingModeEnabled) 0.16f else 0.14f,
                    modifier = Modifier.fillMaxSize()
                )
                if (settings.gamingModeEnabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .rgbGlassDeckReflection(
                                leftColor = rgbColorAt(settings.rgbEffect, previewRgbPhase, 0.12f, settings.tint),
                                centerColor = rgbColorAt(settings.rgbEffect, previewRgbPhase, 0.50f, settings.tint),
                                rightColor = rgbColorAt(settings.rgbEffect, previewRgbPhase, 0.88f, settings.tint),
                                rgbGlow = settings.rgbGlow,
                                phase = previewRgbPhase,
                                isLightSurface = settings.glassStyle == GlassStyle.SIMPLE_LIGHT
                            )
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(settings.keySpacingDp.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("G", "O", "A", "T").forEachIndexed { idx, ch ->
                        val kRgb = if (settings.gamingModeEnabled) {
                            rgbColorAt(settings.rgbEffect, previewRgbPhase, (idx + 0.5f) / 4f, settings.tint)
                        } else null
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(settings.keyHeightDp.dp)
                                .clearGlassKeySurface(
                                    tint = settings.tint,
                                    opacity = settings.glassOpacity,
                                    borderGlow = settings.borderGlow,
                                    cornerRadius = settings.keyCornerRadiusDp.dp,
                                    pressed = false,
                                    glassStyle = settings.glassStyle,
                                    isAccent = idx == 3,
                                    rgbColor = kRgb,
                                    rgbGlow = settings.rgbGlow,
                                    rgbReactiveOnly = settings.gamingModeEnabled && settings.rgbEffect == RgbEffect.REACTIVE
                                )
                                .clickable {
                                    hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ch,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (kRgb != null && settings.rgbEffect != RgbEffect.REACTIVE) {
                                    rgbLegendColor(
                                        rgbColor = kRgb,
                                        isLightSurface = settings.glassStyle == GlassStyle.SIMPLE_LIGHT
                                    )
                                } else {
                                    keyboardKeyTextColor(settings.glassStyle)
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = if (settings.gamingModeEnabled) {
                        "Gaming RGB · ${settings.rgbEffect.label} · ${settings.mechanicalSound.label}"
                    } else {
                        "Opacity ${(settings.glassOpacity * 100).roundToInt()}% · Blur ${settings.blurRadiusDp.roundToInt()}dp · Glow ${(settings.borderGlow * 100).roundToInt()}%"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = previewTextColor.copy(alpha = 0.86f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                )
            }

            // Segmented category tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CustomCategory.entries.forEach { cat ->
                    val selected = cat == activeCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) settings.tint.accent.copy(alpha = 0.26f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                1.dp,
                                if (selected) settings.tint.accent else Color.White.copy(alpha = 0.14f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                activeCategory = cat
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("custom_tab_${cat.name.lowercase()}")
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) settings.tint.accent else CrystalWhite,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // ─── CATEGORY CONTENT ─────────────────────────────────
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeCategory) {
                CustomCategory.PRESETS -> {
                    item {
                        SectionCard(title = "One-Tap Glass Themes", settings = settings) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                ThemePresets.all.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { preset ->
                                            val active = settings.backdrop == preset.backdrop &&
                                                settings.tint == preset.tint &&
                                                settings.glassStyle == preset.style
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(104.dp)
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .border(
                                                        width = if (active) 2.dp else 0.9.dp,
                                                        color = if (active) preset.tint.accent else Color.White.copy(alpha = 0.18f),
                                                        shape = RoundedCornerShape(18.dp)
                                                    )
                                                    .clickable {
                                                        hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
                                                        onApplyPreset(preset)
                                                    }
                                                    .testTag("preset_${preset.id}")
                                            ) {
                                                GlassBackdropImage(
                                                    backdrop = preset.backdrop,
                                                    blurRadiusDp = 12f,
                                                    scrimAlpha = 0.22f,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                Row(
                                                    modifier = Modifier
                                                        .align(Alignment.TopCenter)
                                                        .padding(top = 12.dp, start = 10.dp, end = 10.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    listOf("A", "S", "D").forEach { k ->
                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(30.dp)
                                                                .clearGlassKeySurface(
                                                                    tint = preset.tint,
                                                                    opacity = preset.opacity,
                                                                    borderGlow = preset.glow,
                                                                    cornerRadius = (preset.cornerRadius * 0.65f).dp,
                                                                    pressed = false,
                                                                    glassStyle = preset.style
                                                                ),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = k,
                                                                fontSize = 11.sp,
                                                                color = keyboardKeyTextColor(preset.style),
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }
                                                    }
                                                }
                                                Column(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomStart)
                                                        .fillMaxWidth()
                                                        .background(Color.Black.copy(alpha = 0.52f))
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = preset.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = if (active) preset.tint.accent else CrystalWhite,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        text = preset.subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = FrostSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                CustomCategory.GAMING -> {
                    item {
                        SectionCard(title = "Gaming Mode RGB Engine", settings = settings) {
                            GlassToggleRow(
                                title = "Enable RGB Lighting + Switch Sound",
                                subtitle = "60fps animated RGB glow & mechanical audio",
                                checked = settings.gamingModeEnabled,
                                accent = if (settings.gamingModeEnabled) rgbColorAt(settings.rgbEffect, previewRgbPhase, 0.5f, settings.tint) else settings.tint.accent,
                                onCheckedChange = {
                                    hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings.copy(gamingModeEnabled = it), view)
                                    onSetGamingMode(it)
                                }
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                RgbEffect.entries.forEach { effect ->
                                    val selected = effect == settings.rgbEffect
                                    val swatchColor = rgbColorAt(effect, previewRgbPhase, 0.5f, settings.tint)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (selected) swatchColor.copy(alpha = 0.18f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                width = if (selected) 1.3.dp else 0.7.dp,
                                                color = if (selected) swatchColor else Color.White.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                                onSetRgbEffect(effect)
                                                if (!settings.gamingModeEnabled) onSetGamingMode(true)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .testTag("rgb_effect_${effect.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.sweepGradient(
                                                        listOf(
                                                            rgbColorAt(effect, previewRgbPhase, 0.0f, settings.tint),
                                                            rgbColorAt(effect, previewRgbPhase, 0.5f, settings.tint),
                                                            rgbColorAt(effect, previewRgbPhase, 1.0f, settings.tint)
                                                        )
                                                    )
                                                )
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(effect.label, style = MaterialTheme.typography.titleSmall, color = CrystalWhite, fontWeight = FontWeight.SemiBold)
                                            Text(effect.subtitle, style = MaterialTheme.typography.bodySmall, color = FrostSecondary)
                                        }
                                        if (selected) {
                                            Icon(Icons.Default.Check, null, tint = swatchColor)
                                        }
                                    }
                                }
                            }

                            GlassSliderRow("RGB Wave Speed", "${"%.1f".format(settings.rgbSpeed)}x", settings.rgbSpeed, 0.4f..2.5f, settings.tint.accent, onSetRgbSpeed)
                            GlassSliderRow("RGB Glow Intensity", "${(settings.rgbGlow * 100).roundToInt()}%", settings.rgbGlow, 0.25f..1.0f, settings.tint.accent, onSetRgbGlow)
                        }
                    }

                    item {
                        SectionCard(title = "Mechanical Switch Sound (Tap to Test)", settings = settings) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                MechanicalSoundProfile.entries.forEach { profile ->
                                    val selected = profile == settings.mechanicalSound
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (selected) settings.tint.accent.copy(alpha = 0.20f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                width = if (selected) 1.3.dp else 0.7.dp,
                                                color = if (selected) settings.tint.accent else Color.White.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                onSetMechanicalSound(profile)
                                                hapticEngine.playSwitchPreview(profile)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 11.dp)
                                            .testTag("switch_sound_${profile.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (profile == MechanicalSoundProfile.LASER_SCI_FI) Icons.Default.SportsEsports else Icons.Default.GraphicEq,
                                            contentDescription = null,
                                            tint = if (selected) settings.tint.accent else FrostSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(profile.label, style = MaterialTheme.typography.titleSmall, color = CrystalWhite, fontWeight = FontWeight.SemiBold)
                                            Text(profile.subtitle, style = MaterialTheme.typography.bodySmall, color = FrostSecondary)
                                        }
                                        if (selected) {
                                            Icon(Icons.Default.Check, null, tint = settings.tint.accent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                CustomCategory.GLASS -> {
                    item {
                        SectionCard(title = "Glass Material Style", settings = settings) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                GlassStyle.entries.forEach { style ->
                                    val selected = style == settings.glassStyle
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                if (selected) settings.tint.accent.copy(alpha = 0.16f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                width = if (selected) 1.3.dp else 0.7.dp,
                                                color = if (selected) settings.tint.accent else Color.White.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable {
                                                hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                                onSetGlassStyle(style)
                                            }
                                            .padding(10.dp)
                                            .testTag("style_${style.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(62.dp)
                                                .height(40.dp)
                                                .clearGlassKeySurface(
                                                    tint = settings.tint,
                                                    opacity = settings.glassOpacity,
                                                    borderGlow = settings.borderGlow,
                                                    cornerRadius = settings.keyCornerRadiusDp.dp,
                                                    pressed = false,
                                                    glassStyle = style
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Aa",
                                                color = keyboardKeyTextColor(style),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = style.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = CrystalWhite,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = style.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = FrostSecondary
                                            )
                                        }
                                        if (selected) {
                                            Icon(Icons.Default.Check, null, tint = settings.tint.accent)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SectionCard(title = "Optical Glass Sliders", settings = settings) {
                            GlassSliderRow("Clear ↔ Frosted Opacity", "${(settings.glassOpacity * 100).roundToInt()}%", settings.glassOpacity, 0.05f..0.52f, settings.tint.accent, onSetOpacity)
                            GlassSliderRow("Backdrop Blur Radius", "${settings.blurRadiusDp.roundToInt()} dp", settings.blurRadiusDp, 0f..32f, settings.tint.accent, onSetBlur)
                            GlassSliderRow("Specular Rim Glow", "${(settings.borderGlow * 100).roundToInt()}%", settings.borderGlow, 0.15f..1.0f, settings.tint.accent, onSetBorderGlow)
                            GlassSliderRow("Key Corner Radius", "${settings.keyCornerRadiusDp.roundToInt()} dp", settings.keyCornerRadiusDp, 4f..22f, settings.tint.accent, onSetCornerRadius)
                            GlassSliderRow("Key Height", "${settings.keyHeightDp.roundToInt()} dp", settings.keyHeightDp, 42f..56f, settings.tint.accent, onSetKeyHeight)
                            GlassSliderRow("Key Spacing", "${settings.keySpacingDp.roundToInt()} dp", settings.keySpacingDp, 2f..8f, settings.tint.accent, onSetKeySpacing)
                        }
                    }
                }

                CustomCategory.COLORS -> {
                    item {
                        SectionCard(title = "Refraction Color Themes (12)", settings = settings) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                GlassTint.entries.chunked(3).forEach { rowTints ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowTints.forEach { tint ->
                                            val selected = tint == settings.tint
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(
                                                        if (selected) tint.accent.copy(alpha = 0.22f)
                                                        else Color.White.copy(alpha = 0.05f)
                                                    )
                                                    .border(
                                                        width = if (selected) 1.5.dp else 0.7.dp,
                                                        color = if (selected) tint.accent else Color.White.copy(alpha = 0.12f),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                    .clickable {
                                                        hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                                        onSetTint(tint)
                                                    }
                                                    .padding(vertical = 12.dp)
                                                    .testTag("tint_${tint.id}"),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(tint.accent)
                                                        .border(
                                                            width = if (selected) 2.5.dp else 1.dp,
                                                            color = if (selected) CrystalWhite else Color.White.copy(alpha = 0.25f),
                                                            shape = CircleShape
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (selected) {
                                                        Icon(Icons.Default.Check, null, tint = Color(0xFF060A14), modifier = Modifier.size(18.dp))
                                                    }
                                                }
                                                Text(
                                                    text = tint.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) CrystalWhite else FrostSecondary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                CustomCategory.WALLPAPERS -> {
                    item {
                        SectionCard(title = "Art & Live Mesh Wallpapers (${GlassBackdrop.entries.size})", settings = settings) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                GlassBackdrop.entries.chunked(3).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowItems.forEach { backdrop ->
                                            val selected = backdrop == settings.backdrop
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.84f)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .border(
                                                        width = if (selected) 2.dp else 0.8.dp,
                                                        color = if (selected) settings.tint.accent else Color.White.copy(alpha = 0.16f),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                    .clickable {
                                                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                                        onSetBackdrop(backdrop)
                                                    }
                                                    .testTag("backdrop_${backdrop.id}")
                                            ) {
                                                GlassBackdropImage(
                                                    backdrop = backdrop,
                                                    blurRadiusDp = 0f,
                                                    scrimAlpha = 0.08f,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomCenter)
                                                        .fillMaxWidth()
                                                        .background(Color.Black.copy(alpha = 0.54f))
                                                        .padding(vertical = 5.dp, horizontal = 4.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = backdrop.label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) settings.tint.accent else CrystalWhite,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                if (selected) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(6.dp)
                                                            .size(20.dp)
                                                            .clip(CircleShape)
                                                            .background(settings.tint.accent),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(Icons.Default.Check, null, tint = Color(0xFF060A14), modifier = Modifier.size(13.dp))
                                                    }
                                                }
                                            }
                                        }
                                        repeat(3 - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                CustomCategory.HAPTICS -> {
                    item {
                        SectionCard(title = "Haptic Feedback Engine", settings = settings) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HapticProfile.entries.forEach { profile ->
                                    val selected = profile == settings.hapticProfile
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (selected) settings.tint.accent.copy(alpha = 0.18f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                width = if (selected) 1.2.dp else 0.7.dp,
                                                color = if (selected) settings.tint.accent else Color.White.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                onSetHapticProfile(profile)
                                                hapticEngine.perform(
                                                    KeyFeedbackType.SPACE_ENTER,
                                                    settings.copy(hapticProfile = profile),
                                                    view
                                                )
                                            }
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                            .testTag("haptic_${profile.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Vibration,
                                                contentDescription = null,
                                                tint = if (selected) settings.tint.accent else FrostSecondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(profile.label, style = MaterialTheme.typography.titleSmall, color = CrystalWhite, fontWeight = FontWeight.SemiBold)
                                                Text(profile.subtitle, style = MaterialTheme.typography.bodySmall, color = FrostSecondary)
                                            }
                                        }
                                        Text(
                                            text = if (profile == HapticProfile.OFF) "0ms" else "${profile.baseDurationMs}ms",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) settings.tint.accent else FrostTertiary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                GlassSliderRow("Vibration Strength", "${(settings.hapticStrength * 100).roundToInt()}%", settings.hapticStrength, 0.1f..1.0f, settings.tint.accent, onSetHapticStrength)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .clearGlassKeySurface(
                                            tint = settings.tint,
                                            opacity = 0.22f,
                                            borderGlow = settings.borderGlow,
                                            cornerRadius = 16.dp,
                                            pressed = false,
                                            glassStyle = settings.glassStyle,
                                            isAccent = true
                                        )
                                        .clickable {
                                            hapticEngine.perform(KeyFeedbackType.LONG_PRESS, settings, view)
                                        }
                                        .testTag("haptic_test_pad"),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.TouchApp, null, tint = CrystalWhite, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Tap to Test Haptic Pulse", style = MaterialTheme.typography.labelLarge, color = CrystalWhite)
                                }

                                GlassToggleRow("Subtle Key Sound", "Play soft click alongside haptics", settings.soundEnabled, settings.tint.accent, onSetSound)
                            }
                        }
                    }
                }

                CustomCategory.SMART -> {
                    item {
                        SectionCard(title = "Auto-Correction & Localized Intelligence", settings = settings) {
                            GlassToggleRow("Auto-Correction", "Fix typos & restore accents on Space", settings.autoCorrectEnabled, settings.tint.accent, onSetAutoCorrect)
                            GlassToggleRow("Smart Predictions", "Next-word & phrase suggestions", settings.predictionsEnabled, settings.tint.accent, onSetPredictions)
                            GlassToggleRow("Auto-Capitalize", "Capitalize first letter of sentences", settings.autoCapitalize, settings.tint.accent, onSetAutoCap)
                            GlassToggleRow("Double-Space Period", "Insert period after two quick spaces", settings.doubleSpacePeriod, settings.tint.accent, onSetDoubleSpacePeriod)
                            GlassToggleRow("Number Row (Localized)", "Show script-native digits above keys", settings.showNumberRow, settings.tint.accent, onSetNumberRow)
                            GlassToggleRow("Key Preview Popup", "Floating glass lens on key press", settings.showKeyPopup, settings.tint.accent, onSetKeyPopup)
                            GlassToggleRow("Spacebar Swipe Switch", "Swipe ‹ › to change language", settings.spaceSwipeLangSwitch, settings.tint.accent, onSetSpaceSwipe)
                        }
                    }

                    item {
                        SectionCard(title = "Global Latin Layout Variant", settings = settings) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LatinLayoutVariant.entries.forEach { variant ->
                                    val selected = variant == settings.latinLayoutVariant
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (selected) settings.tint.accent.copy(alpha = 0.22f)
                                                else Color.White.copy(alpha = 0.06f)
                                            )
                                            .border(
                                                1.dp,
                                                if (selected) settings.tint.accent else Color.White.copy(alpha = 0.14f),
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                                onSetLatinVariant(variant)
                                            }
                                            .padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = variant.label.substringBefore(" /"),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) settings.tint.accent else CrystalWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = variant.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FrostSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SectionCard(title = "Personal Dictionary", settings = settings) {
                            Text(
                                text = "Words here are suggested as you type and never auto-corrected.",
                                style = MaterialTheme.typography.bodySmall,
                                color = FrostSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newDictWord,
                                    onValueChange = { newDictWord = it },
                                    singleLine = true,
                                    placeholder = { Text("Add custom word…", color = FrostTertiary) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = settings.tint.accent,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                                        focusedTextColor = CrystalWhite,
                                        unfocusedTextColor = CrystalWhite,
                                        cursorColor = settings.tint.accent
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("personal_dict_input")
                                )
                                Button(
                                    onClick = {
                                        val clean = newDictWord.trim()
                                        if (clean.isNotEmpty()) {
                                            hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                            onAddPersonalWord(clean)
                                            newDictWord = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = settings.tint.accent,
                                        contentColor = Color(0xFF060A14)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add word")
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                settings.personalDictionary.forEach { word ->
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(settings.tint.accent.copy(alpha = 0.16f))
                                            .border(0.8.dp, settings.tint.rimGlow.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                            .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(word, style = MaterialTheme.typography.bodySmall, color = CrystalWhite)
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove $word",
                                            tint = FrostSecondary,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(18.dp)
                                                .clickable {
                                                    hapticEngine.perform(KeyFeedbackType.DELETE_TAP, settings, view)
                                                    onRemovePersonalWord(word)
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    settings: KeyboardSettings,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearGlassCard(
                tint = settings.tint,
                opacity = 0.10f,
                borderGlow = settings.borderGlow * 0.85f,
                cornerRadius = 22.dp
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = CrystalWhite,
            fontWeight = FontWeight.SemiBold
        )
        content()
    }
}

@Composable
private fun GlassSliderRow(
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = CrystalWhite.copy(alpha = 0.90f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = CrystalWhite,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
            )
        )
    }
}

@Composable
private fun GlassToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = CrystalWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = FrostSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF060A14),
                checkedTrackColor = accent,
                uncheckedThumbColor = FrostSecondary,
                uncheckedTrackColor = Color.White.copy(alpha = 0.10f),
                uncheckedBorderColor = Color.White.copy(alpha = 0.22f)
            )
        )
    }
}
