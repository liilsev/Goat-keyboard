package com.example.keyboard

/**
 * Lightweight on-device text composition helpers:
 * 1) Full Korean 2-Bul Hangul syllable composer (Jamo -> composed syllable block).
 * 2) Chinese Pinyin -> Hanzi suggestion lookup for instant Pinyin typing.
 * 3) Japanese quick phrase/kanji candidates from typed Kana.
 */
object InputComposer {

    private val CHOSEONG = charArrayOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ',
        'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )
    private val JUNGSEONG = charArrayOf(
        'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ', 'ㅙ',
        'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ'
    )
    private val JONGSEONG = charArrayOf(
        '\u0000', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ', 'ㄺ', 'ㄻ', 'ㄼ',
        'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ', 'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ',
        'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )

    private val COMPOUND_VOWELS = mapOf(
        ('ㅗ' to 'ㅏ') to 'ㅘ', ('ㅗ' to 'ㅐ') to 'ㅙ', ('ㅗ' to 'ㅣ') to 'ㅚ',
        ('ㅜ' to 'ㅓ') to 'ㅝ', ('ㅜ' to 'ㅔ') to 'ㅞ', ('ㅜ' to 'ㅣ') to 'ㅟ',
        ('ㅡ' to 'ㅣ') to 'ㅢ'
    )

    private val SPLIT_VOWELS = COMPOUND_VOWELS.entries.associate { (k, v) -> v to k }

    private val COMPOUND_JONG = mapOf(
        ('ㄱ' to 'ㅅ') to 'ㄳ', ('ㄴ' to 'ㅈ') to 'ㄵ', ('ㄴ' to 'ㅎ') to 'ㄶ',
        ('ㄹ' to 'ㄱ') to 'ㄺ', ('ㄹ' to 'ㅁ') to 'ㄻ', ('ㄹ' to 'ㅂ') to 'ㄼ',
        ('ㄹ' to 'ㅅ') to 'ㄽ', ('ㄹ' to 'ㅌ') to 'ㄾ', ('ㄹ' to 'ㅍ') to 'ㄿ',
        ('ㄹ' to 'ㅎ') to 'ㅀ', ('ㅂ' to 'ㅅ') to 'ㅄ'
    )

    private val SPLIT_JONG = COMPOUND_JONG.entries.associate { (k, v) -> v to k }

    fun isHangulJamo(c: Char): Boolean = CHOSEONG.contains(c) || JUNGSEONG.contains(c)

    private fun isSyllable(c: Char): Boolean = c in '\uAC00'..'\uD7A3'

    private fun composeSyllable(choIdx: Int, jungIdx: Int, jongIdx: Int = 0): Char =
        ('\uAC00'.code + (choIdx * 21 * 28) + (jungIdx * 28) + jongIdx).toChar()

    /**
     * Given the character immediately before the cursor and a newly typed Jamo char,
     * returns Pair(charsToDelete, replacementText).
     */
    fun combineHangul(prev: Char?, next: Char): Pair<Int, String> {
        if (prev == null || !isHangulJamo(next)) return 0 to next.toString()

        val prevChoIdx = CHOSEONG.indexOf(prev)
        val nextJungIdx = JUNGSEONG.indexOf(next)
        val nextChoIdx = CHOSEONG.indexOf(next)

        // Consonant + Vowel -> new syllable
        if (prevChoIdx >= 0 && nextJungIdx >= 0) {
            return 1 to composeSyllable(prevChoIdx, nextJungIdx, 0).toString()
        }

        if (isSyllable(prev)) {
            val base = prev.code - '\uAC00'.code
            val choIdx = base / (21 * 28)
            val jungIdx = (base % (21 * 28)) / 28
            val jongIdx = base % 28

            // No final consonant yet
            if (jongIdx == 0) {
                // Compound vowel
                val compoundVowel = COMPOUND_VOWELS[JUNGSEONG[jungIdx] to next]
                if (compoundVowel != null) {
                    val newJungIdx = JUNGSEONG.indexOf(compoundVowel)
                    return 1 to composeSyllable(choIdx, newJungIdx, 0).toString()
                }
                // Attach final consonant
                val newJongIdx = JONGSEONG.indexOf(next)
                if (newJongIdx > 0) {
                    return 1 to composeSyllable(choIdx, jungIdx, newJongIdx).toString()
                }
            } else {
                // Already has final consonant
                if (nextJungIdx >= 0) {
                    val jongChar = JONGSEONG[jongIdx]
                    val split = SPLIT_JONG[jongChar]
                    return if (split != null) {
                        val remainJongIdx = JONGSEONG.indexOf(split.first)
                        val moveChoIdx = CHOSEONG.indexOf(split.second)
                        1 to "${composeSyllable(choIdx, jungIdx, remainJongIdx)}${composeSyllable(moveChoIdx, nextJungIdx)}"
                    } else {
                        val moveChoIdx = CHOSEONG.indexOf(jongChar)
                        if (moveChoIdx >= 0) {
                            1 to "${composeSyllable(choIdx, jungIdx, 0)}${composeSyllable(moveChoIdx, nextJungIdx)}"
                        } else {
                            0 to next.toString()
                        }
                    }
                }
                // Compound final consonant
                if (nextChoIdx >= 0) {
                    val compoundJ = COMPOUND_JONG[JONGSEONG[jongIdx] to next]
                    if (compoundJ != null) {
                        val newJongIdx = JONGSEONG.indexOf(compoundJ)
                        return 1 to composeSyllable(choIdx, jungIdx, newJongIdx).toString()
                    }
                }
            }
        }

        return 0 to next.toString()
    }

    /**
     * Decomposes the last Hangul syllable on backspace into its previous step.
     */
    fun backspaceHangul(prev: Char?): String? {
        if (prev == null || !isSyllable(prev)) return null
        val base = prev.code - '\uAC00'.code
        val choIdx = base / (21 * 28)
        val jungIdx = (base % (21 * 28)) / 28
        val jongIdx = base % 28

        return when {
            jongIdx > 0 -> {
                val split = SPLIT_JONG[JONGSEONG[jongIdx]]
                if (split != null) {
                    composeSyllable(choIdx, jungIdx, JONGSEONG.indexOf(split.first)).toString()
                } else {
                    composeSyllable(choIdx, jungIdx, 0).toString()
                }
            }
            SPLIT_VOWELS.containsKey(JUNGSEONG[jungIdx]) -> {
                val split = SPLIT_VOWELS.getValue(JUNGSEONG[jungIdx])
                composeSyllable(choIdx, JUNGSEONG.indexOf(split.first), 0).toString()
            }
            else -> CHOSEONG[choIdx].toString()
        }
    }

    private val pinyinDict: Map<String, List<String>> = mapOf(
        "ni" to listOf("你", "尼", "泥"),
        "nihao" to listOf("你好", "您好"),
        "hao" to listOf("好", "号", "豪"),
        "wo" to listOf("我", "窝", "握"),
        "woai" to listOf("我爱"),
        "ai" to listOf("爱", "哎", "矮"),
        "ta" to listOf("他", "她", "它"),
        "men" to listOf("们", "门"),
        "de" to listOf("的", "得", "地"),
        "shi" to listOf("是", "时", "十", "事"),
        "bu" to listOf("不", "部", "步"),
        "hen" to listOf("很", "恨"),
        "xie" to listOf("谢", "写", "鞋"),
        "xiexie" to listOf("谢谢"),
        "zhong" to listOf("中", "种", "重"),
        "guo" to listOf("国", "果", "过"),
        "zhongguo" to listOf("中国"),
        "ren" to listOf("人", "认", "任"),
        "da" to listOf("大", "打", "答"),
        "xiao" to listOf("小", "笑", "校"),
        "tian" to listOf("天", "田", "甜"),
        "jin" to listOf("今", "金", "进"),
        "jintian" to listOf("今天"),
        "ming" to listOf("明", "名", "命"),
        "mingtian" to listOf("明天"),
        "lai" to listOf("来", "赖"),
        "qu" to listOf("去", "区", "趣"),
        "kan" to listOf("看", "刊"),
        "shuo" to listOf("说", "硕"),
        "xi" to listOf("喜", "西", "系"),
        "xihuan" to listOf("喜欢"),
        "mei" to listOf("美", "没", "每"),
        "li" to listOf("丽", "里", "力"),
        "boli" to listOf("玻璃"),
        "tou" to listOf("透", "头"),
        "touming" to listOf("透明"),
        "jianpan" to listOf("键盘"),
        "gao" to listOf("高", "搞"),
        "gaoxing" to listOf("高兴"),
        "kuai" to listOf("快", "块"),
        "le" to listOf("了", "乐"),
        "ma" to listOf("吗", "妈", "马"),
        "ba" to listOf("吧", "爸", "八"),
        "zai" to listOf("在", "再"),
        "zaijian" to listOf("再见"),
        "pengyou" to listOf("朋友"),
        "shijie" to listOf("世界"),
        "yin" to listOf("音", "因"),
        "yinyue" to listOf("音乐"),
        "shui" to listOf("水", "谁", "睡"),
        "huo" to listOf("火", "活", "或"),
        "shan" to listOf("山", "闪"),
        "feng" to listOf("风", "峰", "丰"),
        "yu" to listOf("雨", "语", "鱼"),
        "xing" to listOf("星", "行", "兴"),
        "yue" to listOf("月", "越", "乐"),
        "yang" to listOf("阳", "样", "洋"),
        "xue" to listOf("雪", "学"),
        "hua" to listOf("花", "话", "画"),
        "xin" to listOf("心", "新", "信")
    )

    private val japaneseDict: Map<String, List<String>> = mapOf(
        "こん" to listOf("こんにちは", "今", "婚"),
        "あり" to listOf("ありがとう", "有", "在"),
        "おは" to listOf("おはよう", "おはようございます"),
        "さよ" to listOf("さようなら"),
        "よろ" to listOf("よろしく", "よろしくお願いします"),
        "すき" to listOf("好き", "スキー"),
        "あい" to listOf("愛", "会", "相"),
        "とう" to listOf("透明", "東京", "糖"),
        "がら" to listOf("ガラス"),
        "きー" to listOf("キーボード"),
        "ほん" to listOf("本当", "本"),
        "そら" to listOf("空"),
        "ほし" to listOf("星"),
        "ゆき" to listOf("雪", "行き"),
        "はな" to listOf("花", "話")
    )

    fun suggestionsFor(language: LanguageDef, currentToken: String): List<String> {
        val clean = currentToken.trim().lowercase()
        return when {
            language.code == "zh_cn" || language.code == "yue" -> {
                if (clean.isEmpty()) listOf("你好", "谢谢", "透明", "玻璃", "键盘", "✨")
                else {
                    val exact = pinyinDict[clean].orEmpty()
                    val prefix = pinyinDict.entries
                        .filter { it.key.startsWith(clean) && it.key != clean }
                        .flatMap { it.value }
                    (exact + prefix).distinct().take(6)
                }
            }
            language.code == "ja" -> {
                if (clean.isEmpty()) listOf("こんにちは", "ありがとう", "透明", "ガラス", "最高", "✨")
                else {
                    val exact = japaneseDict[clean].orEmpty()
                    val prefix = japaneseDict.entries
                        .filter { it.key.startsWith(clean) && it.key != clean }
                        .flatMap { it.value }
                    (exact + prefix).distinct().take(6)
                }
            }
            language.code == "ko" -> {
                if (clean.isEmpty()) listOf("안녕하세요", "감사합니다", "최고", "유리", "키보드", "🐐")
                else emptyList()
            }
            language.code == "ar" -> listOf("مرحباً", "شكراً", "رائع", "جميل", "✨")
            language.code == "hi" -> listOf("नमस्ते", "धन्यवाद", "शानदार", "ग्लास", "✨")
            language.code == "ru" -> listOf("Привет", "Спасибо", "Класс", "Стекло", "🔥")
            language.code == "es" -> listOf("¡Hola!", "Gracias", "Increíble", "Genial", "🔥")
            language.code == "fr" -> listOf("Bonjour", "Merci", "Génial", "Super", "✨")
            language.code == "de" -> listOf("Hallo", "Danke", "Super", "Glasklar", "🔥")
            else -> listOf(language.samplePhrase, "🐐", "✨", "🔥")
        }
    }
}
