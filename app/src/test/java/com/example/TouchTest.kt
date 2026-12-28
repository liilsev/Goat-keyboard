package com.example

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.keyboard.ui.keyAt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TouchTest {
    private val keys = mapOf("q" to Rect(0f, 0f, 40f, 50f), "w" to Rect(46f, 0f, 86f, 50f))
    private val shift = listOf(Rect(0f, 56f, 55f, 106f))

    private fun at(x: Float, y: Float) = keyAt(Offset(x, y), keys, shift, 18f)

    @Test
    fun touchesInGapsGoToTheNearestKey() {
        assertEquals("q", at(20f, 25f))
        assertEquals("q", at(42f, 25f))
        assertEquals("w", at(44f, 25f))
        assertEquals("w", at(95f, 25f))
        assertEquals("q", at(10f, 53f))
    }

    @Test
    fun otherKeysAndFarTouchesTypeNothing() {
        assertNull(at(20f, 60f))
        assertNull(at(200f, 25f))
    }
}
