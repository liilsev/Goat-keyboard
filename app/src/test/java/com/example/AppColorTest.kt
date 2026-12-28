package com.example

import com.example.keyboard.AppColor
import org.junit.Assert.assertEquals
import org.junit.Test

class AppColorTest {
    @Test
    fun picksTheAppsColourNotItsWhiteOrBlack() {
        val green = 0xFF25D366.toInt()
        val icon = IntArray(100) { if (it < 60) green else -1 }
        assertEquals(green, AppColor.dominant(icon))
    }

    @Test
    fun screenColourIsTheBackgroundNotTheText() {
        val paper = 0xFFF9F9F7.toInt()
        val strip = IntArray(100) { if (it % 5 == 0) 0xFF111111.toInt() else paper }
        assertEquals(paper, AppColor.background(strip))
    }

    @Test
    fun greyIconsGetANeutralColour() {
        val icon = IntArray(100) { if (it < 50) 0xFF000000.toInt() else -1 }
        assertEquals(AppColor.NEUTRAL, AppColor.dominant(icon))
    }
}
