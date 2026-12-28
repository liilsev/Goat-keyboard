package com.example.keyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

/** What the touch layer can do with a character key. */
class KeyHandler(
    val press: (Boolean) -> Unit,
    val commit: () -> Unit,
    /** True when holding the key opened its other letters. */
    val longPress: () -> Boolean,
)

data class KeyPreview(val id: String, val label: String, val rim: Color)

/** Shared between the touch layer and the keys. */
class TypingTouch {
    val keys = HashMap<String, KeyHandler>()

    /** Set while the space bar is held; run if another key is pressed first. */
    var pendingSpace: (() -> Unit)? = null
    var preview by mutableStateOf<KeyPreview?>(null)
}

/** Keys that look after their own touches. */
private val OWN_TOUCH = listOf("shift", "back", "symbols", "globe", "space", "emoji", "enter", "page1", "page2")

/**
 * The character key meant by a touch: the one under the finger, or the nearest
 * when it lands in a gap or just past the end of a row.
 */
fun keyAt(point: Offset, keys: Map<String, Rect>, others: List<Rect>, reach: Float): String? {
    if (others.any { it.contains(point) }) return null
    var best: String? = null
    var bestDistance = reach
    for ((id, r) in keys) {
        val dx = max(0f, max(r.left - point.x, point.x - r.right))
        val dy = max(0f, max(r.top - point.y, point.y - r.bottom))
        val distance = hypot(dx, dy)
        if (distance <= bestDistance) {
            best = id
            bestDistance = distance
        }
    }
    return best
}

private class Held(val id: String, val handler: KeyHandler) {
    var longPressed = false
    var timer: Job? = null
}

/**
 * Handles every touch on the letters in one place. A letter is typed when its
 * finger lifts, or as soon as the next finger lands, so quick two-thumb typing
 * loses nothing and stays in order. A finger that starts on a letter and travels
 * on becomes a swiped word.
 */
@Composable
fun SwipeArea(
    registry: KeyRegistry,
    touch: TypingTouch,
    enabled: Boolean,
    letterIds: () -> List<String>,
    accent: Color,
    onPath: (List<Offset>) -> Unit,
    content: @Composable () -> Unit,
) {
    val trail = remember { mutableStateListOf<Offset>() }
    val scope = rememberCoroutineScope()
    val isOn by rememberUpdatedState(enabled)
    val ids by rememberUpdatedState(letterIds)
    val finish by rememberUpdatedState(onPath)
    Box(
        modifier = Modifier
            .trackOrigin(registry)
            .pointerInput(Unit) {
                val held = LinkedHashMap<PointerId, Held>()

                fun release(pointer: PointerId, type: Boolean) {
                    val key = held.remove(pointer) ?: return
                    key.timer?.cancel()
                    key.handler.press(false)
                    if (type && !key.longPressed) key.handler.commit()
                }

                awaitEachGesture {
                    var swiper: PointerId? = null
                    var start: Rect? = null
                    var startTime = 0L
                    var swiping = false
                    val path = ArrayList<Offset>()
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        for (change in event.changes) {
                            if (change.changedToDownIgnoreConsumed()) {
                                if (swiping) {
                                    change.consume()
                                    continue
                                }
                                // Whatever is still held comes first.
                                held.keys.toList().forEach { release(it, type = true) }
                                touch.pendingSpace?.let {
                                    touch.pendingSpace = null
                                    it()
                                }
                                swiper = null
                                registry.hit(change.position)
                                val keys = touch.keys.keys.mapNotNull { id -> registry.local(id)?.let { id to it } }.toMap()
                                val others = OWN_TOUCH.mapNotNull { registry.local(it) }
                                val id = keyAt(change.position, keys, others, 18.dp.toPx()) ?: continue
                                val handler = touch.keys.getValue(id)
                                val key = Held(id, handler)
                                held[change.id] = key
                                handler.press(true)
                                key.timer = scope.launch {
                                    delay(320L)
                                    if (handler.longPress()) {
                                        key.longPressed = true
                                        handler.press(false)
                                    }
                                }
                                val alone = event.changes.count { it.pressed } == 1
                                if (alone && isOn && id in ids()) {
                                    swiper = change.id
                                    start = keys.getValue(id)
                                    startTime = change.uptimeMillis
                                    path.clear()
                                    path += change.position
                                }
                            } else if (change.id == swiper) {
                                val from = start ?: continue
                                path += change.position
                                if (!swiping && change.pressed) {
                                    val travel = change.position - path.first()
                                    swiping = change.uptimeMillis - startTime < 320 &&
                                        !from.contains(change.position) &&
                                        hypot(travel.x, travel.y) > from.width * 0.6f
                                    if (swiping) {
                                        release(change.id, type = false)
                                        trail.addAll(path)
                                    }
                                } else if (swiping) {
                                    trail.add(change.position)
                                }
                                if (swiping) change.consume()
                                if (!change.pressed) {
                                    if (swiping) finish(path.toList()) else release(change.id, type = true)
                                    swiping = false
                                    swiper = null
                                    trail.clear()
                                }
                            } else if (!change.pressed) {
                                release(change.id, type = true)
                            }
                        }
                    } while (event.changes.any { it.pressed })
                    held.keys.toList().forEach { release(it, type = false) }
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
    ) {
        content()
        touch.preview?.let { preview ->
            val key = registry.local(preview.id) ?: return@let
            Box(Modifier.matchParentSize().wrapContentSize(Alignment.TopStart, unbounded = true)) {
                Box(
                    modifier = Modifier
                        .offset {
                            val width = 52.dp.toPx()
                            IntOffset((key.center.x - width / 2f).roundToInt(), (key.top - 58.dp.toPx()).roundToInt())
                        }
                        .width(52.dp)
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xF0101522))
                        .border(1.2.dp, preview.rim.copy(alpha = 0.9f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(preview.label, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
                }
            }
        }
    }
}
