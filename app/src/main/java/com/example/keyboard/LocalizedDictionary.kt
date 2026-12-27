package com.example.keyboard

/**
 * Curated offline localized dictionaries, accent/typo restoration maps,
 * and next-word phrase predictions for major world languages.
 */
object LocalizedDictionary {

    data class LangPack(
        val words: List<String>,
        val typoMap: Map<String, String> = emptyMap(),
        val nextWords: Map<String, List<String>> = emptyMap(),
        val defaultStarters: List<String> = emptyList()
    )

    private val enPack = LangPack(
        words = listOf(
            "the", "be", "to", "of", "and", "a", "in", "that", "have", "I",
            "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
            "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
            "or", "an", "will", "my", "one", "all", "would", "there", "their", "what",
            "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
            "when", "make", "can", "like", "time", "no", "just", "him", "know", "take",
            "people", "into", "year", "your", "good", "some", "could", "them", "see", "other",
            "than", "then", "now", "look", "only", "come", "its", "over", "think", "also",
            "back", "after", "use", "two", "how", "our", "work", "first", "well", "way",
            "even", "new", "want", "because", "any", "these", "give", "day", "most", "us",
            "hello", "hey", "hi", "thanks", "thank", "please", "sorry", "great", "awesome", "amazing",
            "nice", "cool", "love", "happy", "today", "tomorrow", "tonight", "morning", "night", "afternoon",
            "friend", "family", "home", "phone", "screen", "glass", "clear", "blur", "smooth", "clean",
            "keyboard", "goat", "typing", "haptic", "feedback", "language", "languages", "world", "global", "design",
            "style", "color", "theme", "wallpaper", "beautiful", "perfect", "ready", "going", "doing", "right",
            "really", "very", "always", "never", "maybe", "probably", "definitely", "actually", "literally", "totally",
            "believe", "receive", "separate", "remember", "message", "send", "call", "meet", "later", "soon",
            "check", "wait", "help", "need", "feel", "feels", "looks", "sounds", "better", "best",
            "fast", "faster", "easy", "smart", "auto", "correct", "correction", "dictionary", "settings", "custom",
            "customize", "update", "start", "open", "close", "save", "share", "copy", "paste", "delete",
            "music", "photo", "video", "game", "play", "watch", "read", "write", "speak", "listen",
            "coffee", "water", "food", "lunch", "dinner", "weekend", "weather", "sunny", "rain", "star",
            "crystal", "frost", "frosted", "neon", "prism", "aurora", "obsidian", "chrome", "liquid", "dark",
            "light", "bright", "glow", "edge", "border", "sharp", "soft", "crisp", "silk", "heavy"
        ),
        typoMap = mapOf(
            "i" to "I", "im" to "I'm", "ive" to "I've", "ill" to "I'll", "id" to "I'd",
            "teh" to "the", "hte" to "the", "adn" to "and", "nad" to "and", "taht" to "that",
            "waht" to "what", "wht" to "what", "thsi" to "this", "tihs" to "this", "yuor" to "your",
            "yuo" to "you", "youre" to "you're", "dont" to "don't", "cant" to "can't", "wont" to "won't",
            "didnt" to "didn't", "doesnt" to "doesn't", "isnt" to "isn't", "arent" to "aren't",
            "wasnt" to "wasn't", "werent" to "weren't", "wouldnt" to "wouldn't", "couldnt" to "couldn't",
            "shouldnt" to "shouldn't", "havent" to "haven't", "hasnt" to "hasn't", "thats" to "that's",
            "whats" to "what's", "heres" to "here's", "theres" to "there's", "lets" to "let's",
            "recieve" to "receive", "beleive" to "believe", "definately" to "definitely",
            "seperate" to "separate", "becuase" to "because", "beacuse" to "because",
            "tommorow" to "tomorrow", "tomorow" to "tomorrow", "freind" to "friend",
            "thier" to "their", "wich" to "which", "untill" to "until", "wierd" to "weird",
            "occured" to "occurred", "accomodate" to "accommodate", "adress" to "address",
            "goverment" to "government", "writting" to "writing", "begining" to "beginning",
            "sucess" to "success", "knowlege" to "knowledge", "thx" to "thanks", "pls" to "please",
            "plz" to "please", "awsome" to "awesome", "amzing" to "amazing", "keybord" to "keyboard",
            "keybaord" to "keyboard", "gass" to "glass", "langauge" to "language", "mornng" to "morning",
            "helloo" to "hello", "helo" to "hello", "realyl" to "really", "realy" to "really",
            "beautifull" to "beautiful", "perfet" to "perfect", "smoth" to "smooth", "cisp" to "crisp"
        ),
        nextWords = mapOf(
            "thank" to listOf("you", "god", "goodness"),
            "thanks" to listOf("a lot", "so much", "for"),
            "good" to listOf("morning", "night", "idea", "job"),
            "how" to listOf("are", "is", "about", "do"),
            "i'm" to listOf("good", "going", "ready", "here"),
            "clear" to listOf("glass", "blur", "sky"),
            "goat" to listOf("keyboard", "mode", "glass"),
            "see" to listOf("you", "it", "later"),
            "happy" to listOf("birthday", "to", "new"),
            "sounds" to listOf("good", "great", "amazing"),
            "looks" to listOf("amazing", "clean", "great", "unreal")
        ),
        defaultStarters = listOf("Hello", "Clear glass", "Looks amazing", "Thanks!")
    )

    private val esPack = LangPack(
        words = listOf(
            "hola", "gracias", "buenos", "días", "buenas", "tardes", "noches", "cómo", "estás", "bien",
            "muy", "que", "qué", "por", "favor", "para", "con", "una", "uno", "los", "las", "del",
            "está", "pero", "más", "también", "sí", "aquí", "ahora", "hoy", "mañana", "siempre",
            "nunca", "todo", "todos", "nada", "algo", "mucho", "poco", "mejor", "bueno", "genial",
            "increíble", "hermoso", "claro", "cristal", "vidrio", "teclado", "idioma", "español",
            "mundo", "amigo", "familia", "casa", "tiempo", "vida", "amor", "corazón", "música",
            "foto", "color", "diseño", "tema", "adiós", "perdón", "claro", "quiero", "puedo", "tengo",
            "hacer", "vamos", "estoy", "eres", "somos", "niño", "año", "información", "canción", "número"
        ),
        typoMap = mapOf(
            "espanol" to "español", "manana" to "mañana", "tambien" to "también",
            "esta" to "está", "como" to "cómo", "si" to "sí", "mas" to "más",
            "adios" to "adiós", "perdon" to "perdón", "nino" to "niño", "ano" to "año",
            "corazon" to "corazón", "informacion" to "información", "cancion" to "canción",
            "dias" to "días", "numero" to "número", "increible" to "increíble",
            "musica" to "música", "diseno" to "diseño", "gracais" to "gracias", "hla" to "hola",
            "qeu" to "qué", "porfavor" to "por favor"
        ),
        nextWords = mapOf(
            "buenos" to listOf("días", "ratos"),
            "buenas" to listOf("noches", "tardes"),
            "por" to listOf("favor", "supuesto"),
            "muchas" to listOf("gracias"),
            "cómo" to listOf("estás", "te va"),
            "hasta" to listOf("mañana", "luego", "pronto")
        ),
        defaultStarters = listOf("¡Hola!", "Gracias", "Increíble", "Buenos días")
    )

    private val frPack = LangPack(
        words = listOf(
            "bonjour", "bonsoir", "salut", "merci", "beaucoup", "oui", "non", "très", "bien",
            "comment", "allez", "vous", "avec", "pour", "dans", "plus", "moins", "mais", "aussi",
            "après", "avant", "déjà", "encore", "voilà", "être", "avoir", "faire", "aller", "dire",
            "savoir", "pouvoir", "vouloir", "français", "france", "verre", "clavier", "langue",
            "monde", "écran", "couleur", "thème", "magnifique", "génial", "super", "parfait",
            "cristal", "lumière", "demain", "aujourd'hui", "toujours", "jamais", "maison", "ami",
            "famille", "temps", "amour", "c'est", "j'ai", "d'accord", "s'il", "plaît", "pardon"
        ),
        typoMap = mapOf(
            "francais" to "français", "ca" to "ça", "cest" to "c'est", "jai" to "j'ai",
            "tres" to "très", "apres" to "après", "deja" to "déjà", "voila" to "voilà",
            "etre" to "être", "genial" to "génial", "ecran" to "écran", "theme" to "thème",
            "plait" to "plaît", "daccord" to "d'accord", "lumiere" to "lumière", "bonjur" to "bonjour",
            "mreci" to "merci", "a bientot" to "à bientôt", "bientot" to "bientôt", "ou" to "où"
        ),
        nextWords = mapOf(
            "bonjour" to listOf("à tous", "comment", "merci"),
            "merci" to listOf("beaucoup", "infiniment"),
            "c'est" to listOf("génial", "magnifique", "parfait"),
            "à" to listOf("bientôt", "demain", "plus tard")
        ),
        defaultStarters = listOf("Bonjour", "Merci", "C'est génial", "Parfait")
    )

    private val dePack = LangPack(
        words = listOf(
            "hallo", "guten", "morgen", "abend", "tag", "danke", "bitte", "tschüss", "sehr", "gut",
            "schön", "wunderbar", "super", "perfekt", "glasklar", "klar", "glas", "tastatur",
            "sprache", "deutsch", "welt", "farbe", "thema", "bildschirm", "über", "für", "unter",
            "aber", "oder", "und", "auch", "noch", "schon", "immer", "heute", "morgen", "später",
            "öffnen", "schließen", "groß", "klein", "schnell", "einfach", "freund", "familie",
            "zeit", "liebe", "musik", "straße", "heiß", "kalt", "licht", "nacht", "wasser", "kaffee"
        ),
        typoMap = mapOf(
            "uber" to "über", "fur" to "für", "schon" to "schön", "spater" to "später",
            "offnen" to "öffnen", "tschuss" to "tschüss", "strasse" to "Straße", "gross" to "groß",
            "heiss" to "heiß", "moglich" to "möglich", "fur" to "für", "gruss" to "Gruß",
            "dake" to "danke", "halol" to "hallo", "naturlich" to "natürlich", "glucklich" to "glücklich"
        ),
        nextWords = mapOf(
            "guten" to listOf("Morgen", "Tag", "Abend"),
            "vielen" to listOf("Dank"),
            "bis" to listOf("bald", "morgen", "später"),
            "wie" to listOf("geht's", "schön")
        ),
        defaultStarters = listOf("Hallo", "Danke", "Glasklar", "Guten Morgen")
    )

    private val ptPack = LangPack(
        words = listOf(
            "olá", "oi", "obrigado", "obrigada", "não", "sim", "você", "muito", "bom", "dia",
            "boa", "tarde", "noite", "tudo", "bem", "com", "para", "por", "favor", "mais",
            "também", "são", "então", "coração", "amanhã", "hoje", "agora", "sempre", "nunca",
            "incrível", "lindo", "teclado", "vidro", "claro", "idioma", "português", "mundo",
            "amigo", "família", "tempo", "amor", "música", "cor", "tema", "desculpa", "valeu"
        ),
        typoMap = mapOf(
            "nao" to "não", "voce" to "você", "sao" to "são", "entao" to "então",
            "coracao" to "coração", "tambem" to "também", "amanha" to "amanhã", "ola" to "olá",
            "incrivel" to "incrível", "portugues" to "português", "familia" to "família",
            "musica" to "música", "ate" to "até", "obg" to "obrigado", "vc" to "você"
        ),
        nextWords = mapOf(
            "bom" to listOf("dia", "trabalho"),
            "boa" to listOf("noite", "tarde"),
            "tudo" to listOf("bem", "ótimo"),
            "muito" to listOf("obrigado", "bom")
        ),
        defaultStarters = listOf("Olá!", "Obrigado", "Tudo bem?", "Incrível")
    )

    private val itPack = LangPack(
        words = listOf(
            "ciao", "buongiorno", "buonasera", "grazie", "prego", "perché", "più", "così",
            "bene", "molto", "tutto", "sempre", "oggi", "domani", "amico", "famiglia", "amore",
            "bellissimo", "meraviglioso", "vetro", "chiaro", "tastiera", "lingua", "italiano",
            "mondo", "colore", "tema", "luce", "tempo", "musica", "caffè", "acqua", "scusa"
        ),
        typoMap = mapOf(
            "perche" to "perché", "piu" to "più", "cosi" to "così", "caffe" to "caffè",
            "e" to "è", "gia" to "già", "pui" to "più", "grzie" to "grazie", "caio" to "ciao"
        ),
        nextWords = mapOf(
            "grazie" to listOf("mille", "di cuore"),
            "come" to listOf("stai", "va"),
            "buona" to listOf("giornata", "serata", "notte")
        ),
        defaultStarters = listOf("Ciao!", "Grazie", "Bellissimo", "Buongiorno")
    )

    private val plPack = LangPack(
        words = listOf(
            "cześć", "dzień", "dobry", "dziękuję", "proszę", "przepraszam", "tak", "nie",
            "bardzo", "dobrze", "pięknie", "świetnie", "szkło", "klawiatura", "język", "polski",
            "świat", "kolor", "czas", "dom", "przyjaciel", "jutro", "dzisiaj", "zawsze"
        ),
        typoMap = mapOf(
            "czesc" to "cześć", "dzien" to "dzień", "dziekuje" to "dziękuję", "prosze" to "proszę",
            "jezyk" to "język", "pieknie" to "pięknie", "swietnie" to "świetnie", "swiat" to "świat"
        ),
        defaultStarters = listOf("Cześć!", "Dziękuję", "Świetnie", "Dzień dobry")
    )

    private val trPack = LangPack(
        words = listOf(
            "merhaba", "selam", "teşekkürler", "teşekkür", "ederim", "güzel", "harika", "mükemmel",
            "evet", "hayır", "lütfen", "tamam", "nasılsın", "iyiyim", "günaydın", "görüşürüz",
            "klavye", "cam", "şeffaf", "dil", "türkçe", "dünya", "renk", "zaman", "bugün", "yarın"
        ),
        typoMap = mapOf(
            "tesekkurler" to "teşekkürler", "guzel" to "güzel", "gorusuruz" to "görüşürüz",
            "turkce" to "Türkçe", "lutfen" to "lütfen", "gunaydin" to "günaydın",
            "mukemmel" to "mükemmel", "hayir" to "hayır", "nasilsin" to "nasılsın", "seffaf" to "şeffaf"
        ),
        defaultStarters = listOf("Merhaba", "Teşekkürler", "Harika", "Günaydın")
    )

    private val viPack = LangPack(
        words = listOf(
            "xin", "chào", "cảm", "ơn", "tạm", "biệt", "không", "được", "rất", "tốt", "đẹp",
            "tuyệt", "vời", "kính", "trong", "suốt", "bàn", "phím", "tiếng", "việt", "bạn",
            "tôi", "người", "yêu", "gia", "đình", "hôm", "nay", "ngày", "mai", "thời", "gian"
        ),
        typoMap = mapOf(
            "chao" to "chào", "khong" to "không", "duoc" to "được", "cam" to "cảm", "on" to "ơn",
            "nguoi" to "người", "dep" to "đẹp", "tuyet" to "tuyệt", "viet" to "Việt", "ban" to "bạn"
        ),
        nextWords = mapOf(
            "xin" to listOf("chào", "cảm ơn", "lỗi"),
            "cảm" to listOf("ơn", "ơn bạn"),
            "tuyệt" to listOf("vời"),
            "hôm" to listOf("nay")
        ),
        defaultStarters = listOf("Xin chào", "Cảm ơn", "Tuyệt vời", "Việt Nam")
    )

    private val ruPack = LangPack(
        words = listOf(
            "привет", "здравствуйте", "спасибо", "пожалуйста", "хорошо", "отлично", "красиво",
            "клавиатура", "стекло", "прозрачное", "язык", "русский", "мир", "цвет", "тема",
            "время", "сегодня", "завтра", "всегда", "друг", "семья", "любовь", "да", "нет",
            "как", "дела", "очень", "супер", "круто", "утро", "вечер", "доброе", "добрая"
        ),
        typoMap = mapOf(
            "спс" to "спасибо", "пж" to "пожалуйста", "првиет" to "привет", "приет" to "привет",
            "харашо" to "хорошо", "спасбио" to "спасибо", "клавитаура" to "клавиатура"
        ),
        nextWords = mapOf(
            "как" to listOf("дела", "ты"),
            "доброе" to listOf("утро"),
            "спокойной" to listOf("ночи"),
            "большое" to listOf("спасибо")
        ),
        defaultStarters = listOf("Привет!", "Спасибо", "Отлично", "Как дела?")
    )

    private val ukPack = LangPack(
        words = listOf(
            "привіт", "дякую", "будь", "ласка", "доброго", "ранку", "чудово", "гарно",
            "клавіатура", "скло", "прозоре", "мова", "українська", "світ", "колір", "час"
        ),
        typoMap = mapOf("привт" to "привіт", "дяку" to "дякую"),
        defaultStarters = listOf("Привіт!", "Дякую", "Чудово", "Доброго ранку")
    )

    private val arPack = LangPack(
        words = listOf(
            "مرحباً", "السلام", "عليكم", "شكراً", "عفواً", "ممتاز", "رائع", "جميل", "جداً",
            "لوحة", "مفاتيح", "زجاج", "شفاف", "لغة", "عربي", "العربية", "اليوم", "غداً",
            "صباح", "الخير", "مساء", "الله", "إن", "شاء", "كيف", "حالك", "بخير", "حسناً"
        ),
        typoMap = mapOf(
            "مرحبا" to "مرحباً", "شكرا" to "شكراً", "عفوا" to "عفواً", "جدا" to "جداً",
            "غدا" to "غداً", "حسنا" to "حسناً", "انشاءالله" to "إن شاء الله", "السلام" to "السلام عليكم"
        ),
        nextWords = mapOf(
            "السلام" to listOf("عليكم"),
            "صباح" to listOf("الخير", "النور"),
            "مساء" to listOf("الخير", "النور"),
            "كيف" to listOf("حالك", "الأمور")
        ),
        defaultStarters = listOf("مرحباً", "شكراً", "رائع", "صباح الخير")
    )

    private val faPack = LangPack(
        words = listOf(
            "سلام", "ممنون", "مرسی", "خوبم", "عالی", "زیبا", "شیشه", "شفاف", "کیبورد",
            "فارسی", "امروز", "فردا", "دوست", "خانواده", "صبح", "بخیر", "شب", "خوش"
        ),
        nextWords = mapOf("صبح" to listOf("بخیر"), "شب" to listOf("خوش"), "حال" to listOf("شما")),
        defaultStarters = listOf("سلام", "ممنون", "عالی", "صبح بخیر")
    )

    private val urPack = LangPack(
        words = listOf(
            "سلام", "شکریہ", "خوبصورت", "شاندار", "شیشہ", "شفاف", "اردو", "کی بورڈ",
            "آج", "کل", "دوست", "کیسے", "ہیں", "ٹھیک", "صبح", "بخیر"
        ),
        nextWords = mapOf("کیسے" to listOf("ہیں"), "السلام" to listOf("علیکم")),
        defaultStarters = listOf("سلام", "شکریہ", "شاندار", "کیسے ہیں")
    )

    private val hiPack = LangPack(
        words = listOf(
            "नमस्ते", "धन्यवाद", "शुक्रिया", "शानदार", "बढ़िया", "सुंदर", "बहुत", "अच्छा",
            "ग्लास", "साफ़", "कीबोर्ड", "हिन्दी", "भाषा", "दुनिया", "आज", "कल", "दोस्त",
            "परिवार", "प्यार", "समय", "शुभ", "प्रभात", "रात्रि", "कैसे", "हो", "आप", "मैं", "ठीक", "हूँ"
        ),
        typoMap = mapOf(
            "नमसत" to "नमस्ते", "साफ" to "साफ़", "अचछा" to "अच्छा", "धन्‍यवाद" to "धन्यवाद", "हु" to "हूँ"
        ),
        nextWords = mapOf(
            "नमस्ते" to listOf("दोस्त", "जी", "आप"),
            "कैसे" to listOf("हो", "हैं"),
            "शुभ" to listOf("प्रभात", "रात्रि"),
            "बहुत" to listOf("अच्छा", "बढ़िया", "धन्यवाद")
        ),
        defaultStarters = listOf("नमस्ते", "धन्यवाद", "शानदार", "कैसे हो?")
    )

    private val bnPack = LangPack(
        words = listOf("নমস্কার", "ধন্যবাদ", "সুন্দর", "দারুণ", "বাংলা", "স্বচ্ছ", "গ্লাস", "বন্ধু", "ভালো", "আছো"),
        defaultStarters = listOf("নমস্কার", "ধন্যবাদ", "দারুণ", "ভালো")
    )

    private val taPack = LangPack(
        words = listOf("வணக்கம்", "நன்றி", "அழகு", "அருமை", "தமிழ்", "கண்ணாடி", "நண்பா", "நலம்", "இன்று"),
        defaultStarters = listOf("வணக்கம்", "நன்றி", "அருமை")
    )

    private val tePack = LangPack(
        words = listOf("నమస్కారం", "ధన్యవాదాలు", "అందంగా", "బాగుంది", "తెలుగు", "మిత్రమా"),
        defaultStarters = listOf("నమస్కారం", "ధన్యవాదాలు", "బాగుంది")
    )

    private val paPack = LangPack(
        words = listOf("ਸਤਿ", "ਸ੍ਰੀ", "ਅਕਾਲ", "ਧੰਨਵਾਦ", "ਵਧੀਆ", "ਪੰਜਾਬੀ", "ਸੁੰਦਰ"),
        defaultStarters = listOf("ਸਤਿ ਸ੍ਰੀ ਅਕਾਲ", "ਧੰਨਵਾਦ", "ਵਧੀਆ")
    )

    private val elPack = LangPack(
        words = listOf(
            "γεια", "ευχαριστώ", "παρακαλώ", "τέλεια", "όμορφα", "γυαλί", "καθαρό",
            "πληκτρολόγιο", "ελληνικά", "κόσμος", "φίλε", "σήμερα", "αύριο", "καλημέρα", "καληνύχτα"
        ),
        typoMap = mapOf(
            "καλημερα" to "καλημέρα", "ευχαριστω" to "ευχαριστώ", "παρακαλω" to "παρακαλώ",
            "τελεια" to "τέλεια", "καληνυχτα" to "καληνύχτα", "ελληνικα" to "Ελληνικά"
        ),
        defaultStarters = listOf("Γεια σου!", "Ευχαριστώ", "Καλημέρα", "Τέλεια")
    )

    private val hePack = LangPack(
        words = listOf("שלום", "תודה", "מדהים", "יפה", "זכוכית", "מקלדת", "עברית", "היום", "מחר", "בוקר", "טוב"),
        nextWords = mapOf("בוקר" to listOf("טוב"), "לילה" to listOf("טוב"), "תודה" to listOf("רבה")),
        defaultStarters = listOf("שלום!", "תודה רבה", "בוקר טוב", "מדהים")
    )

    private val koPack = LangPack(
        words = listOf(
            "안녕하세요", "감사합니다", "고마워", "좋아요", "최고", "투명", "유리", "키보드",
            "한국어", "오늘", "내일", "친구", "사랑해", "멋져요", "깔끔해", "반가워요", "잘자요", "좋은아침"
        ),
        nextWords = mapOf(
            "좋은" to listOf("아침", "하루", "밤"),
            "정말" to listOf("좋아요", "최고", "감사합니다"),
            "투명" to listOf("유리", "키보드")
        ),
        defaultStarters = listOf("안녕하세요", "감사합니다", "최고", "투명 유리")
    )

    private val zhSimplifiedPack = LangPack(
        words = listOf("你好", "谢谢", "透明", "玻璃", "键盘", "非常", "喜欢", "美丽", "朋友", "世界"),
        typoMap = mapOf(
            "ni" to "你", "nihao" to "你好", "hao" to "好", "wo" to "我", "woai" to "我爱",
            "ai" to "爱", "ta" to "他", "men" to "们", "de" to "的", "shi" to "是", "bu" to "不",
            "hen" to "很", "xie" to "谢", "xiexie" to "谢谢", "zhong" to "中", "guo" to "国",
            "zhongguo" to "中国", "ren" to "人", "da" to "大", "xiao" to "小", "tian" to "天",
            "jin" to "今", "jintian" to "今天", "ming" to "明", "mingtian" to "明天", "lai" to "来",
            "qu" to "去", "kan" to "看", "shuo" to "说", "xi" to "喜", "xihuan" to "喜欢",
            "mei" to "美", "meili" to "美丽", "boli" to "玻璃", "touming" to "透明",
            "jianpan" to "键盘", "gaoxing" to "高兴", "kuai" to "快", "le" to "了",
            "zai" to "在", "zaijian" to "再见", "pengyou" to "朋友", "shijie" to "世界",
            "yinyue" to "音乐", "shui" to "水", "huo" to "火", "shan" to "山", "feng" to "风",
            "yu" to "雨", "xing" to "星", "yue" to "月", "xue" to "雪", "hua" to "花",
            "xin" to "心", "zaoshang" to "早上好", "wanan" to "晚安", "duibuqi" to "对不起",
            "meiguanxi" to "没关系", "keyi" to "可以", "zenme" to "怎么", "shenme" to "什么"
        ),
        nextWords = mapOf(
            "你好" to listOf("呀", "朋友", "世界"),
            "谢谢" to listOf("你", "大家"),
            "透明" to listOf("玻璃", "键盘")
        ),
        defaultStarters = listOf("你好", "谢谢", "透明玻璃", "键盘")
    )

    private val zhTraditionalPack = LangPack(
        words = listOf("你好", "謝謝", "透明", "玻璃", "鍵盤", "非常", "喜歡", "美麗", "朋友", "世界"),
        defaultStarters = listOf("你好", "謝謝", "透明玻璃", "鍵盤")
    )

    private val jaPack = LangPack(
        words = listOf(
            "こんにちは", "ありがとう", "おはよう", "さようなら", "よろしく", "好き", "愛",
            "透明", "ガラス", "キーボード", "最高", "綺麗", "本当", "空", "星", "雪", "花", "東京", "日本"
        ),
        typoMap = mapOf(
            "konnichiwa" to "こんにちは", "arigatou" to "ありがとう", "ohayou" to "おはよう",
            "sayounara" to "さようなら", "kawaii" to "かわいい", "suki" to "好き",
            "toumei" to "透明", "garasu" to "ガラス", "saikou" to "最高", "kirei" to "綺麗",
            "こん" to "こんにちは", "あり" to "ありがとう", "おは" to "おはよう", "よろ" to "よろしく",
            "すき" to "好き", "あい" to "愛", "とう" to "透明", "がら" to "ガラス", "きー" to "キーボード",
            "さい" to "最高", "きれ" to "綺麗", "ほん" to "本当", "そら" to "空", "ほし" to "星"
        ),
        defaultStarters = listOf("こんにちは", "ありがとう", "透明ガラス", "最高")
    )

    private val thPack = LangPack(
        words = listOf("สวัสดี", "ขอบคุณ", "สวย", "ยอดเยี่ยม", "กระจก", "ใส", "คีย์บอร์ด", "ไทย", "วันนี้", "พรุ่งนี้"),
        defaultStarters = listOf("สวัสดี", "ขอบคุณ", "กระจกใส")
    )

    private val idMsPack = LangPack(
        words = listOf(
            "halo", "terima", "kasih", "selamat", "pagi", "siang", "malam", "apa", "kabar",
            "baik", "bagus", "keren", "luar", "biasa", "kaca", "jernih", "keyboard", "bahasa",
            "indonesia", "melayu", "teman", "keluarga", "cinta", "hari", "ini", "besok", "tidak", "bisa"
        ),
        typoMap = mapOf(
            "makasih" to "terima kasih", "gak" to "tidak", "trima" to "terima", "slamat" to "selamat"
        ),
        nextWords = mapOf(
            "terima" to listOf("kasih"),
            "selamat" to listOf("pagi", "malam", "siang"),
            "apa" to listOf("kabar")
        ),
        defaultStarters = listOf("Halo!", "Terima kasih", "Keren", "Kaca jernih")
    )

    private val swPack = LangPack(
        words = listOf("habari", "asante", "karibu", "jambo", "sana", "nzuri", "leo", "kesho", "rafiki", "kiswahili"),
        nextWords = mapOf("habari" to listOf("yako", "za asubuhi"), "asante" to listOf("sana")),
        defaultStarters = listOf("Habari", "Asante sana", "Karibu")
    )

    fun packFor(language: LanguageDef): LangPack = when (language.code) {
        "en_us", "en_gb" -> enPack
        "es", "ca", "gl" -> esPack
        "fr", "co", "oc" -> frPack
        "de", "lb" -> dePack
        "pt_br", "pt_pt" -> ptPack
        "it", "sc" -> itPack
        "pl" -> plPack
        "tr", "az" -> trPack
        "vi" -> viPack
        "ru", "be", "kk_cyr", "ky", "tg" -> ruPack
        "uk" -> ukPack
        "ar", "dv" -> arPack
        "fa", "ps", "ku_ckb" -> faPack
        "ur", "sd", "ks" -> urPack
        "hi", "mr", "ne", "sa", "mai", "bho" -> hiPack
        "bn", "as" -> bnPack
        "ta" -> taPack
        "te" -> tePack
        "pa" -> paPack
        "el" -> elPack
        "he", "yi" -> hePack
        "ko" -> koPack
        "zh_cn", "yue" -> zhSimplifiedPack
        "zh_tw" -> zhTraditionalPack
        "ja" -> jaPack
        "th" -> thPack
        "id", "ms", "jv", "su" -> idMsPack
        "sw" -> swPack
        else -> LangPack(
            words = listOf(language.samplePhrase),
            defaultStarters = listOf(language.samplePhrase, "✨", "🐐", "🔥")
        )
    }
}
