package com.example

import com.example.keyboard.Lexicon
import com.example.keyboard.SwipeMatcher
import com.example.keyboard.SwipePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SmartTypingTest {
    private val english = Lexicon(File("src/main/assets/dict/en.txt").readLines().filter { it.isNotBlank() })

    /** QWERTY key centres with 100 px wide keys. */
    private val keys = listOf("qwertyuiop" to 0f, "asdfghjkl" to 50f, "zxcvbnm" to 150f)
        .flatMapIndexed { row, (letters, left) ->
            letters.mapIndexed { i, c -> c to SwipePoint(left + i * 100f + 50f, row * 140f + 70f) }
        }.toMap()

    private fun swipe(word: String): List<String> {
        val path = word.map { keys.getValue(it) }.zipWithNext().flatMap { (a, b) ->
            (0 until 8).map { SwipePoint(a.x + (b.x - a.x) * it / 8f + 9f, a.y + (b.y - a.y) * it / 8f - 7f) }
        } + keys.getValue(word.last())
        return SwipeMatcher.match(path, keys, 100f, english)
    }

    @Test
    fun swipesFindCommonWords() {
        listOf("hello", "world", "what", "morning", "keyboard", "thanks").forEach {
            val found = swipe(it)
            assertTrue("$it gave $found", it in found.take(2))
        }
    }

    @Test
    fun wordListCompletesAndCorrects() {
        assertTrue("because" in english.completions("becau", 3))
        assertEquals("friend", english.corrections("freind", 1).first())
    }
}
