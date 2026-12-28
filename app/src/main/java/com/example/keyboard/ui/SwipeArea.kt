package com.example.keyboard.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

/**
 * Watches touches over the keys. A tap goes to the key as usual; a finger that
 * starts on a letter and travels on becomes a swiped word, and the key is told
 * to forget it.
 */
@Composable
fun SwipeArea(
    registry: KeyRegistry,
    enabled: Boolean,
    letterIds: () -> List<String>,
    accent: Color,
    onPath: (List<Offset>) -> Unit,
    content: @Composable () -> Unit,
) {
    val trail = remember { mutableStateListOf<Offset>() }
    val isOn by rememberUpdatedState(enabled)
    val ids by rememberUpdatedState(letterIds)
    val finish by rememberUpdatedState(onPath)
    Box(
        modifier = Modifier
            .trackOrigin(registry)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    registry.hit(down.position)
                    val start = ids().firstNotNullOfOrNull { id -> registry.local(id)?.takeIf { it.contains(down.position) } }
                    if (!isOn || start == null) return@awaitEachGesture
                    val path = ArrayList<Offset>()
                    path += down.position
                    var swiping = false
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        // A second finger means fast two-thumb typing, not a swipe.
                        if (!swiping && event.changes.size > 1) break
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        path += change.position
                        if (!swiping) {
                            val travel = change.position - down.position
                            val quick = change.uptimeMillis - down.uptimeMillis < 320
                            swiping = quick && !start.contains(change.position) && hypot(travel.x, travel.y) > start.width * 0.6f
                            if (swiping) trail.addAll(path)
                        } else {
                            trail.add(change.position)
                        }
                        if (swiping) change.consume()
                        if (!change.pressed) break
                    }
                    if (swiping) finish(path)
                    trail.clear()
                }
            }
            .drawWithContent {
                drawContent()
                val tail = trail.takeLast(24)
                for (i in 1 until tail.size) {
                    val strength = i.toFloat() / tail.size
                    drawLine(accent.copy(alpha = strength * 0.85f), tail[i - 1], tail[i], (2f + 5f * strength).dp.toPx(), StrokeCap.Round)
                }
            },
    ) { content() }
}
