package com.example.keyboard.ui

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.data.GlassBackdrop
import com.example.data.GlassStyle
import com.example.data.GlassTint
import com.example.data.RgbEffect
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.ObsidianVoid
import kotlin.math.PI
import kotlin.math.sin

/** Set while chameleon mode is painting the keys in the current app's colour. */
val LocalAppColor = staticCompositionLocalOf<Color?> { null }

/** The exact colour read from the screen; the keys are shades of it. */
val LocalScreenColor = staticCompositionLocalOf<Color?> { null }

fun keyboardKeyTextColor(style: GlassStyle): Color =
    if (style.isLightText) CrystalWhite else Color(0xFF111827)

fun rgbLegendColor(
    rgbColor: Color,
    pressed: Boolean = false,
    isLightSurface: Boolean = false
): Color = if (isLightSurface) {
    lerp(rgbColor, Color(0xFF0F172A), if (pressed) 0.10f else 0.26f)
} else {
    lerp(rgbColor, Color.White, if (pressed) 0.48f else 0.22f)
}

fun rgbColorAt(
    effect: RgbEffect,
    phase: Float,
    keyPosX: Float,
    tint: GlassTint
): Color {
    val p = ((phase % 1f) + 1f) % 1f
    val x = keyPosX.coerceIn(0f, 1f)
    return when (effect) {
        RgbEffect.WAVE -> {
            val hue = ((x * 260f) + (p * 360f)) % 360f
            Color.hsv(hue, 0.90f, 1.0f)
        }
        RgbEffect.BREATHING -> {
            val hue = (p * 360f) % 360f
            val pulse = 0.72f + 0.28f * ((sin(p * 2f * PI.toFloat()) + 1f) * 0.5f)
            Color.hsv(hue, 0.88f, pulse)
        }
        RgbEffect.CYBER_PULSE -> {
            val t = (sin((p + x * 0.45f) * 2f * PI.toFloat()) + 1f) * 0.5f
            lerp(Color(0xFF00F0FF), Color(0xFFFF2BD6), t)
        }
        RgbEffect.REACTIVE -> {
            val hue = ((x * 220f) + (p * 360f)) % 360f
            Color.hsv(hue, 0.92f, 1.0f)
        }
        RgbEffect.STATIC_NEON -> tint.accent
        else -> Color.hsv(((x * 300f) + (p * 360f)) % 360f, 0.90f, 1.0f)
    }
}

@Composable
fun GlassBackdropImage(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    blurRadiusDp: Float = 0f,
    scrimAlpha: Float = 0.18f
) {
    val blurMod = if (blurRadiusDp > 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(
            radius = blurRadiusDp.dp,
            edgeTreatment = BlurredEdgeTreatment.Rectangle
        )
    } else {
        Modifier
    }

    val isLightBackdrop = backdrop == GlassBackdrop.SIMPLE_SNOW
    Box(modifier = modifier.background(if (isLightBackdrop) Color(0xFFE9EDF5) else ObsidianVoid)) {
        val drawableRes = backdrop.drawableRes
        if (drawableRes != null) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(drawableRes)
            } else null

            AsyncImage(
                model = drawableRes,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurMod)
            )
        } else {
            // Live procedural multi-stop GPU mesh gradient wallpaper with glowing orbs
            ProceduralMeshWallpaper(
                backdrop = backdrop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurMod)
            )
        }

        val fallbackFrost = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && blurRadiusDp > 1f) {
            (blurRadiusDp / 32f) * 0.28f
        } else {
            0f
        }
        if (isLightBackdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = (scrimAlpha * 0.25f).coerceIn(0f, 0.14f)))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = (scrimAlpha + fallbackFrost).coerceIn(0f, 0.72f)),
                                ObsidianVoid.copy(alpha = (scrimAlpha * 0.60f + fallbackFrost * 0.55f).coerceIn(0f, 0.62f)),
                                ObsidianVoid.copy(alpha = (scrimAlpha + 0.14f + fallbackFrost).coerceIn(0f, 0.80f))
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun ProceduralMeshWallpaper(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier
) {
    val bg = backdrop.gradientColors.ifEmpty { listOf(ObsidianVoid, Color(0xFF0E1629)) }
    val orbs = backdrop.orbColors.ifEmpty { listOf(Color(0xFF38BDF8), Color(0xFFC084FC)) }

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = bg,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
        val c1 = orbs.getOrElse(0) { Color.Cyan }
        val c2 = orbs.getOrElse(1) { Color.Magenta }
        val c3 = orbs.getOrElse(2) { c1 }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c1.copy(alpha = 0.62f), c1.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(size.width * 0.18f, size.height * 0.24f),
                radius = size.maxDimension * 0.56f
            ),
            radius = size.maxDimension * 0.56f,
            center = Offset(size.width * 0.18f, size.height * 0.24f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c2.copy(alpha = 0.56f), c2.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(size.width * 0.86f, size.height * 0.58f),
                radius = size.maxDimension * 0.54f
            ),
            radius = size.maxDimension * 0.54f,
            center = Offset(size.width * 0.86f, size.height * 0.58f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c3.copy(alpha = 0.48f), c3.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(size.width * 0.36f, size.height * 0.84f),
                radius = size.maxDimension * 0.48f
            ),
            radius = size.maxDimension * 0.48f,
            center = Offset(size.width * 0.36f, size.height * 0.84f)
        )
    }
}

fun Modifier.clearGlassCard(
    tint: GlassTint,
    opacity: Float = 0.12f,
    borderGlow: Float = 0.65f,
    cornerRadius: Dp = 20.dp,
    shape: Shape = RoundedCornerShape(cornerRadius)
): Modifier = composed {
    val rimAlphaTop = (0.48f * borderGlow).coerceIn(0.08f, 0.78f)
    val rimAlphaBottom = (0.18f * borderGlow).coerceIn(0.04f, 0.40f)
    val fillTop = tint.glassWash.copy(alpha = (opacity * 1.15f).coerceIn(0.04f, 0.52f))
    val fillBottom = Color(0xFF0A1120).copy(alpha = (opacity * 0.9f + 0.14f).coerceIn(0.12f, 0.68f))

    this
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(fillTop, tint.glassWash.copy(alpha = opacity * 0.45f), fillBottom),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = rimAlphaTop),
                    tint.rimGlow.copy(alpha = rimAlphaTop * 0.45f),
                    Color.White.copy(alpha = 0.06f),
                    tint.rimGlow.copy(alpha = rimAlphaBottom)
                ),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = shape
        )
}

fun Modifier.clearGlassKeySurface(
    tint: GlassTint,
    opacity: Float,
    borderGlow: Float,
    cornerRadius: Dp,
    pressed: Boolean,
    glassStyle: GlassStyle = GlassStyle.CRYSTAL,
    isAccent: Boolean = false,
    isModifier: Boolean = false,
    rgbColor: Color? = null,
    rgbGlow: Float = 0.90f,
    rgbReactiveOnly: Boolean = false
): Modifier = composed {
    val app = LocalAppColor.current
    val screen = LocalScreenColor.current
    val shape = RoundedCornerShape(cornerRadius)
    val safeOpacity = opacity.coerceIn(0.04f, 0.56f)
    val isFlatSimple = glassStyle == GlassStyle.SIMPLE_DARK || glassStyle == GlassStyle.SIMPLE_LIGHT
    val showRgbGlow = rgbColor != null && (!rgbReactiveOnly || pressed || isAccent)

    val (topColor, bottomColor) = when {
        showRgbGlow && rgbColor != null -> {
            val g = rgbGlow.coerceIn(0.25f, 1.0f)
            if (glassStyle == GlassStyle.SIMPLE_LIGHT) {
                val baseFill = if (pressed) rgbColor.copy(alpha = 0.44f * g)
                else if (isAccent) rgbColor.copy(alpha = 0.30f * g)
                else Color(0xFFFFFFFF).copy(alpha = 0.78f)
                Pair(baseFill, if (pressed) rgbColor.copy(alpha = 0.30f * g) else rgbColor.copy(alpha = 0.16f * g))
            } else {
                // Translucent smoked crystal glass so blurred wallpaper + RGB underglow refract through keys
                val baseFill = when {
                    pressed -> lerp(rgbColor, Color.White, 0.20f).copy(alpha = (0.48f * g).coerceIn(0.24f, 0.68f))
                    isAccent -> rgbColor.copy(alpha = (0.34f * g).coerceIn(0.18f, 0.50f))
                    isModifier -> Color(0xFF0D1222).copy(alpha = 0.52f)
                    else -> Color(0xFF101628).copy(alpha = 0.42f)
                }
                val glowTint = when {
                    pressed -> rgbColor.copy(alpha = (0.40f * g).coerceIn(0.18f, 0.58f))
                    isAccent -> rgbColor.copy(alpha = (0.20f * g).coerceIn(0.10f, 0.34f))
                    else -> rgbColor.copy(alpha = (0.20f * g).coerceIn(0.08f, 0.34f))
                }
                Pair(baseFill, glowTint)
            }
        }
        rgbColor != null && rgbReactiveOnly -> {
            // Smoked reflective glass keycap until tapped in Reactive Hit RGB mode
            if (glassStyle == GlassStyle.SIMPLE_LIGHT) {
                Pair(Color(0xFFFFFFFF).copy(alpha = 0.80f), Color(0xFFEFF3F9).copy(alpha = 0.68f))
            } else {
                Pair(Color(0xFF141926).copy(alpha = 0.52f), Color(0xFF090C14).copy(alpha = 0.66f))
            }
        }
        screen != null -> {
            val accent = app ?: tint.accent
            val other = if (screen.luminance() > 0.4f) Color.Black else Color.White
            val fill = when {
                pressed -> accent.copy(alpha = 0.50f)
                isAccent -> accent.copy(alpha = 0.90f)
                isModifier -> lerp(screen, other, 0.14f)
                else -> lerp(screen, other, 0.08f)
            }
            Pair(fill, fill)
        }
        glassStyle == GlassStyle.MIDNIGHT -> {
            val accent = app ?: tint.accent
            val (top, bottom) = when {
                pressed -> accent.copy(alpha = 0.55f) to accent.copy(alpha = 0.38f)
                isAccent -> accent.copy(alpha = 0.92f) to accent.copy(alpha = 0.70f)
                app != null && isModifier -> lerp(app, Color.Black, 0.68f) to lerp(app, Color.Black, 0.72f)
                app != null -> lerp(app, Color.Black, 0.48f) to lerp(app, Color.Black, 0.56f)
                isModifier -> Color(0xFF191D28) to Color(0xFF141822)
                else -> Color(0xFF2B3142) to Color(0xFF222737)
            }
            Pair(top, bottom)
        }
        glassStyle == GlassStyle.SIMPLE_DARK -> {
            val fill = when {
                pressed && isAccent -> tint.accent.copy(alpha = 0.90f)
                pressed -> Color(0xFF3A3F4B)
                isAccent -> tint.accent.copy(alpha = 0.78f)
                isModifier -> Color(0xFF1A1D24)
                else -> Color(0xFF262A34)
            }
            Pair(fill, fill)
        }
        glassStyle == GlassStyle.SIMPLE_LIGHT -> {
            val fill = when {
                pressed && isAccent -> tint.accent.copy(alpha = 0.42f)
                pressed -> Color(0xFFDCE3EF)
                isAccent -> tint.accent.copy(alpha = 0.24f)
                isModifier -> Color(0xFFE2E8F0)
                else -> Color(0xFFFFFFFF)
            }
            Pair(fill, fill)
        }
        glassStyle == GlassStyle.CRYSTAL -> {
            val base = when {
                pressed && isAccent -> 0.60f
                pressed -> (safeOpacity + 0.24f).coerceIn(0.24f, 0.70f)
                isAccent -> (safeOpacity + 0.22f).coerceIn(0.22f, 0.58f)
                isModifier -> (safeOpacity * 0.68f + 0.03f).coerceIn(0.04f, 0.40f)
                else -> safeOpacity
            }
            Pair(
                if (isAccent) tint.accent.copy(alpha = base) else tint.glassWash.copy(alpha = (base * 1.28f).coerceIn(0.05f, 0.62f)),
                if (isAccent) tint.accent.copy(alpha = (base * 0.65f).coerceIn(0.14f, 0.52f)) else Color.White.copy(alpha = (base * 0.36f).coerceIn(0.02f, 0.26f))
            )
        }
        glassStyle == GlassStyle.FROSTED -> {
            val base = when {
                pressed -> (safeOpacity + 0.28f).coerceIn(0.32f, 0.72f)
                isAccent -> (safeOpacity + 0.26f).coerceIn(0.30f, 0.62f)
                isModifier -> (safeOpacity + 0.05f).coerceIn(0.10f, 0.48f)
                else -> (safeOpacity + 0.09f).coerceIn(0.14f, 0.54f)
            }
            Pair(
                if (isAccent) tint.accent.copy(alpha = base) else Color.White.copy(alpha = (base * 0.92f).coerceIn(0.08f, 0.56f)),
                if (isAccent) tint.accent.copy(alpha = base * 0.78f) else tint.glassWash.copy(alpha = (base * 0.52f).coerceIn(0.05f, 0.38f))
            )
        }
        glassStyle == GlassStyle.CHROME -> {
            val base = if (pressed) 0.55f else if (isAccent) 0.42f else (safeOpacity + 0.14f).coerceIn(0.18f, 0.56f)
            Pair(
                if (isAccent) tint.accent.copy(alpha = base) else Color.White.copy(alpha = (base * 0.85f).coerceIn(0.18f, 0.58f)),
                Color(0xFF0A1120).copy(alpha = if (pressed) 0.22f else 0.38f)
            )
        }
        glassStyle == GlassStyle.NEON_EDGE -> {
            val bgAlpha = if (pressed) 0.38f else if (isAccent) 0.30f else (safeOpacity * 0.75f + 0.28f).coerceIn(0.28f, 0.62f)
            Pair(
                if (pressed || isAccent) tint.accent.copy(alpha = bgAlpha) else Color(0xFF070C1A).copy(alpha = bgAlpha),
                if (pressed) tint.accent.copy(alpha = 0.24f) else Color(0xFF050812).copy(alpha = (bgAlpha + 0.08f).coerceIn(0.32f, 0.70f))
            )
        }
        glassStyle == GlassStyle.BORDERLESS -> {
            val bgAlpha = when {
                pressed -> 0.28f
                isAccent -> 0.24f
                isModifier -> 0.05f
                else -> (safeOpacity * 0.45f).coerceIn(0.02f, 0.18f)
            }
            Pair(
                if (pressed || isAccent) tint.accent.copy(alpha = bgAlpha) else tint.glassWash.copy(alpha = bgAlpha),
                if (pressed || isAccent) tint.accent.copy(alpha = bgAlpha * 0.6f) else Color.Transparent
            )
        }
        else -> {
            // PRISM_IRIDESCENT
            val base = if (pressed) 0.42f else if (isAccent) 0.34f else safeOpacity
            Pair(
                if (isAccent) tint.accent.copy(alpha = base) else tint.glassWash.copy(alpha = (base * 1.1f).coerceIn(0.06f, 0.46f)),
                Color(0xFF0D1128).copy(alpha = if (pressed) 0.20f else 0.24f)
            )
        }
    }

    val borderBrush: Brush? = when {
        showRgbGlow && rgbColor != null -> {
            val g = rgbGlow.coerceIn(0.25f, 1.0f)
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (if (pressed) 0.92f else 0.70f * g).coerceIn(0.28f, 0.96f)),
                    rgbColor.copy(alpha = (if (pressed) 1.0f else 0.94f * g).coerceIn(0.38f, 1.0f)),
                    lerp(rgbColor, Color.White, 0.30f).copy(alpha = (0.48f * g).coerceIn(0.20f, 0.82f)),
                    rgbColor.copy(alpha = (if (pressed) 0.96f else 0.84f * g).coerceIn(0.32f, 1.0f))
                ),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        }
        rgbColor != null && rgbReactiveOnly -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.06f))
        )
        glassStyle == GlassStyle.MIDNIGHT -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.13f), Color.Transparent, Color.Black.copy(alpha = 0.45f))
        )
        glassStyle == GlassStyle.SIMPLE_DARK -> Brush.linearGradient(
            listOf(
                if (isAccent) tint.accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f),
                if (isAccent) tint.accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.05f)
            )
        )
        glassStyle == GlassStyle.SIMPLE_LIGHT -> Brush.linearGradient(
            listOf(
                if (isAccent) tint.accent.copy(alpha = 0.55f) else Color(0xFFCBD5E1),
                if (isAccent) tint.accent.copy(alpha = 0.45f) else Color(0xFFB8C4D4)
            )
        )
        glassStyle == GlassStyle.BORDERLESS -> if (pressed || isAccent) {
            Brush.linearGradient(listOf(tint.accent.copy(alpha = 0.65f), Color.Transparent))
        } else null
        glassStyle == GlassStyle.NEON_EDGE -> Brush.linearGradient(
            colors = listOf(
                tint.accent.copy(alpha = (if (pressed) 1.0f else 0.85f * borderGlow).coerceIn(0.35f, 1.0f)),
                tint.rimGlow.copy(alpha = (0.45f * borderGlow).coerceIn(0.20f, 0.80f)),
                tint.accent.copy(alpha = (if (pressed) 0.95f else 0.72f * borderGlow).coerceIn(0.30f, 1.0f))
            )
        )
        glassStyle == GlassStyle.PRISM_IRIDESCENT -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF67E8F9).copy(alpha = (0.82f * borderGlow).coerceIn(0.28f, 0.98f)),
                Color(0xFFC084FC).copy(alpha = (0.76f * borderGlow).coerceIn(0.25f, 0.94f)),
                Color(0xFFFB7185).copy(alpha = (0.72f * borderGlow).coerceIn(0.22f, 0.90f)),
                Color(0xFFFDE68A).copy(alpha = (0.78f * borderGlow).coerceIn(0.24f, 0.92f))
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
        else -> {
            val topA = when {
                pressed -> 0.95f
                isAccent -> (0.78f * borderGlow).coerceIn(0.28f, 0.92f)
                glassStyle == GlassStyle.CHROME -> (0.88f * borderGlow).coerceIn(0.32f, 0.96f)
                else -> (0.58f * borderGlow).coerceIn(0.12f, 0.80f)
            }
            val botA = when {
                pressed -> 0.55f
                glassStyle == GlassStyle.CHROME -> (0.42f * borderGlow).coerceIn(0.14f, 0.60f)
                else -> (0.16f * borderGlow).coerceIn(0.03f, 0.34f)
            }
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = topA),
                    tint.rimGlow.copy(alpha = topA * 0.55f),
                    Color.White.copy(alpha = 0.06f),
                    tint.rimGlow.copy(alpha = botA)
                ),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        }
    }

    val borderWidth = when {
        showRgbGlow && pressed -> 1.9.dp
        showRgbGlow -> 1.35.dp
        pressed && glassStyle == GlassStyle.NEON_EDGE -> 1.6.dp
        glassStyle == GlassStyle.NEON_EDGE || glassStyle == GlassStyle.PRISM_IRIDESCENT -> 1.25.dp
        pressed -> 1.2.dp
        isFlatSimple -> 0.9.dp
        else -> 0.85.dp
    }

    this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(colors = listOf(topColor, bottomColor)),
            shape = shape
        )
        .drawBehind {
            if (showRgbGlow && rgbColor != null) {
                val g = rgbGlow.coerceIn(0.25f, 1.0f)
                val isLight = glassStyle == GlassStyle.SIMPLE_LIGHT
                // 1) Crisp top glass specular sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (pressed) 0.46f else if (isLight) 0.55f else 0.30f),
                            lerp(rgbColor, Color.White, 0.55f).copy(alpha = if (pressed) 0.24f else 0.10f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.46f
                    )
                )
                // 2) Angled crystal reflection streak across the keycap glass
                drawRect(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Transparent,
                            0.28f to Color.Transparent,
                            0.44f to Color.White.copy(alpha = if (pressed) 0.30f else 0.17f),
                            0.53f to lerp(rgbColor, Color.White, 0.65f).copy(alpha = if (pressed) 0.20f else 0.09f),
                            0.66f to Color.Transparent,
                            1.00f to Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                )
                // 3) Inner RGB bottom bounce reflection mirroring the glowing rim upward
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            rgbColor.copy(alpha = (if (pressed) 0.36f else 0.22f) * g)
                        ),
                        startY = size.height * 0.58f,
                        endY = size.height
                    )
                )
                // 4) Fine top optical glint line
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (pressed) 0.85f else 0.58f),
                            lerp(rgbColor, Color.White, 0.5f).copy(alpha = 0.42f * g),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.12f, 1.4f),
                    end = Offset(size.width * 0.88f, 1.4f),
                    strokeWidth = 1.6f
                )
            } else if (rgbColor != null && rgbReactiveOnly) {
                // Subtle dark-glass top specular reflection in Reactive Hit stealth state
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.38f
                    )
                )
            } else if (!pressed && !isFlatSimple && glassStyle != GlassStyle.BORDERLESS) {
                val sheenAlpha = when (glassStyle) {
                    GlassStyle.CHROME -> 0.34f
                    GlassStyle.FROSTED -> 0.16f
                    GlassStyle.NEON_EDGE -> 0.06f
                    else -> if (isModifier) 0.08f else 0.15f
                }
                val endFraction = if (glassStyle == GlassStyle.CHROME) 0.52f else 0.42f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = sheenAlpha),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * endFraction
                    )
                )
            }
        }
        .let { mod ->
            if (borderBrush != null) mod.border(borderWidth, borderBrush, shape) else mod
        }
}

fun Modifier.rgbGlassDeckReflection(
    leftColor: Color,
    centerColor: Color,
    rightColor: Color,
    rgbGlow: Float,
    phase: Float,
    isLightSurface: Boolean = false
): Modifier = drawBehind {
    val g = rgbGlow.coerceIn(0.25f, 1.0f)
    // Smoked translucent glass base so the blurred wallpaper refracts through
    drawRect(
        brush = Brush.verticalGradient(
            colors = if (isLightSurface) {
                listOf(
                    Color(0xFFF1F5F9).copy(alpha = 0.72f),
                    Color(0xFFE2E8F0).copy(alpha = 0.66f)
                )
            } else {
                listOf(
                    Color(0xFF0E1324).copy(alpha = 0.52f),
                    Color(0xFF070A14).copy(alpha = 0.68f)
                )
            }
        )
    )
    // Ambient RGB light reflections pooling inside the top and bottom glass edges
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(leftColor.copy(alpha = 0.28f * g), Color.Transparent),
            center = Offset(size.width * 0.18f, size.height * 0.92f),
            radius = size.maxDimension * 0.48f
        ),
        radius = size.maxDimension * 0.48f,
        center = Offset(size.width * 0.18f, size.height * 0.92f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(centerColor.copy(alpha = 0.24f * g), Color.Transparent),
            center = Offset(size.width * 0.50f, size.height * 0.08f),
            radius = size.maxDimension * 0.45f
        ),
        radius = size.maxDimension * 0.45f,
        center = Offset(size.width * 0.50f, size.height * 0.08f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(rightColor.copy(alpha = 0.26f * g), Color.Transparent),
            center = Offset(size.width * 0.84f, size.height * 0.88f),
            radius = size.maxDimension * 0.46f
        ),
        radius = size.maxDimension * 0.46f,
        center = Offset(size.width * 0.84f, size.height * 0.88f)
    )
    // Soft sweeping diagonal liquid-glass reflection sheen synced with RGB phase
    val sweepX = size.width * (0.15f + 0.70f * ((sin(phase * 2f * PI.toFloat()) + 1f) * 0.5f))
    drawRect(
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color.Transparent,
                0.36f to Color.Transparent,
                0.48f to Color.White.copy(alpha = if (isLightSurface) 0.26f else 0.13f),
                0.55f to lerp(centerColor, Color.White, 0.55f).copy(alpha = 0.10f * g),
                0.68f to Color.Transparent,
                1.00f to Color.Transparent
            ),
            start = Offset(sweepX - size.width * 0.55f, 0f),
            end = Offset(sweepX + size.width * 0.55f, size.height)
        )
    )
    // Top glossy glass bevel reflection
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLightSurface) 0.34f else 0.18f),
                Color.Transparent
            ),
            startY = 0f,
            endY = size.height * 0.22f
        )
    )
}
