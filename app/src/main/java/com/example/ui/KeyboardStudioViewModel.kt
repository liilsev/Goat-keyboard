package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GlassBackdrop
import com.example.data.GlassStyle
import com.example.data.GlassTint
import com.example.data.HapticProfile
import com.example.data.KeyboardPreferencesRepository
import com.example.data.KeyboardSettings
import com.example.data.LatinLayoutVariant
import com.example.data.MechanicalSoundProfile
import com.example.data.RgbEffect
import com.example.data.ThemePreset
import com.example.haptics.HapticEngine
import com.example.ime.ImeActivationState
import com.example.ime.ImeStatusHelper
import com.example.keyboard.AutoCorrectEngine
import com.example.keyboard.InputComposer
import com.example.keyboard.LanguageRegistry
import com.example.keyboard.ScriptGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StudioTab {
    HOME,
    STUDIO,
    GLASS,
    LANGUAGES
}

class KeyboardStudioViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = KeyboardPreferencesRepository(application)
    val hapticEngine = HapticEngine(application)

    val settings: StateFlow<KeyboardSettings> = preferences.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KeyboardSettings()
    )

    private val _selectedTab = MutableStateFlow(StudioTab.HOME)
    val selectedTab: StateFlow<StudioTab> = _selectedTab.asStateFlow()

    private val _playgroundText = MutableStateFlow("Try typing 'teh' or 'espanol' + Space ✨")
    val playgroundText: StateFlow<String> = _playgroundText.asStateFlow()

    private val _currentToken = MutableStateFlow("")
    val currentToken: StateFlow<String> = _currentToken.asStateFlow()

    private val _previousWord = MutableStateFlow("")
    val previousWord: StateFlow<String> = _previousWord.asStateFlow()

    private val _lastAutoCorrection = MutableStateFlow<Pair<String, String>?>(null)
    val lastAutoCorrection: StateFlow<Pair<String, String>?> = _lastAutoCorrection.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedScriptFilter = MutableStateFlow(ScriptGroup.ALL)
    val selectedScriptFilter: StateFlow<ScriptGroup> = _selectedScriptFilter.asStateFlow()

    private val _imeStatus = MutableStateFlow(ImeStatusHelper.getStatus(application))
    val imeStatus: StateFlow<ImeActivationState> = _imeStatus.asStateFlow()

    private var lastSpaceTimestampMs: Long = 0L

    fun refreshImeStatus() {
        _imeStatus.value = ImeStatusHelper.getStatus(getApplication())
    }

    fun selectTab(tab: StudioTab) {
        _selectedTab.value = tab
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSelectScriptFilter(group: ScriptGroup) {
        _selectedScriptFilter.value = group
    }

    fun commitText(text: String) {
        val s = settings.value
        val lang = LanguageRegistry.getByCode(s.activeLanguageCode)
        val current = _playgroundText.value

        // Hangul 2-Bul live Jamo syllable composition
        if (lang.code == "ko" && text.length == 1 && InputComposer.isHangulJamo(text[0])) {
            val prev = current.lastOrNull()
            val (toDelete, replacement) = InputComposer.combineHangul(prev, text[0])
            _playgroundText.value = current.dropLast(toDelete) + replacement
            _lastAutoCorrection.value = null
            return
        }

        // Double-space -> period shortcut
        if (text == " " && s.doubleSpacePeriod) {
            val now = System.currentTimeMillis()
            if (now - lastSpaceTimestampMs < 420L && current.endsWith(" ") && current.length >= 2 && current[current.length - 2].isLetterOrDigit()) {
                _playgroundText.value = current.dropLast(1) + ". "
                lastSpaceTimestampMs = 0L
                _currentToken.value = ""
                _lastAutoCorrection.value = null
                return
            }
            lastSpaceTimestampMs = now
        }

        val isBoundary = text == " " || text == "." || text == "," || text == "!" || text == "?" || text == "،"
        if (isBoundary) {
            val token = _currentToken.value
            if (token.isNotEmpty()) {
                val result = AutoCorrectEngine.analyze(
                    language = lang,
                    currentToken = token,
                    previousWord = _previousWord.value,
                    personalWords = s.personalDictionary.toSet(),
                    autoCorrectEnabled = s.autoCorrectEnabled,
                    predictionsEnabled = s.predictionsEnabled
                )
                val replacement = result.autoCorrectReplacement
                if (replacement != null && current.endsWith(token)) {
                    _playgroundText.value = current.dropLast(token.length) + replacement + text
                    _previousWord.value = replacement
                    _lastAutoCorrection.value = token to replacement
                } else {
                    _playgroundText.value = current + text
                    _previousWord.value = token
                    _lastAutoCorrection.value = null
                }
                _currentToken.value = ""
                return
            }
            _lastAutoCorrection.value = null
            _playgroundText.value = current + text
            return
        }

        _lastAutoCorrection.value = null
        _playgroundText.value = current + text
        _currentToken.value = (_currentToken.value + text).takeLast(24)
    }

    fun swipeWord(word: String) {
        val current = _playgroundText.value
        val spacer = if (current.isEmpty() || current.last().isWhitespace()) "" else " "
        _playgroundText.value = current + spacer + word
        _currentToken.value = word
        _lastAutoCorrection.value = null
    }

    fun commitSuggestion(suggestion: String) {
        val s = settings.value
        val lang = LanguageRegistry.getByCode(s.activeLanguageCode)
        val current = _playgroundText.value
        val token = _currentToken.value
        if (token.isNotEmpty() && current.endsWith(token)) {
            val trailingSpace = if (lang.code in setOf("zh_cn", "yue", "ja")) "" else " "
            _playgroundText.value = current.dropLast(token.length) + suggestion + trailingSpace
            _previousWord.value = suggestion
        } else {
            val spacer = if (current.isEmpty() || current.endsWith(" ") || current.endsWith("\n")) "" else " "
            _playgroundText.value = current + spacer + suggestion + " "
            _previousWord.value = suggestion
        }
        _currentToken.value = ""
        _lastAutoCorrection.value = null
    }

    fun backspace() {
        val current = _playgroundText.value
        if (current.isEmpty()) return
        val lang = LanguageRegistry.getByCode(settings.value.activeLanguageCode)

        // One-tap Undo Auto-Correction immediately on Backspace
        val lastAuto = _lastAutoCorrection.value
        if (lastAuto != null) {
            val (orig, corrected) = lastAuto
            if (current.endsWith("$corrected ")) {
                _playgroundText.value = current.dropLast(corrected.length + 1) + orig
                _currentToken.value = orig
                _lastAutoCorrection.value = null
                return
            }
        }
        _lastAutoCorrection.value = null

        if (lang.code == "ko") {
            val decomposed = InputComposer.backspaceHangul(current.lastOrNull())
            if (decomposed != null) {
                _playgroundText.value = current.dropLast(1) + decomposed
                return
            }
        }

        val lastCodePoint = current.codePointBefore(current.length)
        val charCount = Character.charCount(lastCodePoint)
        val nextText = current.dropLast(charCount)
        _playgroundText.value = nextText
        _currentToken.value = if (_currentToken.value.isNotEmpty()) {
            _currentToken.value.dropLast(charCount.coerceAtMost(_currentToken.value.length))
        } else {
            nextText.takeLastWhile { !it.isWhitespace() && it != '.' && it != ',' }
        }
    }

    fun enter() {
        _playgroundText.value += "\n"
        _currentToken.value = ""
        _previousWord.value = ""
        _lastAutoCorrection.value = null
    }

    fun clearPlayground() {
        _playgroundText.value = ""
        _currentToken.value = ""
        _previousWord.value = ""
        _lastAutoCorrection.value = null
    }

    fun setSamplePhraseForActiveLanguage() {
        val lang = LanguageRegistry.getByCode(settings.value.activeLanguageCode)
        _playgroundText.value = lang.samplePhrase
        _currentToken.value = ""
        _previousWord.value = ""
        _lastAutoCorrection.value = null
    }

    fun applyPreset(preset: ThemePreset) = updateSettings { s ->
        val nextGaming = when (preset.id) {
            "cyber_neon" -> true
            "simple_dark", "simple_light" -> false
            else -> s.gamingModeEnabled
        }
        s.copy(
            backdrop = preset.backdrop,
            tint = preset.tint,
            glassStyle = preset.style,
            glassOpacity = preset.opacity,
            blurRadiusDp = preset.blur,
            borderGlow = preset.glow,
            keyCornerRadiusDp = preset.cornerRadius,
            gamingModeEnabled = nextGaming
        )
    }

    fun cycleBackdrop() = updateSettings { s ->
        val all = GlassBackdrop.entries
        val next = all[(all.indexOf(s.backdrop) + 1) % all.size]
        s.copy(backdrop = next)
    }

    fun setBackdrop(backdrop: GlassBackdrop) = updateSettings { it.copy(backdrop = backdrop) }
    fun setTint(tint: GlassTint) = updateSettings { it.copy(tint = tint) }
    fun setGlassStyle(style: GlassStyle) = updateSettings { it.copy(glassStyle = style) }
    fun setGlassOpacity(value: Float) = updateSettings { it.copy(glassOpacity = value) }
    fun setBlurRadius(value: Float) = updateSettings { it.copy(blurRadiusDp = value) }
    fun setBorderGlow(value: Float) = updateSettings { it.copy(borderGlow = value) }
    fun setKeyCornerRadius(value: Float) = updateSettings { it.copy(keyCornerRadiusDp = value) }
    fun setKeyHeight(value: Float) = updateSettings { it.copy(keyHeightDp = value) }
    fun setKeySpacing(value: Float) = updateSettings { it.copy(keySpacingDp = value) }
    fun setHapticProfile(profile: HapticProfile) = updateSettings { it.copy(hapticProfile = profile) }
    fun setHapticStrength(value: Float) = updateSettings { it.copy(hapticStrength = value) }
    fun setSoundEnabled(enabled: Boolean) = updateSettings { it.copy(soundEnabled = enabled) }
    fun setGamingMode(enabled: Boolean) = updateSettings { it.copy(gamingModeEnabled = enabled) }
    fun toggleGamingMode() = updateSettings { it.copy(gamingModeEnabled = !it.gamingModeEnabled) }
    fun setRgbEffect(effect: RgbEffect) = updateSettings { it.copy(rgbEffect = effect) }
    fun setRgbSpeed(value: Float) = updateSettings { it.copy(rgbSpeed = value) }
    fun setRgbGlow(value: Float) = updateSettings { it.copy(rgbGlow = value) }
    fun setMechanicalSound(profile: MechanicalSoundProfile) = updateSettings { it.copy(mechanicalSound = profile) }
    fun setShowNumberRow(enabled: Boolean) = updateSettings { it.copy(showNumberRow = enabled) }
    fun setShowKeyPopup(enabled: Boolean) = updateSettings { it.copy(showKeyPopup = enabled) }
    fun setAutoCapitalize(enabled: Boolean) = updateSettings { it.copy(autoCapitalize = enabled) }
    fun setAutoCorrectEnabled(enabled: Boolean) = updateSettings { it.copy(autoCorrectEnabled = enabled) }
    fun setPredictionsEnabled(enabled: Boolean) = updateSettings { it.copy(predictionsEnabled = enabled) }
    fun setDoubleSpacePeriod(enabled: Boolean) = updateSettings { it.copy(doubleSpacePeriod = enabled) }
    fun setSpaceSwipeLangSwitch(enabled: Boolean) = updateSettings { it.copy(spaceSwipeLangSwitch = enabled) }
    fun setLatinLayoutVariant(variant: LatinLayoutVariant) = updateSettings { it.copy(latinLayoutVariant = variant) }

    fun addPersonalWord(word: String) = updateSettings { s ->
        val clean = word.trim()
        if (clean.isEmpty()) s else s.copy(personalDictionary = (s.personalDictionary + clean).distinct())
    }

    fun removePersonalWord(word: String) = updateSettings { s ->
        s.copy(personalDictionary = s.personalDictionary.filterNot { it == word })
    }

    fun setActiveLanguage(code: String) = updateSettings { s ->
        val updatedEnabled = if (s.enabledLanguageCodes.contains(code)) {
            s.enabledLanguageCodes
        } else {
            s.enabledLanguageCodes + code
        }
        _currentToken.value = ""
        _previousWord.value = ""
        _lastAutoCorrection.value = null
        s.copy(enabledLanguageCodes = updatedEnabled, activeLanguageCode = code)
    }

    fun toggleLanguage(code: String) = updateSettings { s ->
        val current = s.enabledLanguageCodes
        val next = if (current.contains(code)) {
            if (current.size <= 1) current else current.filterNot { it == code }
        } else {
            current + code
        }
        val nextActive = if (next.contains(s.activeLanguageCode)) s.activeLanguageCode else next.first()
        s.copy(enabledLanguageCodes = next, activeLanguageCode = nextActive)
    }

    fun enableAllInScript(group: ScriptGroup) = updateSettings { s ->
        val codes = LanguageRegistry.allLanguages
            .filter { group == ScriptGroup.ALL || it.scriptGroup == group }
            .map { it.code }
        s.copy(enabledLanguageCodes = (s.enabledLanguageCodes + codes).distinct())
    }

    fun updateSettingsTransform(transform: (KeyboardSettings) -> KeyboardSettings) {
        updateSettings(transform)
    }

    fun performPlaygroundEdit(action: String, clipboardText: String?) {
        when (action) {
            "paste" -> if (!clipboardText.isNullOrEmpty()) commitText(clipboardText)
            "move_left", "move_up" -> backspace()
            "select_all" -> Unit
            "cut" -> clearPlayground()
            else -> Unit
        }
    }

    private fun updateSettings(transform: (KeyboardSettings) -> KeyboardSettings) {
        viewModelScope.launch {
            preferences.update(transform)
        }
    }
}
