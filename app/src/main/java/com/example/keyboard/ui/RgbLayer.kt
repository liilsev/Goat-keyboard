package com.example.keyboard.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import com.example.data.GlassTint
import com.example.data.RgbEffect
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/**
 * Where every key is on screen, and when it was last hit. Plain maps on purpose:
 * lighting and swiping read them while drawing and never cause a recomposition.
 */
class KeyRegistry {
    val bounds = HashMap<String, Rect>()
    var origin = Offset.Zero
    val hits = ArrayDeque<Pair<Offset, Long>>()

    fun hit(local: Offset) {
        hits.addLast(local to System.nanoTime())
        while (hits.size > 12) hits.removeFirst()
    }

    /** A key's rectangle measured from the keyboard's own corner. */
    fun local(id: String): Rect? = bounds[id]?.translate(-origin.x, -origin.y)
}

fun Modifier.trackKey(registry: KeyRegistry, id: String): Modifier =
    onGloballyPositioned { registry.bounds[id] = it.boundsInRoot() }

fun Modifier.trackOrigin(registry: KeyRegistry): Modifier =
    onGloballyPositioned { registry.origin = it.positionInRoot() }

/**
 * Per-key lighting: a soft glow under each key and a lit edge over it. Only the
 * drawing is repeated each frame, so typing stays smooth while the lights move.
 */
fun Modifier.rgbLighting(
    registry: KeyRegistry,
    ids: () -> Collection<String>,
    enabled: Boolean,
    effect: RgbEffect,
    speed: Float,
    glow: Float,
    cornerRadiusDp: Float,
    tint: GlassTint,
): Modifier = if (!enabled) this else composed {
    val frame = remember { mutableLongStateOf(0L) }
    LaunchedEffect(effect) {
        while (true) withFrameNanos { frame.longValue = it }
    }
    val start = remember { System.nanoTime() }
    drawWithContent {
        frame.longValue // Read here, in the draw phase, to redraw on every frame.
        val seconds = (System.nanoTime() - start) / 1e9f * speed.coerceIn(0.4f, 2.5f)
        val lights = ids().mapNotNull { id ->
            val rect = registry.local(id) ?: return@mapNotNull null
            rect to lightFor(effect, rect.center, seconds, speed, registry, tint)
        }
        drawGlow(lights, glow, cornerRadiusDp)
        drawContent()
        drawRims(lights, glow, cornerRadiusDp)
    }
}

private fun ContentDrawScope.drawGlow(lights: List<Pair<Rect, Color>>, glow: Float, corner: Float) {
    lights.forEach { (rect, color) ->
        if (color.alpha < 0.02f) return@forEach
        // Three widening layers fade like light spilling from under the cap.
        for (layer in 1..3) {
            val spread = (layer * 1.6f).dp.toPx()
            drawRoundRect(
                color = color.copy(alpha = color.alpha * glow * (0.30f / layer)),
                topLeft = Offset(rect.left - spread, rect.top - spread),
                size = Size(rect.width + spread * 2, rect.height + spread * 2),
                cornerRadius = CornerRadius(corner.dp.toPx() + spread),
            )
        }
    }
}

private fun ContentDrawScope.drawRims(lights: List<Pair<Rect, Color>>, glow: Float, corner: Float) {
    val width = 1.3.dp.toPx()
    lights.forEach { (rect, color) ->
        if (color.alpha < 0.02f) return@forEach
        drawRoundRect(
            color = color.copy(alpha = color.alpha * (0.35f + 0.6f * glow)),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(corner.dp.toPx()),
            style = Stroke(width),
        )
        drawRoundRect(
            color = color.copy(alpha = color.alpha * glow * 0.10f),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(corner.dp.toPx()),
        )
    }
}

private fun hsv(hue: Float, saturation: Float = 0.92f, value: Float = 1f) =
    Color.hsv(((hue % 360f) + 360f) % 360f, saturation, value.coerceIn(0f, 1f))

private fun ContentDrawScope.lightFor(
    effect: RgbEffect,
    center: Offset,
    t: Float,
    speed: Float,
    registry: KeyRegistry,
    tint: GlassTint,
): Color {
    val x = center.x / max(size.width, 1f)
    val y = center.y / max(size.height, 1f)
    val now = System.nanoTime()
    fun age(since: Long) = (now - since) / 1e9f
    return when (effect) {
        RgbEffect.WAVE -> hsv(x * 280f + y * 60f - t * 110f)
        RgbEffect.BREATHING -> hsv(t * 25f, value = 1f).copy(alpha = 0.25f + 0.75f * (sin(t * 2.2f) + 1f) / 2f)
        RgbEffect.CYBER_PULSE -> lerp(Color(0xFF00F0FF), Color(0xFFFF2BD6), (sin((x * 1.4f - y) * 3f - t * 3f) + 1f) / 2f)
        RgbEffect.STATIC_NEON -> tint.accent
        RgbEffect.REACTIVE -> {
            // Dark until touched, then the key fades out on its own.
            var alpha = 0f
            registry.hits.forEach { (at, since) ->
                if (abs(at.x - center.x) < 24.dp.toPx() && abs(at.y - center.y) < 28.dp.toPx()) {
                    alpha = max(alpha, 1f - age(since) * 1.4f * speed)
                }
            }
            hsv(x * 280f + t * 40f).copy(alpha = alpha.coerceIn(0f, 1f))
        }
        RgbEffect.RIPPLE -> {
            var alpha = 0.10f
            var hue = 200f + x * 80f
            registry.hits.forEach { (at, since) ->
                val seconds = age(since)
                val ring = seconds * size.width * 0.9f * speed
                val near = 1f - abs(hypot(center.x - at.x, center.y - at.y) - ring) / 34.dp.toPx()
                val strength = near * (1f - seconds * 0.9f)
                if (strength > alpha) {
                    alpha = strength
                    hue = at.x / max(size.width, 1f) * 300f + seconds * 200f
                }
            }
            hsv(hue).copy(alpha = alpha.coerceIn(0f, 1f))
        }
        RgbEffect.AURORA -> {
            val wave = (sin(x * 5f + t * 0.9f) + sin(x * 2.3f - t * 0.6f + y * 3f)) / 2f
            hsv(190f + wave * 90f, 0.85f).copy(alpha = 0.45f + 0.55f * (sin(x * 7f - t * 1.3f + y * 2f) + 1f) / 2f)
        }
        RgbEffect.SWIRL -> hsv(atan2(y - 0.5f, x - 0.5f) * 57.3f - t * 140f)
        RgbEffect.RAIN -> {
            val column = (x * 11f).toInt()
            val head = ((t * 0.9f + (column * 0.37f) % 1f) % 1f) * 1.6f - 0.2f
            val tail = head - y
            val alpha = if (tail in 0f..0.55f) 1f - tail / 0.55f else 0.04f
            hsv(150f + column * 9f, 0.9f).copy(alpha = alpha)
        }
        RgbEffect.FIRE -> {
            val flicker = (sin(x * 23f + t * 7f) + sin(x * 11f - t * 11f + y * 9f)) / 4f + 0.5f
            hsv(8f + flicker * 38f, 0.95f).copy(alpha = (y * 0.8f + flicker * 0.55f - 0.1f).coerceIn(0.05f, 1f))
        }
    }
}
