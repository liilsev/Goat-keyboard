package com.example.keyboard

enum class ScriptGroup(val label: String) {
    ALL("All"),
    LATIN("Latin"),
    CYRILLIC("Cyrillic"),
    ARABIC("Arabic"),
    INDIC("Indic"),
    CJK("CJK"),
    SE_ASIAN("SE Asian"),
    OTHER("More Scripts")
}

enum class LayoutMode {
    ALPHA,
    SYMBOLS_1,
    SYMBOLS_2,
    EMOJI
}

enum class ShiftState {
    OFF,
    ONCE,
    LOCKED
}

enum class KeyAction {
    CHAR,
    SHIFT,
    BACKSPACE,
    ENTER,
    SPACE,
    MODE_SYMBOLS,
    MODE_ALPHA,
    MODE_SYMBOLS_2,
    MODE_EMOJI,
    GLOBE
}

data class LanguageDef(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val shortBadge: String,
    val scriptGroup: ScriptGroup,
    val layoutId: String,
    val isRtl: Boolean = false,
    val spaceLabel: String = nativeName,
    val samplePhrase: String = "Hello!",
    val extraAlternates: Map<String, List<String>> = emptyMap(),
    val inputHint: String? = null
)

data class KeyboardLayout(
    val id: String,
    val row1: List<String>,
    val row2: List<String>,
    val row3: List<String>,
    val row1Shifted: List<String> = row1.map { it.uppercase() },
    val row2Shifted: List<String> = row2.map { it.uppercase() },
    val row3Shifted: List<String> = row3.map { it.uppercase() },
    val hasShiftCase: Boolean = true,
    val alternates: Map<String, List<String>> = emptyMap(),
    val numberRow: List<String> = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
)

data class EmojiCategory(
    val id: String,
    val icon: String,
    val label: String,
    val emojis: List<String>
)

object EmojiData {
    val categories: List<EmojiCategory> = listOf(
        EmojiCategory(
            id = "smileys",
            icon = "😀",
            label = "Faces",
            emojis = listOf(
                "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣",
                "😊", "😇", "🙂", "😉", "😍", "🥰", "😘", "😋",
                "😎", "🤩", "🥳", "😏", "😌", "🤔", "🤗", "🤭",
                "😴", "🤤", "😮", "😲", "😳", "🥺", "😢", "😭",
                "😤", "😡", "🤯", "😱", "🫠", "🫡", "🫶", "🤝"
            )
        ),
        EmojiCategory(
            id = "gestures",
            icon = "🐐",
            label = "Vibes",
            emojis = listOf(
                "🐐", "🔥", "✨", "💎", "🧊", "⚡", "🌟", "💫",
                "👑", "💯", "🚀", "🎯", "🏆", "🎉", "🎊", "💥",
                "👍", "👎", "👏", "🙌", "🙏", "✌️", "🤞", "🤟",
                "👌", "🤌", "💪", "🦾", "👀", "🧠", "❤️", "🩵",
                "💜", "🖤", "🤍", "💙", "💚", "💛", "🧡", "🩷"
            )
        ),
        EmojiCategory(
            id = "nature",
            icon = "🌙",
            label = "Nature",
            emojis = listOf(
                "🌙", "⭐", "🌌", "Aurora", "❄️", "🌊", "🌈", "☀️",
                "🌸", "🌺", "🌹", "🍀", "🌿", "🌴", "🍁", "🦋",
                "🐺", "🦅", "🐬", "🐋", "🦊", "🐈", "🐕", "🦁",
                "🌍", "🌎", "🌏", "🪐", "☄️", "⛅", "🌧️", "⚡"
            ).filter { it != "Aurora" }
        ),
        EmojiCategory(
            id = "objects",
            icon = "⌨️",
            label = "Tech",
            emojis = listOf(
                "⌨️", "📱", "💻", "🖥️", "🎧", "🎮", "📷", "🎬",
                "🎵", "🎶", "🎤", "🎹", "☕", "🍵", "🍕", "🍔",
                "🍣", "🍜", "🥐", "🍩", "✈️", "🚗", "🏎️", "🛸",
                "⏳", "💡", "🔑", "🔒", "📌", "📝", "📚", "🎨"
            )
        )
    )
}
