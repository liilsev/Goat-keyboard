package com.example

import android.text.InputType
import com.example.keyboard.AutoCorrectEngine
import com.example.keyboard.FieldRules
import com.example.keyboard.LanguageRegistry
import com.example.keyboard.TypingRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TypingRulesTest {

    private fun correction(word: String) = AutoCorrectEngine.analyze(
        language = LanguageRegistry.getByCode("en_us"),
        currentToken = word,
        previousWord = "",
        personalWords = emptySet(),
        autoCorrectEnabled = true,
        predictionsEnabled = true,
    ).autoCorrectReplacement

    @Test
    fun realWordsAreLeftAlone() {
        "cat dog school money house paris tired angry sleep ill id lets".split(" ")
            .forEach { assertNull(it, correction(it)) }
        assertEquals("the", correction("teh"))
    }

    @Test
    fun passwordsAreNotRead() {
        val password = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        assertEquals(FieldRules(words = false, prose = false), TypingRules.rulesFor(password))
        assertEquals(FieldRules(), TypingRules.rulesFor(InputType.TYPE_CLASS_TEXT))
    }

    @Test
    fun wordAtCursor() {
        assertEquals("don't", TypingRules.wordBefore("I don't"))
        assertEquals("", TypingRules.wordBefore("hello "))
    }

    @Test
    fun sentenceStarts() {
        listOf("", "Hi. ", "Really! ", "Why? ", "line\n").forEach { assertEquals(it, true, TypingRules.startsSentence(it)) }
        listOf("Hi.", "hello ", "a").forEach { assertEquals(it, false, TypingRules.startsSentence(it)) }
    }

    @Test
    fun backspaceRemovesWholeEmoji() {
        assertEquals(2, TypingRules.backspaceLength("hi😀"))
        assertEquals(4, TypingRules.backspaceLength("👍🏽"))
        assertEquals(4, TypingRules.backspaceLength("🇹🇳🇫🇷".take(8)))
        assertEquals(8, TypingRules.backspaceLength("a👨‍👩‍👧"))
        assertEquals(3, TypingRules.backspaceLength("1️⃣"))
        assertEquals(1, TypingRules.backspaceLength("مَ"))
        assertEquals(1, TypingRules.backspaceLength("ab"))
    }
}
