package com.example.keyboard

import android.text.InputType

/** What the focused text box allows the keyboard to do with what is typed. */
data class FieldRules(
    /** Suggestions, auto-correction and remembering the typed word. */
    val words: Boolean = true,
    /** Capital letters and the double-space full stop. */
    val prose: Boolean = true,
)

/** The text decisions of the keyboard, kept free of the editor so they can be tested. */
object TypingRules {

    fun rulesFor(inputType: Int): FieldRules {
        val kind = inputType and InputType.TYPE_MASK_CLASS
        if (kind != InputType.TYPE_CLASS_TEXT) {
            // Numbers, phone and date boxes. A box that declares no type is ordinary text.
            return if (kind == 0) FieldRules() else FieldRules(words = false, prose = false)
        }
        return when (inputType and InputType.TYPE_MASK_VARIATION) {
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_URI,
            -> FieldRules(words = false, prose = false)
            else ->
                if (inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0) FieldRules(words = false)
                else FieldRules()
        }
    }

    /** The word that ends right at the cursor, or "" when there is none. */
    fun wordBefore(before: String): String {
        var start = before.length
        while (start > 0 && isWordChar(before[start - 1])) start--
        return before.substring(start).trimStart('\'', '’')
    }

    private fun isWordChar(c: Char): Boolean =
        c.isLetterOrDigit() || c == '\'' || c == '’' || c == '\u200C' || c == '\u200D' ||
            Character.getType(c).let {
                it == Character.NON_SPACING_MARK.toInt() || it == Character.COMBINING_SPACING_MARK.toInt()
            }

    /** Whether the next letter starts a sentence. */
    fun startsSentence(before: String): Boolean {
        if (before.isEmpty() || before.endsWith('\n')) return true
        if (!before.last().isWhitespace()) return false
        val text = before.trimEnd().trimEnd('"', '\'', ')', '”', '’')
        return text.isEmpty() || text.last() in ".!?؟"
    }

    /**
     * How many chars one press of backspace removes: a whole emoji (flags, skin tones and
     * joined families included), otherwise one code point, so Arabic vowel marks go one at a time.
     */
    fun backspaceLength(before: String): Int {
        if (before.isEmpty()) return 0
        var i = before.length
        fun last(): Int = if (i > 0) before.codePointBefore(i) else -1
        fun take() {
            i -= Character.charCount(before.codePointBefore(i))
        }

        if (last() in 0x1F1E6..0x1F1FF) {
            // Flags are pairs; count the run so a pair is never split.
            var j = i
            var run = 0
            while (j > 0 && before.codePointBefore(j) in 0x1F1E6..0x1F1FF) {
                j -= 2
                run++
            }
            return if (run % 2 == 0) 4 else 2
        }
        while (true) {
            // Variation selectors, skin tones, keycap and tag characters belong to what precedes them.
            while (last().let { it == 0xFE0F || it == 0xFE0E || it == 0x20E3 || it in 0x1F3FB..0x1F3FF || it in 0xE0020..0xE007F }) {
                if (i - Character.charCount(last()) <= 0) break
                take()
            }
            take()
            if (last() == 0x200D && i > 1 && before.codePointBefore(i - 1) >= 0x2000) take() else break
        }
        return before.length - i
    }
}
