package com.example.keyboard

import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.ln

data class SwipePoint(val x: Float, val y: Float)

/** Finds the words whose path over the keys looks most like the finger's path. */
object SwipeMatcher {
    private const val SAMPLES = 40
    private val marks = Regex("\\p{Mn}+")

    /** The key a letter is typed with: é is swiped over e. */
    private fun keyFor(c: Char, keys: Map<Char, SwipePoint>): SwipePoint? =
        keys[c] ?: keys[Normalizer.normalize(c.toString(), Normalizer.Form.NFD).replace(marks, "").firstOrNull() ?: c]

    fun match(path: List<SwipePoint>, keys: Map<Char, SwipePoint>, keyWidth: Float, lexicon: Lexicon, count: Int = 4): List<String> {
        if (path.size < 2 || keys.isEmpty() || keyWidth <= 0f) return emptyList()
        val drawn = resample(path)
        val drawnLength = length(path)
        val start = path.first()
        val end = path.last()
        val scored = ArrayList<Pair<String, Float>>()
        lexicon.words.forEachIndexed { rank, word ->
            if (word.length < 2) return@forEachIndexed
            val first = keyFor(word.first().lowercaseChar(), keys) ?: return@forEachIndexed
            if (distance(first, start) > keyWidth * 1.3f) return@forEachIndexed
            val last = keyFor(word.last().lowercaseChar(), keys) ?: return@forEachIndexed
            if (distance(last, end) > keyWidth * 1.3f) return@forEachIndexed
            val shape = ArrayList<SwipePoint>(word.length)
            for (c in word) {
                if (c == '\'') continue
                val key = keyFor(c.lowercaseChar(), keys) ?: return@forEachIndexed
                if (shape.lastOrNull() != key) shape += key
            }
            if (shape.size < 2) return@forEachIndexed
            if (abs(length(shape) - drawnLength) > keyWidth * 3f + drawnLength * 0.25f) return@forEachIndexed
            val ideal = resample(shape)
            var total = 0f
            for (i in 0 until SAMPLES) total += distance(drawn[i], ideal[i])
            // Shape first; how common the word is settles close calls.
            scored += word to total / SAMPLES / keyWidth + 0.045f * ln(rank + 2f)
        }
        return scored.sortedBy { it.second }.take(count).map { it.first }
    }

    private fun distance(a: SwipePoint, b: SwipePoint) = hypot(a.x - b.x, a.y - b.y)

    private fun length(path: List<SwipePoint>): Float {
        var total = 0f
        for (i in 1 until path.size) total += distance(path[i - 1], path[i])
        return total
    }

    private fun resample(path: List<SwipePoint>): Array<SwipePoint> {
        val step = length(path) / (SAMPLES - 1)
        val out = Array(SAMPLES) { path.last() }
        out[0] = path.first()
        var segment = 1
        var walked = 0f
        for (i in 1 until SAMPLES - 1) {
            val wanted = step * i
            while (segment < path.size - 1 && walked + distance(path[segment - 1], path[segment]) < wanted) {
                walked += distance(path[segment - 1], path[segment])
                segment++
            }
            val a = path[segment - 1]
            val b = path[segment]
            val span = distance(a, b)
            val t = if (span == 0f) 0f else ((wanted - walked) / span).coerceIn(0f, 1f)
            out[i] = SwipePoint(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
        }
        return out
    }
}
