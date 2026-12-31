package com.example.keyboard

object ScriptLayouts {

    val latinAlternates: Map<String, List<String>> = mapOf(
        "a" to listOf("à", "á", "â", "ä", "ã", "å", "æ", "ā", "ă", "ą"),
        "c" to listOf("ç", "ć", "č", "ĉ", "ċ"),
        "d" to listOf("ď", "đ", "ð"),
        "e" to listOf("è", "é", "ê", "ë", "ē", "ė", "ę", "ě", "ệ", "ế"),
        "g" to listOf("ğ", "ġ", "ģ", "ĝ"),
        "h" to listOf("ĥ", "ħ"),
        "i" to listOf("ì", "í", "î", "ï", "ī", "į", "ı"),
        "j" to listOf("ĵ"),
        "k" to listOf("ķ", "ĸ"),
        "l" to listOf("ł", "ĺ", "ľ", "ŀ"),
        "n" to listOf("ñ", "ń", "ň", "ņ", "ŋ"),
        "o" to listOf("ò", "ó", "ô", "ö", "õ", "ø", "ō", "ő", "œ"),
        "r" to listOf("ř", "ŕ", "ŗ"),
        "s" to listOf("ß", "ś", "š", "ş", "ș", "ŝ"),
        "t" to listOf("ť", "ţ", "ț", "þ"),
        "u" to listOf("ù", "ú", "û", "ü", "ū", "ů", "ű", "ų", "ư"),
        "w" to listOf("ŵ", "ẁ", "ẃ", "ẅ"),
        "y" to listOf("ý", "ÿ", "ŷ"),
        "z" to listOf("ž", "ź", "ż"),
        "?" to listOf("¿", "؟"),
        "!" to listOf("¡"),
        "$" to listOf("€", "£", "¥", "₹", "₩", "₽", "₺", "₫"),
        "." to listOf(",", "!", "?", "…", "।", "。")
    )

    val symbolsLayer1 = KeyboardLayout(
        id = "symbols_1",
        row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        row2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/"),
        row3 = listOf("*", "\"", "'", ":", ";", "!", "?"),
        hasShiftCase = false,
        alternates = mapOf(
            "$" to listOf("€", "£", "¥", "₹", "₩", "₽", "₺", "₿", "¢"),
            "-" to listOf("–", "—", "•"),
            "\"" to listOf("«", "»", "“", "”"),
            "'" to listOf("‘", "’", "`"),
            "?" to listOf("¿", "؟"),
            "!" to listOf("¡"),
            "1" to listOf("¹", "½", "⅓", "¼"),
            "2" to listOf("²", "⅔"),
            "3" to listOf("³", "¾")
        )
    )

    val symbolsLayer2 = KeyboardLayout(
        id = "symbols_2",
        row1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "Δ"),
        row2 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\"),
        row3 = listOf("%", "©", "®", "™", "✓", "[", "]"),
        hasShiftCase = false,
        alternates = mapOf(
            "=" to listOf("≠", "≈", "≤", "≥", "±"),
            "£" to listOf("₹", "₩", "₽", "₺", "₪", "₫")
        )
    )

    private val layouts: Map<String, KeyboardLayout> = mapOf(
        // ─── LATIN ────────────────────────────────────────────
        "qwerty" to KeyboardLayout(
            id = "qwerty",
            row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            row3 = listOf("z", "x", "c", "v", "b", "n", "m"),
            alternates = latinAlternates
        ),
        "dvorak" to KeyboardLayout(
            id = "dvorak",
            row1 = listOf("'", ",", ".", "p", "y", "f", "g", "c", "r", "l"),
            row2 = listOf("a", "o", "e", "u", "i", "d", "h", "t", "n", "s"),
            row3 = listOf(";", "q", "j", "k", "x", "b", "m", "w", "v", "z"),
            alternates = latinAlternates
        ),
        "colemak" to KeyboardLayout(
            id = "colemak",
            row1 = listOf("q", "w", "f", "p", "g", "j", "l", "u", "y", ";"),
            row2 = listOf("a", "r", "s", "t", "d", "h", "n", "e", "i", "o"),
            row3 = listOf("z", "x", "c", "v", "b", "k", "m"),
            alternates = latinAlternates
        ),
        "qwerty_es" to KeyboardLayout(
            id = "qwerty_es",
            row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ñ"),
            row3 = listOf("z", "x", "c", "v", "b", "n", "m"),
            alternates = latinAlternates
        ),
        "azerty" to KeyboardLayout(
            id = "azerty",
            row1 = listOf("a", "z", "e", "r", "t", "y", "u", "i", "o", "p"),
            row2 = listOf("q", "s", "d", "f", "g", "h", "j", "k", "l", "m"),
            row3 = listOf("w", "x", "c", "v", "b", "n", "é"),
            alternates = latinAlternates
        ),
        "qwertz" to KeyboardLayout(
            id = "qwertz",
            row1 = listOf("q", "w", "e", "r", "t", "z", "u", "i", "o", "p", "ü"),
            row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ö", "ä"),
            row3 = listOf("y", "x", "c", "v", "b", "n", "m", "ß"),
            alternates = latinAlternates
        ),
        "nordic" to KeyboardLayout(
            id = "nordic",
            row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p", "å"),
            row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ö", "ä"),
            row3 = listOf("z", "x", "c", "v", "b", "n", "m"),
            alternates = latinAlternates
        ),
        "nordic_no" to KeyboardLayout(
            id = "nordic_no",
            row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p", "å"),
            row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ø", "æ"),
            row3 = listOf("z", "x", "c", "v", "b", "n", "m"),
            alternates = latinAlternates
        ),
        "turkish" to KeyboardLayout(
            id = "turkish",
            row1 = listOf("q", "w", "e", "r", "t", "y", "u", "ı", "o", "p", "ğ", "ü"),
            row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ş", "i"),
            row3 = listOf("z", "x", "c", "v", "b", "n", "m", "ö", "ç"),
            alternates = latinAlternates
        ),
        "icelandic" to KeyboardLayout(
            id = "icelandic",
            row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p", "ð"),
            row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "æ", "ö"),
            row3 = listOf("z", "x", "c", "v", "b", "n", "m", "þ"),
            alternates = latinAlternates
        ),

        // ─── CYRILLIC ─────────────────────────────────────────
        "cyrillic_ru" to KeyboardLayout(
            id = "cyrillic_ru",
            row1 = listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"),
            row2 = listOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э"),
            row3 = listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю"),
            alternates = mapOf(
                "е" to listOf("ё", "є", "э"),
                "ь" to listOf("ъ"),
                "и" to listOf("і", "ї", "й"),
                "г" to listOf("ґ", "ғ"),
                "у" to listOf("ў", "ү", "ұ"),
                "о" to listOf("ө"),
                "н" to listOf("ң"),
                "к" to listOf("қ"),
                "х" to listOf("һ"),
                "а" to listOf("ә")
            )
        ),
        "cyrillic_uk" to KeyboardLayout(
            id = "cyrillic_uk",
            row1 = listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"),
            row2 = listOf("ф", "і", "в", "а", "п", "р", "о", "л", "д", "ж", "є"),
            row3 = listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю"),
            alternates = mapOf(
                "і" to listOf("ї"),
                "г" to listOf("ґ"),
                "и" to listOf("ы"),
                "є" to listOf("э"),
                "ь" to listOf("ъ")
            )
        ),
        "cyrillic_bg" to KeyboardLayout(
            id = "cyrillic_bg",
            row1 = listOf("я", "в", "е", "р", "т", "ъ", "у", "и", "о", "п", "ш"),
            row2 = listOf("а", "с", "д", "ф", "г", "х", "й", "к", "л", "щ"),
            row3 = listOf("з", "ь", "ц", "ж", "б", "н", "м", "ч", "ю")
        ),
        "cyrillic_sr" to KeyboardLayout(
            id = "cyrillic_sr",
            row1 = listOf("љ", "њ", "е", "р", "т", "з", "у", "и", "о", "п", "ш"),
            row2 = listOf("а", "с", "д", "ф", "г", "х", "ј", "к", "л", "ч", "ћ"),
            row3 = listOf("ѕ", "џ", "ц", "в", "б", "н", "м", "ђ", "ж")
        ),

        // ─── ARABIC & PERSO-ARABIC (RTL) ──────────────────────
        "arabic" to KeyboardLayout(
            id = "arabic",
            row1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
            row2 = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
            row3 = listOf("ئ", "ء", "ؤ", "ر", "ذ", "لا", "ى", "ة", "و", "ز", "ظ"),
            hasShiftCase = false,
            numberRow = listOf("١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠"),
            alternates = mapOf(
                "ا" to listOf("أ", "إ", "آ", "ٱ", "َ", "ُ", "ِ", "ّ", "ْ"),
                "ه" to listOf("ة", "ھ"),
                "ي" to listOf("ى", "ئ", "ے"),
                "و" to listOf("ؤ"),
                "د" to listOf("ڈ"),
                "ذ" to listOf("ژ"),
                "ر" to listOf("ڑ"),
                "ز" to listOf("ژ"),
                "ج" to listOf("چ"),
                "ك" to listOf("ک", "گ"),
                "ب" to listOf("پ")
            )
        ),
        "persian" to KeyboardLayout(
            id = "persian",
            row1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
            row2 = listOf("ش", "س", "ی", "ب", "ل", "ا", "ت", "ن", "م", "ک", "گ"),
            row3 = listOf("ظ", "ط", "ز", "ر", "ذ", "د", "پ", "و", "چ", "ژ"),
            hasShiftCase = false,
            numberRow = listOf("۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۰"),
            alternates = mapOf(
                "ا" to listOf("آ", "أ", "إ", "ء"),
                "و" to listOf("ؤ"),
                "ی" to listOf("ئ", "ي")
            )
        ),
        "urdu" to KeyboardLayout(
            id = "urdu",
            row1 = listOf("ق", "و", "ع", "ر", "ت", "ے", "ء", "ی", "ہ", "پ"),
            row2 = listOf("ا", "س", "د", "ف", "گ", "ح", "ج", "ک", "ل", "ط"),
            row3 = listOf("ز", "ش", "چ", "ٹ", "ب", "ن", "م", "ڈ", "ڑ"),
            hasShiftCase = false,
            numberRow = listOf("۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۰"),
            alternates = mapOf(
                "ا" to listOf("آ", "أ"),
                "ن" to listOf("ں"),
                "ہ" to listOf("ھ", "ة"),
                "ز" to listOf("ذ", "ژ", "ض", "ظ"),
                "س" to listOf("ص", "ث"),
                "ک" to listOf("خ"),
                "ی" to listOf("ئ", "ے")
            )
        ),

        // ─── INDIC / BRAHMIC SCRIPTS ──────────────────────────
        "devanagari" to KeyboardLayout(
            id = "devanagari",
            row1 = listOf("क", "ख", "ग", "घ", "च", "छ", "ज", "झ", "ट", "ठ", "ड"),
            row2 = listOf("त", "थ", "द", "ध", "न", "प", "फ", "ब", "भ", "म", "य"),
            row3 = listOf("र", "ल", "व", "श", "ष", "स", "ह", "ा", "ि", "ी", "्"),
            row1Shifted = listOf("अ", "आ", "इ", "ई", "उ", "ऊ", "ए", "ऐ", "ओ", "औ", "ऋ"),
            row2Shifted = listOf("ु", "ू", "े", "ै", "ो", "ौ", "ं", "ः", "ँ", "़", "ढ"),
            row3Shifted = listOf("ण", "ङ", "ञ", "क्ष", "त्र", "ज्ञ", "श्र", "ळ", "ऑ", "ॅ", "।"),
            hasShiftCase = true,
            numberRow = listOf("१", "२", "३", "४", "५", "६", "७", "८", "९", "०"),
            alternates = mapOf(
                "ा" to listOf("ा", "ि", "ी", "ु", "ू", "े", "ै", "ो", "ौ", "ं", "ँ", "्"),
                "क" to listOf("क़", "क्ष"),
                "ज" to listOf("ज़", "ज्ञ"),
                "फ" to listOf("फ़"),
                "ड" to listOf("ड़", "ढ", "ढ़")
            )
        ),
        "bengali" to KeyboardLayout(
            id = "bengali",
            row1 = listOf("ক", "খ", "গ", "ঘ", "চ", "ছ", "জ", "ঝ", "ট", "ঠ", "ড"),
            row2 = listOf("ত", "থ", "দ", "ধ", "ন", "প", "ফ", "ব", "ভ", "ম", "য"),
            row3 = listOf("র", "ল", "শ", "ষ", "স", "হ", "া", "ি", "ী", "ু", "্"),
            row1Shifted = listOf("অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ", "ঋ"),
            row2Shifted = listOf("ূ", "ৃ", "ে", "ৈ", "ো", "ৌ", "ং", "ঃ", "ঁ", "ড়", "ঢ়"),
            row3Shifted = listOf("ণ", "ঙ", "ঞ", "য়", "ৎ", "ঢ", "ড়", "ড়", "ৰ", "ৱ", "।"),
            numberRow = listOf("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০")
        ),
        "gurmukhi" to KeyboardLayout(
            id = "gurmukhi",
            row1 = listOf("ਕ", "ਖ", "ਗ", "ਘ", "ਚ", "ਛ", "ਜ", "ਝ", "ਟ", "ਠ", "ਡ"),
            row2 = listOf("ਤ", "ਥ", "ਦ", "ਧ", "ਨ", "ਪ", "ਫ", "ਬ", "ਭ", "ਮ", "ਯ"),
            row3 = listOf("ਰ", "ਲ", "ਵ", "ਸ਼", "ਸ", "ਹ", "ਾ", "ਿ", "ੀ", "ੁ", "੍"),
            row1Shifted = listOf("ਅ", "ਆ", "ਇ", "ਈ", "ਉ", "ਊ", "ਏ", "ਐ", "ਓ", "ਔ", "ੴ"),
            row2Shifted = listOf("ੂ", "ੇ", "ੈ", "ੋ", "ੌ", "ੰ", "ੱ", "ਂ", "ੜ", "ਢ", "ਣ"),
            row3Shifted = listOf("ਖ਼", "ਗ਼", "ਜ਼", "ਫ਼", "ਲ਼", "ੲ", "ੳ", "ਙ", "ਞ", "॥", "।"),
            numberRow = listOf("੧", "੨", "੩", "੪", "੫", "੬", "੭", "੮", "੯", "੦")
        ),
        "gujarati" to KeyboardLayout(
            id = "gujarati",
            row1 = listOf("ક", "ખ", "ગ", "ઘ", "ચ", "છ", "જ", "ઝ", "ટ", "ઠ", "ડ"),
            row2 = listOf("ત", "થ", "દ", "ધ", "ન", "પ", "ફ", "બ", "ભ", "મ", "ય"),
            row3 = listOf("ર", "લ", "વ", "શ", "ષ", "સ", "હ", "ા", "િ", "ી", "્"),
            row1Shifted = listOf("અ", "આ", "ઇ", "ઈ", "ઉ", "ઊ", "એ", "ઐ", "ઓ", "ઔ", "ઋ"),
            row2Shifted = listOf("ુ", "ૂ", "ે", "ૈ", "ો", "ૌ", "ં", "ઃ", "ઁ", "ળ", "ઢ"),
            row3Shifted = listOf("ણ", "ઙ", "ઞ", "ક્ષ", "જ્ઞ", "ૐ", "ઍ", "ઑ", "ૅ", "ૉ", "।"),
            numberRow = listOf("૧", "૨", "૩", "૪", "૫", "૬", "૭", "૮", "૯", "૦")
        ),
        "odia" to KeyboardLayout(
            id = "odia",
            row1 = listOf("କ", "ଖ", "ଗ", "ଘ", "ଚ", "ଛ", "ଜ", "ଝ", "ଟ", "ଠ", "ଡ"),
            row2 = listOf("ତ", "ଥ", "ଦ", "ଧ", "ନ", "ପ", "ଫ", "ବ", "ଭ", "ମ", "ଯ"),
            row3 = listOf("ର", "ଲ", "ଳ", "ଶ", "ଷ", "ସ", "ହ", "ା", "ି", "ୀ", "୍"),
            row1Shifted = listOf("ଅ", "ଆ", "ଇ", "ଈ", "ଉ", "ଊ", "ଏ", "ଐ", "ଓ", "ଔ", "ଋ"),
            row2Shifted = listOf("ୁ", "ୂ", "େ", "ୈ", "ୋ", "ୌ", "ଂ", "ଃ", "ଁ", "ଡ଼", "ଢ଼"),
            row3Shifted = listOf("ଣ", "ଙ", "ଞ", "ୟ", "ୱ", "ଢ", "କ୍ଷ", "ଜ୍ଞ", "।", "॥", "ଽ"),
            numberRow = listOf("୧", "୨", "୩", "୪", "୫", "୬", "୭", "୮", "୯", "୦")
        ),
        "tamil" to KeyboardLayout(
            id = "tamil",
            row1 = listOf("அ", "ஆ", "இ", "ஈ", "உ", "ஊ", "எ", "ஏ", "ஐ", "ஒ", "ஓ"),
            row2 = listOf("க", "ங", "ச", "ஞ", "ட", "ண", "த", "ந", "ப", "ம", "ய"),
            row3 = listOf("ர", "ல", "வ", "ழ", "ள", "ற", "ன", "ா", "ி", "ீ", "்"),
            row1Shifted = listOf("ஔ", "ஃ", "ஜ", "ஷ", "ஸ", "ஹ", "க்ஷ", "ஸ்ரீ", "ு", "ூ", "ெ"),
            row2Shifted = listOf("ே", "ை", "ொ", "ோ", "ௌ", "ௐ", "௹", "௺", "௳", "௴", "௵"),
            row3Shifted = listOf("௶", "௷", "௸", "।", "॥", "—", "‘", "’", "“", "”", "…")
        ),
        "telugu" to KeyboardLayout(
            id = "telugu",
            row1 = listOf("క", "ఖ", "గ", "ఘ", "చ", "ఛ", "జ", "ఝ", "ట", "ఠ", "డ"),
            row2 = listOf("త", "థ", "ద", "ధ", "న", "ప", "ఫ", "బ", "భ", "మ", "య"),
            row3 = listOf("ర", "ల", "వ", "శ", "ష", "స", "హ", "ా", "ి", "ీ", "్"),
            row1Shifted = listOf("అ", "ఆ", "ఇ", "ఈ", "ఉ", "ఊ", "ఎ", "ఏ", "ఐ", "ఒ", "ఓ"),
            row2Shifted = listOf("ు", "ూ", "ె", "ే", "ై", "ొ", "ో", "ౌ", "ం", "ః", "ఢ"),
            row3Shifted = listOf("ణ", "ళ", "ఱ", "ఙ", "ఞ", "ఔ", "ఋ", "ఁ", "।", "॥", "ॐ")
        ),
        "kannada" to KeyboardLayout(
            id = "kannada",
            row1 = listOf("ಕ", "ಖ", "ಗ", "ಘ", "ಚ", "ಛ", "ಜ", "ಝ", "ಟ", "ಠ", "ಡ"),
            row2 = listOf("ತ", "ಥ", "ದ", "ಧ", "ನ", "ಪ", "ಫ", "ಬ", "ಭ", "ಮ", "ಯ"),
            row3 = listOf("ರ", "ಲ", "ವ", "ಶ", "ಷ", "ಸ", "ಹ", "ಾ", "ಿ", "ೀ", "್"),
            row1Shifted = listOf("ಅ", "ಆ", "ಇ", "ಈ", "ಉ", "ಊ", "ಎ", "ಏ", "ಐ", "ಒ", "ಓ"),
            row2Shifted = listOf("ು", "ೂ", "ೆ", "ೇ", "ೈ", "ೊ", "ೋ", "ೌ", "ಂ", "ಃ", "ಢ"),
            row3Shifted = listOf("ಣ", "ಳ", "ಱ", "ಙ", "ಞ", "ಔ", "ಋ", "ಽ", "।", "॥", "ॐ")
        ),
        "malayalam" to KeyboardLayout(
            id = "malayalam",
            row1 = listOf("ക", "ഖ", "ഗ", "ഘ", "ച", "ഛ", "ജ", "ഝ", "ട", "ഠ", "ഡ"),
            row2 = listOf("ത", "ഥ", "ദ", "ധ", "ന", "പ", "ഫ", "ബ", "ഭ", "മ", "യ"),
            row3 = listOf("ര", "ല", "വ", "ശ", "ഷ", "സ", "ഹ", "ാ", "ി", "ീ", "്"),
            row1Shifted = listOf("അ", "ആ", "ഇ", "ഈ", "ഉ", "ഊ", "എ", "ഏ", "ഐ", "ഒ", "ഓ"),
            row2Shifted = listOf("ു", "ൂ", "െ", "േ", "ൈ", "ൊ", "ോ", "ൌ", "ം", "ഃ", "ഢ"),
            row3Shifted = listOf("ണ", "ള", "ഴ", "റ", "ങ", "ഞ", "ഔ", "ഋ", "ൽ", "ൻ", "ർ")
        ),
        "sinhala" to KeyboardLayout(
            id = "sinhala",
            row1 = listOf("ක", "ඛ", "ග", "ඝ", "ච", "ඡ", "ජ", "ට", "ඨ", "ඩ", "ත"),
            row2 = listOf("ථ", "ද", "ධ", "න", "ප", "ඵ", "බ", "භ", "ම", "ය", "ර"),
            row3 = listOf("ල", "ව", "ශ", "ෂ", "ස", "හ", "ළ", "ා", "ි", "ී", "්"),
            row1Shifted = listOf("අ", "ආ", "ඇ", "ඈ", "ඉ", "ඊ", "උ", "ඌ", "එ", "ඒ", "ඔ"),
            row2Shifted = listOf("ු", "ූ", "ෙ", "ේ", "ෛ", "ො", "ෝ", "ෞ", "ං", "ඃ", "ණ"),
            row3Shifted = listOf("ඟ", "ඬ", "ඳ", "ඹ", "ඥ", "ඓ", "ඕ", "ඖ", "ෆ", "ඞ", "෴")
        ),

        // ─── EAST ASIAN (CJK) ─────────────────────────────────
        "korean" to KeyboardLayout(
            id = "korean",
            row1 = listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅛ", "ㅕ", "ㅑ", "ㅐ", "ㅔ"),
            row2 = listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ", "ㅣ"),
            row3 = listOf("ㅋ", "ㅌ", "ㅊ", "ㅍ", "ㅠ", "ㅜ", "ㅡ"),
            row1Shifted = listOf("ㅃ", "ㅉ", "ㄸ", "ㄲ", "ㅆ", "ㅛ", "ㅕ", "ㅑ", "ㅒ", "ㅖ"),
            row2Shifted = listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ", "ㅣ"),
            row3Shifted = listOf("ㅋ", "ㅌ", "ㅊ", "ㅍ", "ㅠ", "ㅜ", "ㅡ"),
            hasShiftCase = true
        ),
        "japanese_kana" to KeyboardLayout(
            id = "japanese_kana",
            row1 = listOf("あ", "か", "さ", "た", "な", "は", "ま", "や", "ら", "わ"),
            row2 = listOf("い", "き", "し", "ち", "に", "ひ", "み", "ゆ", "り", "を"),
            row3 = listOf("う", "く", "す", "つ", "ぬ", "ふ", "む", "よ", "る", "ん"),
            row1Shifted = listOf("え", "け", "せ", "て", "ね", "へ", "め", "っ", "れ", "ー"),
            row2Shifted = listOf("お", "こ", "そ", "と", "の", "ほ", "も", "ゃ", "ろ", "、"),
            row3Shifted = listOf("が", "ざ", "だ", "ば", "ぱ", "ゅ", "ょ", "。", "？", "！"),
            hasShiftCase = true,
            alternates = mapOf(
                "あ" to listOf("あ", "い", "う", "え", "お", "ぁ", "ぃ", "ぅ", "ぇ", "ぉ"),
                "か" to listOf("か", "き", "く", "け", "こ", "が", "ぎ", "ぐ", "げ", "ご"),
                "さ" to listOf("さ", "し", "す", "せ", "そ", "ざ", "じ", "ず", "ぜ", "ぞ"),
                "た" to listOf("た", "ち", "つ", "て", "と", "だ", "ぢ", "づ", "で", "ど", "っ"),
                "な" to listOf("な", "に", "ぬ", "ね", "の"),
                "は" to listOf("は", "ひ", "ふ", "へ", "ほ", "ば", "び", "ぶ", "べ", "ぼ", "ぱ", "ぴ", "ぷ", "ぺ", "ぽ"),
                "ま" to listOf("ま", "み", "む", "め", "も"),
                "や" to listOf("や", "ゆ", "よ", "ゃ", "ゅ", "ょ"),
                "ら" to listOf("ら", "り", "る", "れ", "ろ"),
                "わ" to listOf("わ", "を", "ん", "ー")
            )
        ),
        "zhuyin" to KeyboardLayout(
            id = "zhuyin",
            row1 = listOf("ㄅ", "ㄉ", "ˇ", "ˋ", "ㄓ", "ˊ", "˙", "ㄚ", "ㄞ", "ㄢ", "ㄦ"),
            row2 = listOf("ㄆ", "ㄊ", "ㄍ", "ㄐ", "ㄔ", "ㄗ", "ㄧ", "ㄛ", "ㄟ", "ㄣ"),
            row3 = listOf("ㄇ", "ㄋ", "ㄎ", "ㄑ", "ㄕ", "ㄘ", "ㄨ", "ㄜ", "ㄠ", "ㄤ"),
            row1Shifted = listOf("ㄈ", "ㄌ", "ㄏ", "ㄒ", "ㄖ", "ㄙ", "ㄩ", "ㄝ", "ㄡ", "ㄥ", "，"),
            row2Shifted = listOf("。", "？", "！", "：", "；", "、", "（", "）", "「", "」"),
            row3Shifted = listOf("…", "—", "·", "《", "》", "～", "＠", "＃", "￥", "％"),
            hasShiftCase = true
        ),

        // ─── SOUTHEAST ASIAN ──────────────────────────────────
        "thai" to KeyboardLayout(
            id = "thai",
            row1 = listOf("ๆ", "ไ", "ำ", "พ", "ะ", "ั", "ี", "ร", "น", "ย", "บ"),
            row2 = listOf("ฟ", "ห", "ก", "ด", "เ", "้", "่", "า", "ส", "ว", "ง"),
            row3 = listOf("ผ", "ป", "แ", "อ", "ิ", "ื", "ท", "ม", "ใ", "ฝ"),
            row1Shifted = listOf("ฎ", "ฑ", "ธ", "ณ", "ญ", "ฐ", "ฆ", "ฏ", "โ", "ฌ", "็"),
            row2Shifted = listOf("ฤ", "ฆ", "ฏ", "โ", "ฌ", "็", "๋", "ษ", "ศ", "ซ", "ฉ"),
            row3Shifted = listOf("ฮ", "ฬ", "ฒ", "ฦ", "ถ", "ข", "ค", "ต", "จ", "ช"),
            numberRow = listOf("๑", "๒", "๓", "๔", "๕", "๖", "๗", "๘", "๙", "๐")
        ),
        "lao" to KeyboardLayout(
            id = "lao",
            row1 = listOf("ຢ", "ຟ", "ໂ", "ຖ", "ຸ", "ູ", "ຄ", "ຕ", "ຈ", "ຂ", "ຊ"),
            row2 = listOf("ໄ", "ຳ", "ພ", "ະ", "ິ", "ີ", "ຮ", "ນ", "ຍ", "ບ", "ລ"),
            row3 = listOf("ຜ", "ປ", "ແ", "ອ", "ຶ", "ື", "ທ", "ມ", "ໃ", "ຝ"),
            row1Shifted = listOf("ົ", "ໜ", "ໝ", "ກ", "ດ", "ເ", "້", "່", "າ", "ສ", "ວ"),
            row2Shifted = listOf("ງ", "ຫ", "ຫຼ", "ຣ", "ຢ", "ຟ", "ໂ", "ຖ", "ຄ", "ຕ", "ຈ"),
            row3Shifted = listOf("ຂ", "ຊ", "ພ", "ນ", "ຍ", "ບ", "ລ", "ຮ", "ໆ", "ຯ"),
            numberRow = listOf("໑", "໒", "໓", "໔", "໕", "໖", "໗", "໘", "໙", "໐")
        ),
        "khmer" to KeyboardLayout(
            id = "khmer",
            row1 = listOf("ឆ", "ឹ", "េ", "រ", "ត", "យ", "ុ", "ិ", "ោ", "ផ", "ៀ"),
            row2 = listOf("ា", "ស", "ដ", "ថ", "ង", "ហ", "្", "ក", "ល", "ើ", "់"),
            row3 = listOf("ឋ", "ខ", "ច", "វ", "ប", "ន", "ម", "ុ", "។", "៊"),
            row1Shifted = listOf("ឈ", "ឺ", "ែ", "ឬ", "ទ", "ួ", "ូ", "ី", "ៅ", "ភ", "ឿ"),
            row2Shifted = listOf("ាំ", "ៃ", "ឌ", "ធ", "អ", "ះ", "ញ", "គ", "ឡ", "ោះ", "៉"),
            row3Shifted = listOf("ឍ", "ឃ", "ជ", "ព", "ណ", "ំ", "ុ", "៛", "ៗ", "៖"),
            numberRow = listOf("១", "២", "៣", "៤", "៥", "៦", "៧", "៨", "៩", "០")
        ),
        "myanmar" to KeyboardLayout(
            id = "myanmar",
            row1 = listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ", "ဟ"),
            row2 = listOf("ေ", "ျ", "ိ", "်", "ါ", "့", "ြ", "ု", "ူ", "း", "ဒ"),
            row3 = listOf("ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ာ", "ရ", "ဝ", "ယ"),
            row1Shifted = listOf("ဈ", "ဝ", "ဣ", "ဤ", "ဥ", "ဦ", "ဧ", "ဩ", "ဪ", "ဋ", "ဌ"),
            row2Shifted = listOf("ဍ", "ဎ", "ဏ", "ဓ", "ဗ", "ဃ", "ဉ", "ဇ", "ဌ", "ဿ", "၌"),
            row3Shifted = listOf("၍", "၎", "၏", "။", "၊", "ွ", "ှ", "ဲ", "ံ", "ဿ"),
            numberRow = listOf("၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉", "၀")
        ),

        // ─── OTHER WORLD SCRIPTS ──────────────────────────────
        "greek" to KeyboardLayout(
            id = "greek",
            row1 = listOf(";", "ς", "ε", "ρ", "τ", "υ", "θ", "ι", "ο", "π"),
            row2 = listOf("α", "σ", "δ", "φ", "γ", "η", "ξ", "κ", "λ"),
            row3 = listOf("ζ", "χ", "ψ", "ω", "β", "ν", "μ"),
            row1Shifted = listOf(":", "Σ", "Ε", "Ρ", "Τ", "Υ", "Θ", "Ι", "Ο", "Π"),
            row2Shifted = listOf("Α", "Σ", "Δ", "Φ", "Γ", "Η", "Ξ", "Κ", "Λ"),
            row3Shifted = listOf("Ζ", "Χ", "Ψ", "Ω", "Β", "Ν", "Μ"),
            alternates = mapOf(
                "α" to listOf("ά"),
                "ε" to listOf("έ"),
                "η" to listOf("ή"),
                "ι" to listOf("ί", "ϊ", "ΐ"),
                "ο" to listOf("ό"),
                "υ" to listOf("ύ", "ϋ", "ΰ"),
                "ω" to listOf("ώ")
            )
        ),
        "hebrew" to KeyboardLayout(
            id = "hebrew",
            row1 = listOf("ק", "ר", "א", "ט", "ו", "ן", "ם", "פ"),
            row2 = listOf("ש", "ד", "ג", "כ", "ע", "י", "ח", "ל", "ך", "ף"),
            row3 = listOf("ז", "ס", "ב", "ה", "נ", "מ", "צ", "ת", "ץ"),
            hasShiftCase = false
        ),
        "georgian" to KeyboardLayout(
            id = "georgian",
            row1 = listOf("ქ", "წ", "ე", "რ", "ტ", "ყ", "უ", "ი", "ო", "პ"),
            row2 = listOf("ა", "ს", "დ", "ფ", "გ", "ჰ", "ჯ", "კ", "ლ"),
            row3 = listOf("ზ", "ხ", "ც", "ვ", "ბ", "ნ", "მ"),
            row1Shifted = listOf("ქ", "ჭ", "ე", "ღ", "თ", "ყ", "უ", "ი", "ო", "პ"),
            row2Shifted = listOf("ა", "შ", "დ", "ფ", "გ", "ჰ", "ჟ", "კ", "ლ"),
            row3Shifted = listOf("ძ", "ხ", "ჩ", "ვ", "ბ", "ნ", "მ")
        ),
        "armenian" to KeyboardLayout(
            id = "armenian",
            row1 = listOf("ք", "ո", "ե", "ռ", "տ", "ը", "ւ", "ի", "օ", "պ", "չ"),
            row2 = listOf("ա", "ս", "դ", "ֆ", "գ", "հ", "յ", "կ", "լ", "խ", "ծ"),
            row3 = listOf("զ", "ղ", "ց", "վ", "բ", "ն", "մ", "շ", "ջ", "ճ"),
            alternates = mapOf(
                "ե" to listOf("է", "և"),
                "ռ" to listOf("ր"),
                "օ" to listOf("ո"),
                "ձ" to listOf("ծ")
            )
        ),
        "ethiopic" to KeyboardLayout(
            id = "ethiopic",
            row1 = listOf("ሀ", "ለ", "ሐ", "መ", "ሠ", "ረ", "ሰ", "ሸ", "ቀ", "በ"),
            row2 = listOf("ተ", "ቸ", "ኀ", "ነ", "ኘ", "አ", "ከ", "ኸ", "ወ", "ዐ"),
            row3 = listOf("ዘ", "ዠ", "የ", "ደ", "ጀ", "ገ", "ጠ", "ጨ", "ጸ", "ፈ"),
            hasShiftCase = false,
            alternates = mapOf(
                "ሀ" to listOf("ሀ", "ሁ", "ሂ", "ሃ", "ሄ", "ህ", "ሆ"),
                "ለ" to listOf("ለ", "ሉ", "ሊ", "ላ", "ሌ", "ል", "ሎ"),
                "መ" to listOf("መ", "ሙ", "ሚ", "ማ", "ሜ", "ም", "ሞ"),
                "ሰ" to listOf("ሰ", "ሱ", "ሲ", "ሳ", "ሴ", "ስ", "ሶ"),
                "ረ" to listOf("ረ", "ሩ", "ሪ", "ራ", "ሬ", "ር", "ሮ"),
                "በ" to listOf("በ", "ቡ", "ቢ", "ባ", "ቤ", "ብ", "ቦ"),
                "ተ" to listOf("ተ", "ቱ", "ቲ", "ታ", "ቴ", "ት", "ቶ"),
                "ነ" to listOf("ነ", "ኑ", "ኒ", "ና", "ኔ", "ን", "ኖ"),
                "አ" to listOf("አ", "ኡ", "ኢ", "ኣ", "ኤ", "እ", "ኦ"),
                "ከ" to listOf("ከ", "ኩ", "ኪ", "ካ", "ኬ", "ክ", "ኮ"),
                "ወ" to listOf("ወ", "ዉ", "ዊ", "ዋ", "ዌ", "ው", "ዎ"),
                "የ" to listOf("የ", "ዩ", "YI", "ያ", "ዬ", "ይ", "ዮ").filter { it != "YI" },
                "ደ" to listOf("ደ", "ዱ", "ዲ", "ዳ", "ዴ", "ድ", "ዶ"),
                "ገ" to listOf("ገ", "ጉ", "ጊ", "ጋ", "ጌ", "ግ", "ጎ"),
                "ፈ" to listOf("ፈ", "ፉ", "ፊ", "ፋ", "ፌ", "ፍ", "ፎ")
            )
        ),
        "tibetan" to KeyboardLayout(
            id = "tibetan",
            row1 = listOf("ཀ", "ཁ", "ག", "ང", "ཅ", "ཆ", "ཇ", "ཉ", "ཏ", "ཐ"),
            row2 = listOf("ད", "ན", "པ", "ཕ", "བ", "མ", "ཙ", "ཚ", "ཛ", "ཝ"),
            row3 = listOf("ཞ", "ཟ", "འ", "ཡ", "ར", "ལ", "ཤ", "ས", "ཧ", "ཨ"),
            row1Shifted = listOf("ི", "ུ", "ེ", "ོ", "་", "།", "༏", "༐", "༑", "༔"),
            row2Shifted = listOf("ྐ", "ྒ", "ྔ", "ྟ", "ྡ", "ྣ", "ྤ", "ྦ", "ྨ", "ྱ"),
            row3Shifted = listOf("ྲ", "ླ", "ྭ", "ྩ", "ྫ", "ྜ", "ཥ", "ཀྵ", "ༀ", "༴"),
            numberRow = listOf("༡", "༢", "༣", "༤", "༥", "༦", "༧", "༨", "༩", "༠")
        ),
        "cherokee" to KeyboardLayout(
            id = "cherokee",
            row1 = listOf("Ꭰ", "Ꭱ", "Ꭲ", "Ꭳ", "Ꭴ", "Ꭵ", "Ꭶ", "Ꭷ", "Ꭸ", "Ꭹ"),
            row2 = listOf("Ꭺ", "Ꭻ", "Ꭼ", "Ꭽ", "Ꭾ", "Ꭿ", "Ꮀ", "Ꮁ", "Ꮂ", "Ꮃ"),
            row3 = listOf("Ꮄ", "Ꮅ", "Ꮆ", "Ꮇ", "Ꮈ", "Ꮉ", "Ꮊ", "Ꮋ", "Ꮌ", "Ꮎ"),
            row1Shifted = listOf("Ꮏ", "Ꮐ", "Ꮑ", "Ꮒ", "Ꮓ", "Ꮔ", "Ꮕ", "Ꮖ", "Ꮗ", "Ꮘ"),
            row2Shifted = listOf("Ꮙ", "Ꮚ", "Ꮛ", "Ꮜ", "Ꮝ", "Ꮞ", "Ꮟ", "Ꮠ", "Ꮡ", "Ꮢ"),
            row3Shifted = listOf("Ꮣ", "Ꮤ", "Ꮥ", "Ꮦ", "DI", "DO", "Ꮪ", "Ꮫ", "Ꮬ", "Ꮭ").map {
                when (it) { "DI" -> "Ꮧ"; "DO" -> "Ꮩ"; else -> it }
            }
        ),
        "inuktitut" to KeyboardLayout(
            id = "inuktitut",
            row1 = listOf("ᐃ", "ᐅ", "ᐊ", "ᐱ", "ᐳ", "ᐸ", "ᑎ", "ᑐ", "ᑕ", "ᑭ"),
            row2 = listOf("ᑯ", "ᑲ", "ᒋ", "ᒍ", "ᒐ", "ᒥ", "ᒧ", "ᒪ", "ᓂ", "ᓄ"),
            row3 = listOf("ᓇ", "ᓯ", "ᓱ", "ᓴ", "ᓕ", "ᓗ", "ᓚ", "ᔨ", "ᔪ", "ᔭ"),
            row1Shifted = listOf("ᐄ", "ᐆ", "ᐋ", "ᐲ", "ᐴ", "ᐹ", "ᑏ", "ᑑ", "ᑖ", "ᑮ"),
            row2Shifted = listOf("ᑰ", "ᑳ", "ᒌ", "ᒎ", "ᒑ", "ᒦ", "ᒨ", "ᒫ", "ᓃ", "ᓅ"),
            row3Shifted = listOf("ᓈ", "ᓰ", "ᓲ", "ᓵ", "ᓖ", "ᓘ", "ᓛ", "ᔩ", "ᔫ", "ᔮ")
        )
    )

    fun getLayout(layoutId: String): KeyboardLayout = layouts[layoutId] ?: layouts.getValue("qwerty")
}
