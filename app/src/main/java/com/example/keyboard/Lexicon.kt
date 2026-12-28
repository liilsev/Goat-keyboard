package com.example.keyboard

import android.content.Context
import androidx.compose.runtime.mutableStateOf

/** A frequency-ordered word list: the earlier a word, the more common it is. */
class Lexicon(words: List<String>) {
    val words: List<String> = words
    private val rank = HashMap<String, Int>(words.size * 2).also { map ->
        words.forEachIndexed { i, w -> map.putIfAbsent(w.lowercase(), i) }
    }
    private val sorted: Array<String> = rank.keys.toTypedArray().also { it.sort() }
    private val letters: CharArray =
        words.asSequence().take(3000).flatMap { it.asSequence() }.distinct().toList().toCharArray()

    fun rankOf(word: String): Int? = rank[word.lowercase()]

    /** The most common words starting with [prefix], the prefix itself excluded. */
    fun completions(prefix: String, count: Int): List<String> {
        val p = prefix.lowercase()
        var i = sorted.binarySearch(p).let { if (it < 0) -it - 1 else it + 1 }
        // A letter or two match thousands of words: walking the frequency list is far quicker than sorting them.
        if (p.length <= 2) {
            return words.asSequence().map { it.lowercase() }
                .filter { it.length > p.length && it.startsWith(p) }.distinct().take(count).toList()
        }
        val found = ArrayList<String>()
        while (i < sorted.size && sorted[i].startsWith(p)) found += sorted[i++]
        found.sortBy { rank.getValue(it) }
        return found.take(count)
    }

    /** Known words one mistake away (swapped, wrong, missing or extra letter), most common first. */
    fun corrections(word: String, count: Int): List<String> {
        val w = word.lowercase()
        val found = HashSet<String>()
        fun consider(candidate: String) {
            if (candidate != w && candidate in rank) found += candidate
        }
        for (i in 0..w.length) {
            val head = w.substring(0, i)
            val tail = w.substring(i)
            if (tail.isNotEmpty()) consider(head + tail.substring(1))
            if (tail.length > 1) consider(head + tail[1] + tail[0] + tail.substring(2))
            for (c in letters) {
                consider(head + c + tail)
                if (tail.isNotEmpty()) consider(head + c + tail.substring(1))
            }
        }
        return found.sortedBy { rank.getValue(it) }.take(count)
    }
}

/** The word lists shipped with the app, loaded in the background on first use. */
object Lexicons {
    private val loaded = HashMap<String, Lexicon>()
    private val loading = HashSet<String>()
    private var context: Context? = null

    /** Changes when a list finishes loading, so suggestions are worked out again. */
    val version = mutableStateOf(0)

    fun init(context: Context) {
        this.context = context.applicationContext
    }

    private fun fileFor(code: String): String? = when {
        code.startsWith("en") -> "en"
        code == "fr" -> "fr"
        code == "ar" -> "ar"
        else -> null
    }

    @Synchronized
    fun of(code: String): Lexicon? {
        val file = fileFor(code) ?: return null
        loaded[file]?.let { return it }
        val app = context ?: return null
        if (loading.add(file)) {
            Thread {
                val words = runCatching {
                    app.assets.open("dict/$file.txt").bufferedReader().useLines { lines ->
                        lines.filter { it.isNotBlank() }.toList()
                    }
                }.getOrDefault(emptyList())
                val lexicon = Lexicon(words)
                synchronized(this) { loaded[file] = lexicon }
                version.value++
            }.start()
        }
        return null
    }
}

/** Tunisian Arabic written in Latin letters, offered when Arabizi is switched on. */
object Arabizi {
    val words: Set<String> = """
        salam aslema 3aslema chnowa chnou chniya chkoun kifech kifesh 3lech 3leh 9adech 9addech waktech wa9teh win winek
        labes hamdoullah 3aychek 3ayshek yaatik sa7a sahbi sa7bi sa7biti khouya okhti 5ouya barcha chwaya yezzi mazel
        tawa ghodwa lbera7 elyoum lyoum sbe7 sba7 el5ir lkhir nhar tsba7 3la 3andek 3andi 3andou famma mafammech
        mouch moch manich mani7 mlih behi bahi mrigel mrigl n7eb nheb t7eb ya7eb na3mel ta3mel 3mel nemchi temchi emchi
        njik tji ija ejja nchallah inchallah w9et wa9t dar 5edma khedma flous 7aja haja hkeya 7keya 7ata bech besh
        nadhem n3ayet 3ayetli kalmni 9oli 9olli fhemt fhemtek ma3lich samahni samhni mabrouk sahha ramdhanek 3idek
        brabi rabi ma3ak m3ak wallah wlah mela ama ema khater 5ater baad ba3d 9bal fou9 louta hna ghadi lahna
        yesser barka 7lowa mizyen khayeb ta3ban fed fadit nrqod norqod fatour 3cha ftour ma9rouna kosksi 9ahwa tay
    """.trim().split(Regex("\\s+")).toSet()
}
