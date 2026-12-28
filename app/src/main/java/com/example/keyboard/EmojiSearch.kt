package com.example.keyboard

import android.content.Context

/** Finding emojis by their Unicode names, and remembering the ones used lately. */
object EmojiSearch {
    private val aliases = mapOf(
        "love" to "❤️ 🥰 😍 😘 🫶", "heart" to "❤️ 🩵 💜 💙 💚 💛 🧡 🩷 🖤 🤍", "laugh" to "😂 🤣 😆 😄",
        "cry" to "😭 😢 🥺", "sad" to "😢 😭 🥺", "happy" to "😊 😁 😄 🥳", "angry" to "😡 😤", "cool" to "😎",
        "fire" to "🔥", "goat" to "🐐", "ok" to "👌 👍", "yes" to "👍", "no" to "👎", "sleep" to "😴",
        "party" to "🥳 🎉 🎊", "think" to "🤔", "pray" to "🙏", "coffee" to "☕", "tunisia" to "🇹🇳",
    )

    private val names: List<Pair<String, String>> by lazy {
        EmojiData.categories.flatMap { it.emojis }.distinct().map { emoji ->
            emoji to (Character.getName(emoji.codePointAt(0))?.lowercase() ?: "")
        }
    }

    fun search(query: String, count: Int = 30): List<String> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val nicknames = aliases.filterKeys { it.startsWith(q) }.values.flatMap { it.split(" ") }
        val byName = names.filter { (_, name) -> name.split(' ', '-').any { it.startsWith(q) } }.map { it.first }
        return (nicknames + byName).distinct().take(count)
    }

    private fun store(context: Context) = context.getSharedPreferences("goat_emoji", Context.MODE_PRIVATE)

    fun recents(context: Context): List<String> =
        store(context).getString("recent", "").orEmpty().split(" ").filter { it.isNotEmpty() }

    fun used(context: Context, emoji: String) {
        val list = (listOf(emoji) + recents(context)).distinct().take(32)
        store(context).edit().putString("recent", list.joinToString(" ")).apply()
    }
}
