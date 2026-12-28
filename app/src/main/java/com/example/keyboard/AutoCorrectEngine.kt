package com.example.keyboard

import kotlin.math.min

data class SuggestionCandidate(
    val text: String,
    val isAutoCorrect: Boolean = false
)

data class AutoCorrectResult(
    val candidates: List<SuggestionCandidate>,
    val autoCorrectReplacement: String? = null
)

/**
 * On-device localized auto-correction, accent restoration, fuzzy edit-distance
 * matching, prefix completion, and next-word prediction engine.
 */
object AutoCorrectEngine {

    fun analyze(
        language: LanguageDef,
        currentToken: String,
        previousWord: String,
        personalWords: Set<String>,
        autoCorrectEnabled: Boolean,
        predictionsEnabled: Boolean,
        lexicon: Lexicon? = Lexicons.of(language.code)
    ): AutoCorrectResult {
        val pack = LocalizedDictionary.packFor(language)
        val raw = currentToken.trim()

        // Empty current token -> show next-word predictions or starter phrases
        if (raw.isEmpty()) {
            val prevLower = previousWord.trim().lowercase()
            val nextMatches = if (predictionsEnabled && prevLower.isNotEmpty()) {
                pack.nextWords[prevLower].orEmpty()
            } else emptyList()

            val items = if (nextMatches.isNotEmpty()) {
                nextMatches
            } else if (predictionsEnabled) {
                pack.defaultStarters.ifEmpty { listOf(language.samplePhrase, "🐐", "✨") }
            } else {
                emptyList()
            }
            return AutoCorrectResult(
                candidates = items.take(5).map { SuggestionCandidate(it) },
                autoCorrectReplacement = null
            )
        }

        val lower = raw.lowercase()
        val isAllCaps = raw.length > 1 && raw.all { !it.isLetter() || it.isUpperCase() }
        val isCapitalized = raw.firstOrNull()?.isUpperCase() == true

        // 1) Special CJK Pinyin / Kana candidate lookup
        if (language.code == "zh_cn" || language.code == "yue" || language.code == "ja") {
            val exact = pack.typoMap[lower]
            val prefix = pack.typoMap.entries
                .filter { it.key.startsWith(lower) && it.key != lower }
                .map { it.value }
            val dictPrefix = pack.words.filter { it.startsWith(raw) && it != raw }
            val list = (listOfNotNull(exact) + prefix + dictPrefix).distinct().take(6)
            return AutoCorrectResult(
                candidates = list.mapIndexed { idx, s -> SuggestionCandidate(s, isAutoCorrect = idx == 0 && exact != null) },
                autoCorrectReplacement = if (autoCorrectEnabled) exact else null
            )
        }

        val combinedVocab = (pack.words + personalWords).distinct()
        val vocabLowerSet = combinedVocab.map { it.lowercase() }.toHashSet()

        // If user explicitly added this word to their personal dictionary, never auto-correct it!
        val isPersonalExact = personalWords.any { it.equals(raw, ignoreCase = true) }

        // 2) Direct typo / diacritic / contraction map match
        val directTypo = if (!isPersonalExact) pack.typoMap[lower] else null
        if (directTypo != null) {
            val cased = applyCase(directTypo, isCapitalized, isAllCaps)
            val prefixCompletions = combinedVocab
                .filter { it.lowercase().startsWith(lower) && !it.equals(cased, ignoreCase = true) }
                .take(3)
            val list = buildList {
                add(SuggestionCandidate(cased, isAutoCorrect = autoCorrectEnabled))
                add(SuggestionCandidate(raw, isAutoCorrect = false))
                prefixCompletions.forEach { add(SuggestionCandidate(it)) }
            }.distinctBy { it.text }.take(5)
            return AutoCorrectResult(
                candidates = list,
                autoCorrectReplacement = if (autoCorrectEnabled && cased != raw) cased else null
            )
        }

        if (lexicon != null) {
            return fromLexicon(lexicon, raw, personalWords, isCapitalized, isAllCaps, autoCorrectEnabled)
        }

        // 3) Exact known word -> offer smart completions
        if (vocabLowerSet.contains(lower)) {
            val completions = combinedVocab
                .filter { it.lowercase().startsWith(lower) && !it.equals(raw, ignoreCase = true) }
                .take(4)
            val list = buildList {
                add(SuggestionCandidate(raw))
                completions.forEach { add(SuggestionCandidate(it)) }
            }.distinctBy { it.text }.take(5)
            return AutoCorrectResult(candidates = list, autoCorrectReplacement = null)
        }

        // 4) Prefix completion matches
        val prefixMatches = combinedVocab
            .filter { it.lowercase().startsWith(lower) }
            .sortedBy { it.length }
            .take(4)

        // 5) Fuzzy Damerau-Levenshtein typo auto-correction
        val maxDistance = when {
            lower.length <= 2 -> 0
            lower.length <= 4 -> 1
            else -> 2
        }
        val fuzzyMatches = if (maxDistance > 0 && raw.length <= 20) {
            combinedVocab
                .asSequence()
                .filter { kotlin.math.abs(it.length - lower.length) <= maxDistance }
                .map { candidate -> candidate to damerauLevenshtein(lower, candidate.lowercase()) }
                .filter { (_, dist) -> dist in 1..maxDistance }
                .sortedWith(compareBy({ it.second }, { kotlin.math.abs(it.first.length - lower.length) }))
                .map { it.first }
                .take(4)
                .toList()
        } else emptyList()

        // A close match is only offered, never applied: the word lists are far too small to
        // tell a typo from a word they do not know. Only listed typos are replaced by themselves.
        val list = buildList {
            add(SuggestionCandidate(raw))
            prefixMatches.forEach { add(SuggestionCandidate(applyCase(it, isCapitalized, isAllCaps))) }
            fuzzyMatches.forEach { add(SuggestionCandidate(applyCase(it, isCapitalized, isAllCaps))) }
        }.distinctBy { it.text }.take(5)

        return AutoCorrectResult(
            candidates = list,
            autoCorrectReplacement = null
        )
    }

    /** Suggestions from a full word list, which is big enough to correct real typos. */
    private fun fromLexicon(
        lexicon: Lexicon,
        raw: String,
        personalWords: Set<String>,
        capitalized: Boolean,
        allCaps: Boolean,
        autoCorrect: Boolean,
    ): AutoCorrectResult {
        val lower = raw.lowercase()
        val mine = personalWords.filter { it.lowercase().startsWith(lower) && !it.equals(raw, ignoreCase = true) }
        val known = lexicon.rankOf(lower) != null || personalWords.any { it.equals(raw, ignoreCase = true) }
        val fixes = if (!known && raw.length in 2..24) lexicon.corrections(lower, 3) else emptyList()
        // Only a common word replaces what was typed, and never something with digits or all capitals.
        // A capitalised word may be a name, so it needs an even more common match.
        val best = fixes.firstOrNull()
        val replace = autoCorrect && best != null && raw.length >= 3 && !allCaps && raw.all { it.isLetter() || it == '\'' } &&
            (lexicon.rankOf(best) ?: Int.MAX_VALUE) < if (capitalized) 2_000 else 15_000
        val replacement = if (replace) applyCase(best!!, capitalized, allCaps) else null

        val list = buildList {
            if (replacement != null) add(SuggestionCandidate(replacement, isAutoCorrect = true))
            add(SuggestionCandidate(raw))
            mine.take(2).forEach { add(SuggestionCandidate(it)) }
            (lexicon.completions(lower, 3) + fixes).forEach { add(SuggestionCandidate(applyCase(it, capitalized, allCaps))) }
        }.distinctBy { it.text }.take(5)
        return AutoCorrectResult(list, replacement)
    }

    private fun applyCase(word: String, capitalized: Boolean, allCaps: Boolean): String = when {
        word.startsWith("I'") || word == "I" -> word
        allCaps -> word.uppercase()
        capitalized && word.isNotEmpty() -> word.replaceFirstChar { it.uppercase() }
        else -> word
    }

    /**
     * Optimal String Alignment / Damerau-Levenshtein distance handling
     * insertions, deletions, substitutions, and adjacent transpositions.
     */
    fun damerauLevenshtein(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        if (m == 0) return n
        if (n == 0) return m
        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j
        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var best = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    best = min(best, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = best
            }
        }
        return dp[m][n]
    }
}
