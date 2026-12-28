package com.example.data

import org.json.JSONObject
import kotlinx.coroutines.flow.first
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.EmeraldFrost
import com.example.ui.theme.GlacialCyan
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SoftAmethyst
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.keyboardDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "goat_keyboard_settings"
)

enum class GlassStyle(
    val id: String,
    val label: String,
    val subtitle: String,
    val isLightText: Boolean = true
) {
    MIDNIGHT("midnight", "Goat Pro", "Solid matte keys, made for RGB"),
    CRYSTAL("crystal", "Clear Crystal", "Ultra-clear specular glass"),
    FROSTED("frosted", "Frosted Blur", "Soft matte translucent blur"),
    SIMPLE_DARK("simple_dark", "Simple Dark", "Clean flat minimal dark"),
    SIMPLE_LIGHT("simple_light", "Simple Light", "Crisp airy daylight keys", isLightText = false),
    CHROME("chrome", "Liquid Chrome", "Glossy metallic glass sheen"),
    NEON_EDGE("neon_edge", "Neon Edge", "Dark smoked + glowing rim"),
    BORDERLESS("borderless", "Borderless Air", "Floating minimalist key wells"),
    PRISM_IRIDESCENT("prism_iridescent", "Prism Edge", "Rainbow optical refraction");

    companion object {
        fun fromId(id: String?): GlassStyle = entries.firstOrNull { it.id == id } ?: MIDNIGHT
    }
}

enum class RgbEffect(val id: String, val label: String, val subtitle: String) {
    WAVE("wave", "RGB Wave", "Flowing rainbow sweep"),
    BREATHING("breathing", "Breathing", "Pulsing full spectrum"),
    REACTIVE("reactive", "Reactive Hit", "Flash RGB on every tap"),
    CYBER_PULSE("cyber_pulse", "Cyber Pulse", "Cyan ↔ Magenta esports"),
    STATIC_NEON("static_neon", "Static RGB", "Locked vibrant glow"),
    RIPPLE("ripple", "Ripple", "Rings spread from every key you hit"),
    AURORA("aurora_flow", "Aurora Flow", "Slow green and violet curtains"),
    SWIRL("swirl", "Spectrum Swirl", "Colours turning around the centre"),
    RAIN("rain", "Neon Rain", "Drops falling down the columns"),
    FIRE("fire", "Ember", "Flickering heat from the bottom row");

    companion object {
        fun fromId(id: String?): RgbEffect = entries.firstOrNull { it.id == id } ?: WAVE
    }
}

enum class MechanicalSoundProfile(val id: String, val label: String, val subtitle: String) {
    BLUE_CLICKY("blue_clicky", "Blue Clicky", "Sharp mechanical click-clack"),
    RED_LINEAR("red_linear", "Red Linear", "Smooth rapid gamer thock"),
    BROWN_TACTILE("brown_tactile", "Brown Tactile", "Balanced warm key bump"),
    THOCKY_CUSTOM("thocky_custom", "Gasket Thock", "Deep lubed marble sound"),
    LASER_SCI_FI("laser_scifi", "Arcade Synth", "Crisp futuristic blip"),
    OFF("off", "Muted", "No switch sound");

    companion object {
        fun fromId(id: String?): MechanicalSoundProfile = entries.firstOrNull { it.id == id } ?: BLUE_CLICKY
    }
}

enum class LatinLayoutVariant(
    val id: String,
    val label: String,
    val subtitle: String
) {
    STANDARD("standard", "Native / QWERTY", "Language default layout"),
    DVORAK("dvorak", "Dvorak", "Ergonomic vowel row"),
    COLEMAK("colemak", "Colemak", "Modern speed layout");

    companion object {
        fun fromId(id: String?): LatinLayoutVariant = entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

enum class OneHandedMode(val id: String, val label: String) {
    FULL("full", "Full"),
    LEFT("left", "Left"),
    RIGHT("right", "Right");

    companion object {
        fun fromId(id: String?): OneHandedMode = entries.firstOrNull { it.id == id } ?: FULL
    }
}

enum class GlassBackdrop(
    val id: String,
    val label: String,
    @DrawableRes val drawableRes: Int? = null,
    val gradientColors: List<Color> = emptyList(),
    val orbColors: List<Color> = emptyList()
) {
    AURORA("aurora", "Aurora", drawableRes = R.drawable.img_glass_aurora_clean_1798400956508),
    NEBULA("nebula", "Liquid Silk", drawableRes = R.drawable.img_glass_nebula_1798402299293),
    PRISM("prism", "Prism", drawableRes = R.drawable.img_glass_prism_1798400944953),
    OBSIDIAN("obsidian", "Obsidian", drawableRes = R.drawable.img_glass_obsidian_1798400945503),
    CYBER_NEON(
        "cyber_neon", "Cyber Neon",
        gradientColors = listOf(Color(0xFF07041A), Color(0xFF140836), Color(0xFF050F24)),
        orbColors = listOf(Color(0xFF00F0FF), Color(0xFFFF2BD6), Color(0xFF7B2CFF))
    ),
    SOLAR_FLARE(
        "solar_flare", "Solar Flare",
        gradientColors = listOf(Color(0xFF17070B), Color(0xFF2B0E12), Color(0xFF0D060D)),
        orbColors = listOf(Color(0xFFFF9F1C), Color(0xFFFF3864), Color(0xFFFDE047))
    ),
    ARCTIC_ICE(
        "arctic_ice", "Arctic Ice",
        gradientColors = listOf(Color(0xFF071321), Color(0xFF0D2840), Color(0xFF040B14)),
        orbColors = listOf(Color(0xFF7DD3FC), Color(0xFFE0F2FE), Color(0xFF38BDF8))
    ),
    VELVET_ROSE(
        "velvet_rose", "Velvet Rose",
        gradientColors = listOf(Color(0xFF180814), Color(0xFF2E0D23), Color(0xFF0B050F)),
        orbColors = listOf(Color(0xFFFB7185), Color(0xFFF472B6), Color(0xFFC084FC))
    ),
    MATRIX_EMERALD(
        "matrix_emerald", "Emerald Mist",
        gradientColors = listOf(Color(0xFF041411), Color(0xFF082921), Color(0xFF030A0E)),
        orbColors = listOf(Color(0xFF34D399), Color(0xFF2DD4BF), Color(0xFF10B981))
    ),
    ROYAL_GOLD(
        "royal_gold", "Royal Gold",
        gradientColors = listOf(Color(0xFF141008), Color(0xFF241B0B), Color(0xFF09080A)),
        orbColors = listOf(Color(0xFFFCD34D), Color(0xFFD97706), Color(0xFFE5E7EB))
    ),
    COSMIC_VOID(
        "cosmic_void", "Cosmic Void",
        gradientColors = listOf(Color(0xFF050716), Color(0xFF10193D), Color(0xFF04050C)),
        orbColors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6), Color(0xFF38BDF8))
    ),
    PURE_CLEAR(
        "pure_clear", "Pure Slate",
        gradientColors = listOf(Color(0xFF090E18), Color(0xFF111927), Color(0xFF06090F)),
        orbColors = listOf(Color(0xFF94A3B8), Color(0xFF475569), Color(0xFFE2E8F0))
    ),
    SIMPLE_CHARCOAL(
        "simple_charcoal", "Simple Dark",
        gradientColors = listOf(Color(0xFF121316), Color(0xFF16181D), Color(0xFF101114)),
        orbColors = listOf(Color(0xFF1E222A), Color(0xFF181B21), Color(0xFF20242D))
    ),
    SIMPLE_SNOW(
        "simple_snow", "Simple Light",
        gradientColors = listOf(Color(0xFFE9EDF5), Color(0xFFF3F5FA), Color(0xFFDFE5F0)),
        orbColors = listOf(Color(0xFFFFFFFF), Color(0xFFDCE4F2), Color(0xFFEFF3FA))
    );

    val isImage: Boolean get() = drawableRes != null

    companion object {
        fun fromId(id: String?): GlassBackdrop = entries.firstOrNull { it.id == id } ?: AURORA
    }
}

enum class GlassTint(
    val id: String,
    val label: String,
    val accent: Color,
    val glassWash: Color,
    val rimGlow: Color
) {
    CRYSTAL("crystal", "Crystal", CrystalWhite, Color(0xFFFFFFFF), Color(0xCCFFFFFF)),
    GLACIER("glacier", "Glacier", GlacialCyan, Color(0xFF7DD3FC), Color(0xCC67E8F9)),
    COBALT("cobalt", "Cobalt", Color(0xFF60A5FA), Color(0xFF3B82F6), Color(0xCC93C5FD)),
    AMETHYST("amethyst", "Amethyst", SoftAmethyst, Color(0xFFC084FC), Color(0xCCCF9FFF)),
    LAVENDER("lavender", "Lavender", Color(0xFFE879F9), Color(0xFFD946EF), Color(0xCCF5D0FE)),
    ROSE("rose", "Rose", RoseQuartz, Color(0xFFFB7185), Color(0xCCFDA4AF)),
    CRIMSON("crimson", "Crimson", Color(0xFFF87171), Color(0xFFEF4444), Color(0xCCFCA5A5)),
    SUNSET("sunset", "Amber", Color(0xFFFB923C), Color(0xFFF97316), Color(0xCCFDBA74)),
    CHAMPAGNE("champagne", "Gold", ChampagneGold, Color(0xFFFDE68A), Color(0xCCFCD34D)),
    EMERALD("emerald", "Emerald", EmeraldFrost, Color(0xFF34D399), Color(0xCC6EE7B7)),
    MINT_NEON("mint_neon", "Mint", Color(0xFF2DD4BF), Color(0xFF14B8A6), Color(0xCC99F6E4)),
    TITANIUM("titanium", "Titanium", Color(0xFFCBD5E1), Color(0xFF94A3B8), Color(0xCCE2E8F0));

    companion object {
        fun fromId(id: String?): GlassTint = entries.firstOrNull { it.id == id } ?: GLACIER
    }
}

enum class HapticProfile(
    val id: String,
    val label: String,
    val subtitle: String,
    val baseDurationMs: Long,
    val baseAmplitude: Int
) {
    CRISP("crisp", "Crisp Mech", "Sharp tactile click", 16L, 195),
    GLASS("glass", "Subtle Glass", "Delicate tap bounce", 11L, 115),
    HEAVY("heavy", "Heavy Thump", "Deep firm keystroke", 26L, 255),
    SILK("silk", "Silk Tick", "Ultra-light whisper", 8L, 70),
    OFF("off", "Silent", "No vibration", 0L, 0);

    companion object {
        fun fromId(id: String?): HapticProfile = entries.firstOrNull { it.id == id } ?: CRISP
    }
}

data class ThemePreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val backdrop: GlassBackdrop,
    val tint: GlassTint,
    val style: GlassStyle,
    val opacity: Float,
    val blur: Float,
    val glow: Float,
    val cornerRadius: Float
)

object ThemePresets {
    val all = listOf(
        ThemePreset("goat_pro", "Goat Pro", "Matte keys made for RGB", GlassBackdrop.OBSIDIAN, GlassTint.GLACIER, GlassStyle.MIDNIGHT, 0.22f, 0f, 0.45f, 10f),
        ThemePreset("simple_dark", "Simple Dark", "Clean everyday matte dark", GlassBackdrop.SIMPLE_CHARCOAL, GlassTint.TITANIUM, GlassStyle.SIMPLE_DARK, 0.24f, 0f, 0.35f, 10f),
        ThemePreset("simple_light", "Simple Light", "Crisp clean daylight keys", GlassBackdrop.SIMPLE_SNOW, GlassTint.COBALT, GlassStyle.SIMPLE_LIGHT, 0.85f, 0f, 0.30f, 10f),
        ThemePreset("ios_clear", "Pure Crystal", "Ultra-clear aurora glass", GlassBackdrop.AURORA, GlassTint.CRYSTAL, GlassStyle.CRYSTAL, 0.11f, 22f, 0.78f, 13f),
        ThemePreset("holographic", "Liquid Silk", "Iridescent prism edges", GlassBackdrop.NEBULA, GlassTint.GLACIER, GlassStyle.PRISM_IRIDESCENT, 0.13f, 20f, 0.92f, 15f),
        ThemePreset("cyber_neon", "RGB Gamer", "Animated RGB + mechanical", GlassBackdrop.CYBER_NEON, GlassTint.MINT_NEON, GlassStyle.NEON_EDGE, 0.14f, 14f, 1.0f, 10f),
        ThemePreset("smoked_ti", "Titanium Pro", "Obsidian liquid chrome", GlassBackdrop.OBSIDIAN, GlassTint.CHAMPAGNE, GlassStyle.CHROME, 0.18f, 18f, 0.74f, 10f),
        ThemePreset("velvet", "Velvet Rose", "Soft frosted blush blur", GlassBackdrop.VELVET_ROSE, GlassTint.ROSE, GlassStyle.FROSTED, 0.24f, 26f, 0.65f, 18f),
        ThemePreset("air_minimal", "Borderless Air", "Pure floating typography", GlassBackdrop.COSMIC_VOID, GlassTint.COBALT, GlassStyle.BORDERLESS, 0.08f, 24f, 0.45f, 14f)
    )
}

data class KeyboardSettings(
    val backdrop: GlassBackdrop = GlassBackdrop.AURORA,
    val tint: GlassTint = GlassTint.GLACIER,
    val glassStyle: GlassStyle = GlassStyle.MIDNIGHT,
    val glassOpacity: Float = 0.14f,
    val blurRadiusDp: Float = 20f,
    val borderGlow: Float = 0.72f,
    val keyCornerRadiusDp: Float = 13f,
    val keyHeightDp: Float = 48f,
    val keySpacingDp: Float = 5f,
    val bottomLiftDp: Float = 0f,
    val oneHandedMode: OneHandedMode = OneHandedMode.FULL,
    val hapticProfile: HapticProfile = HapticProfile.CRISP,
    val hapticStrength: Float = 0.85f,
    val soundEnabled: Boolean = false,
    val gamingModeEnabled: Boolean = false,
    val rgbEffect: RgbEffect = RgbEffect.WAVE,
    val rgbSpeed: Float = 1.2f,
    val rgbGlow: Float = 0.90f,
    val mechanicalSound: MechanicalSoundProfile = MechanicalSoundProfile.BLUE_CLICKY,
    val showNumberRow: Boolean = true,
    val showKeyPopup: Boolean = true,
    val autoCapitalize: Boolean = true,
    val autoCorrectEnabled: Boolean = true,
    val predictionsEnabled: Boolean = true,
    val doubleSpacePeriod: Boolean = false,
    val spaceSwipeLangSwitch: Boolean = true,
    val latinLayoutVariant: LatinLayoutVariant = LatinLayoutVariant.STANDARD,
    val personalDictionary: List<String> = listOf("GoatKey", "GOAT"),
    val quickSnippets: List<String> = DEFAULT_SNIPPETS,
    val enabledLanguageCodes: List<String> = DEFAULT_ENABLED_LANGUAGES,
    val activeLanguageCode: String = "en_us",
    val swipeTyping: Boolean = true,
    val arabizi: Boolean = false,
    /** The app behind shows through the keyboard, blurred where the phone can. */
    val transparentBlur: Boolean = false,
    /** The keyboard takes the colour of the app being typed in. */
    val chameleon: Boolean = false,
    /** Chameleon reads the colour from the screen itself instead of the app icon. */
    val chameleonScreen: Boolean = false
) {
    companion object {
        val DEFAULT_ENABLED_LANGUAGES = listOf(
            "en_us", "es", "fr", "de", "hi", "ar", "ja", "ko", "zh_cn"
        )
        val DEFAULT_SNIPPETS = listOf(
            "On my way! 🚀",
            "Thanks so much",
            "Call me when free",
            "Sounds great, see you soon!",
            "Typed with Goat Keyboard 🐐"
        )
    }
}

class KeyboardPreferencesRepository(context: Context) {
    private val dataStore = context.applicationContext.keyboardDataStore

    private object Keys {
        val BACKDROP = stringPreferencesKey("backdrop")
        val TINT = stringPreferencesKey("tint")
        val GLASS_STYLE = stringPreferencesKey("glass_style")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val BLUR_RADIUS = floatPreferencesKey("blur_radius")
        val BORDER_GLOW = floatPreferencesKey("border_glow")
        val KEY_CORNER_RADIUS = floatPreferencesKey("key_corner_radius")
        val KEY_HEIGHT = floatPreferencesKey("key_height")
        val KEY_SPACING = floatPreferencesKey("key_spacing")
        val BOTTOM_LIFT = floatPreferencesKey("bottom_lift")
        val ONE_HANDED = stringPreferencesKey("one_handed")
        val HAPTIC_PROFILE = stringPreferencesKey("haptic_profile")
        val HAPTIC_STRENGTH = floatPreferencesKey("haptic_strength")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val GAMING_MODE = booleanPreferencesKey("gaming_mode")
        val RGB_EFFECT = stringPreferencesKey("rgb_effect")
        val RGB_SPEED = floatPreferencesKey("rgb_speed")
        val RGB_GLOW = floatPreferencesKey("rgb_glow")
        val MECH_SOUND = stringPreferencesKey("mech_sound")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val SHOW_KEY_POPUP = booleanPreferencesKey("show_key_popup")
        val AUTO_CAPITALIZE = booleanPreferencesKey("auto_capitalize")
        val AUTO_CORRECT = booleanPreferencesKey("auto_correct")
        val PREDICTIONS = booleanPreferencesKey("predictions")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val SPACE_SWIPE_LANG = booleanPreferencesKey("space_swipe_lang")
        val LATIN_VARIANT = stringPreferencesKey("latin_variant")
        val PERSONAL_DICT = stringPreferencesKey("personal_dict")
        val QUICK_SNIPPETS = stringPreferencesKey("quick_snippets")
        val ENABLED_LANGUAGES = stringPreferencesKey("enabled_languages")
        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language")
        val SWIPE_TYPING = booleanPreferencesKey("swipe_typing")
        val ARABIZI = booleanPreferencesKey("arabizi")
        val TRANSPARENT_BLUR = booleanPreferencesKey("transparent_blur")
        val CHAMELEON = booleanPreferencesKey("chameleon")
        val CHAMELEON_SCREEN = booleanPreferencesKey("chameleon_screen")
    }

    private fun readSettings(prefs: Preferences): KeyboardSettings {
        val enabledRaw = prefs[Keys.ENABLED_LANGUAGES]
        val enabledList = if (enabledRaw.isNullOrBlank()) {
            KeyboardSettings.DEFAULT_ENABLED_LANGUAGES
        } else {
            enabledRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                .ifEmpty { KeyboardSettings.DEFAULT_ENABLED_LANGUAGES }
        }
        val activeRaw = prefs[Keys.ACTIVE_LANGUAGE] ?: enabledList.first()
        val activeCode = if (enabledList.contains(activeRaw)) activeRaw else enabledList.first()
        val personalRaw = prefs[Keys.PERSONAL_DICT]
        val personalList = if (personalRaw == null) {
            listOf("GoatKey", "GOAT")
        } else {
            personalRaw.split("|").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        }
        val snippetsRaw = prefs[Keys.QUICK_SNIPPETS]
        val snippetsList = if (snippetsRaw == null) {
            KeyboardSettings.DEFAULT_SNIPPETS
        } else {
            snippetsRaw.split("||").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        }
        return KeyboardSettings(
            backdrop = GlassBackdrop.fromId(prefs[Keys.BACKDROP]),
            tint = GlassTint.fromId(prefs[Keys.TINT]),
            glassStyle = GlassStyle.fromId(prefs[Keys.GLASS_STYLE]),
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.14f,
            blurRadiusDp = prefs[Keys.BLUR_RADIUS] ?: 20f,
            borderGlow = prefs[Keys.BORDER_GLOW] ?: 0.72f,
            keyCornerRadiusDp = prefs[Keys.KEY_CORNER_RADIUS] ?: 13f,
            keyHeightDp = prefs[Keys.KEY_HEIGHT] ?: 48f,
            keySpacingDp = prefs[Keys.KEY_SPACING] ?: 5f,
            bottomLiftDp = prefs[Keys.BOTTOM_LIFT] ?: 0f,
            oneHandedMode = OneHandedMode.fromId(prefs[Keys.ONE_HANDED]),
            hapticProfile = HapticProfile.fromId(prefs[Keys.HAPTIC_PROFILE]),
            hapticStrength = prefs[Keys.HAPTIC_STRENGTH] ?: 0.85f,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            gamingModeEnabled = prefs[Keys.GAMING_MODE] ?: false,
            rgbEffect = RgbEffect.fromId(prefs[Keys.RGB_EFFECT]),
            rgbSpeed = prefs[Keys.RGB_SPEED] ?: 1.2f,
            rgbGlow = prefs[Keys.RGB_GLOW] ?: 0.90f,
            mechanicalSound = MechanicalSoundProfile.fromId(prefs[Keys.MECH_SOUND]),
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: true,
            showKeyPopup = prefs[Keys.SHOW_KEY_POPUP] ?: true,
            autoCapitalize = prefs[Keys.AUTO_CAPITALIZE] ?: true,
            autoCorrectEnabled = prefs[Keys.AUTO_CORRECT] ?: true,
            predictionsEnabled = prefs[Keys.PREDICTIONS] ?: true,
            doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: false,
            spaceSwipeLangSwitch = prefs[Keys.SPACE_SWIPE_LANG] ?: true,
            latinLayoutVariant = LatinLayoutVariant.fromId(prefs[Keys.LATIN_VARIANT]),
            personalDictionary = personalList,
            quickSnippets = snippetsList,
            enabledLanguageCodes = enabledList,
            activeLanguageCode = activeCode,
            swipeTyping = prefs[Keys.SWIPE_TYPING] ?: true,
            arabizi = prefs[Keys.ARABIZI] ?: false,
            transparentBlur = prefs[Keys.TRANSPARENT_BLUR] ?: false,
            chameleon = prefs[Keys.CHAMELEON] ?: false,
            chameleonScreen = prefs[Keys.CHAMELEON_SCREEN] ?: false
        )
    }

    val settingsFlow: Flow<KeyboardSettings> = dataStore.data.map { readSettings(it) }

    /** Every saved choice, for the account backup. */
    suspend fun exportRaw(): JSONObject = JSONObject().also { json ->
        dataStore.data.first().asMap().forEach { (key, value) -> json.put(key.name, value) }
    }

    /** Puts a backup back. Personal words and snippets are added to, never replaced. */
    suspend fun importRaw(json: JSONObject) {
        val mine = dataStore.data.map { readSettings(it) }.first()
        dataStore.edit { prefs ->
            json.keys().forEach { name ->
                when (val value = json.get(name)) {
                    is Boolean -> prefs[booleanPreferencesKey(name)] = value
                    is String -> prefs[stringPreferencesKey(name)] = value
                    // Every number we store is a float.
                    is Number -> prefs[floatPreferencesKey(name)] = value.toFloat()
                }
            }
        }
        update { restored ->
            val ownSnippets = mine.quickSnippets.takeIf { it != KeyboardSettings.DEFAULT_SNIPPETS }.orEmpty()
            restored.copy(
                personalDictionary = (restored.personalDictionary + mine.personalDictionary).distinct(),
                quickSnippets = (restored.quickSnippets + ownSnippets).distinct(),
            )
        }
    }

    suspend fun update(transform: (KeyboardSettings) -> KeyboardSettings) {
        dataStore.edit { prefs ->
            val current = readSettings(prefs)
            val next = transform(current)
            val safeEnabled = next.enabledLanguageCodes.distinct().ifEmpty { listOf("en_us") }
            val safeActive = if (safeEnabled.contains(next.activeLanguageCode)) {
                next.activeLanguageCode
            } else {
                safeEnabled.first()
            }
            prefs[Keys.BACKDROP] = next.backdrop.id
            prefs[Keys.TINT] = next.tint.id
            prefs[Keys.GLASS_STYLE] = next.glassStyle.id
            prefs[Keys.GLASS_OPACITY] = next.glassOpacity.coerceIn(0.04f, 0.60f)
            prefs[Keys.BLUR_RADIUS] = next.blurRadiusDp.coerceIn(0f, 32f)
            prefs[Keys.BORDER_GLOW] = next.borderGlow.coerceIn(0.10f, 1.0f)
            prefs[Keys.KEY_CORNER_RADIUS] = next.keyCornerRadiusDp.coerceIn(4f, 24f)
            prefs[Keys.KEY_HEIGHT] = next.keyHeightDp.coerceIn(40f, 60f)
            prefs[Keys.KEY_SPACING] = next.keySpacingDp.coerceIn(2f, 8f)
            prefs[Keys.BOTTOM_LIFT] = next.bottomLiftDp.coerceIn(0f, 44f)
            prefs[Keys.ONE_HANDED] = next.oneHandedMode.id
            prefs[Keys.HAPTIC_PROFILE] = next.hapticProfile.id
            prefs[Keys.HAPTIC_STRENGTH] = next.hapticStrength.coerceIn(0.1f, 1.0f)
            prefs[Keys.SOUND_ENABLED] = next.soundEnabled
            prefs[Keys.GAMING_MODE] = next.gamingModeEnabled
            prefs[Keys.RGB_EFFECT] = next.rgbEffect.id
            prefs[Keys.RGB_SPEED] = next.rgbSpeed.coerceIn(0.4f, 2.5f)
            prefs[Keys.RGB_GLOW] = next.rgbGlow.coerceIn(0.25f, 1.0f)
            prefs[Keys.MECH_SOUND] = next.mechanicalSound.id
            prefs[Keys.SHOW_NUMBER_ROW] = next.showNumberRow
            prefs[Keys.SHOW_KEY_POPUP] = next.showKeyPopup
            prefs[Keys.AUTO_CAPITALIZE] = next.autoCapitalize
            prefs[Keys.AUTO_CORRECT] = next.autoCorrectEnabled
            prefs[Keys.PREDICTIONS] = next.predictionsEnabled
            prefs[Keys.DOUBLE_SPACE_PERIOD] = next.doubleSpacePeriod
            prefs[Keys.SPACE_SWIPE_LANG] = next.spaceSwipeLangSwitch
            prefs[Keys.LATIN_VARIANT] = next.latinLayoutVariant.id
            prefs[Keys.PERSONAL_DICT] = next.personalDictionary.distinct().joinToString("|")
            prefs[Keys.QUICK_SNIPPETS] = next.quickSnippets.distinct().joinToString("||")
            prefs[Keys.ENABLED_LANGUAGES] = safeEnabled.joinToString(",")
            prefs[Keys.ACTIVE_LANGUAGE] = safeActive
            prefs[Keys.SWIPE_TYPING] = next.swipeTyping
            prefs[Keys.ARABIZI] = next.arabizi
            prefs[Keys.TRANSPARENT_BLUR] = next.transparentBlur
            prefs[Keys.CHAMELEON] = next.chameleon
            prefs[Keys.CHAMELEON_SCREEN] = next.chameleonScreen
        }
    }
}
