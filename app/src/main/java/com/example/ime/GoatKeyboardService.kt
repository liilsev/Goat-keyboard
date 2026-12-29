package com.example.ime

import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.ui.graphics.luminance
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import android.view.WindowInsetsController
import android.graphics.Rect
import kotlinx.coroutines.withContext
import com.example.keyboard.AppColor
import androidx.compose.ui.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.InputType
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import com.example.MainActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.AccountSync
import com.example.data.ClipHistory
import com.example.data.KeyboardPreferencesRepository
import com.example.data.KeyboardSettings
import com.example.haptics.HapticEngine
import com.example.keyboard.AutoCorrectEngine
import com.example.keyboard.FieldRules
import com.example.keyboard.TypingRules
import com.example.keyboard.InputComposer
import com.example.keyboard.LanguageRegistry
import com.example.keyboard.Arabizi
import com.example.keyboard.Lexicons
import com.example.keyboard.ScriptGroup
import com.example.keyboard.ui.GoatGlassKeyboard
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Real system-wide Android InputMethodService backed by Jetpack Compose
 * with clear glass styles, GPU blur, haptics, 137 languages, localized
 * auto-correction, next-word predictions, double-space period, and Hangul composition.
 */
class GoatKeyboardService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var preferences: KeyboardPreferencesRepository
    private lateinit var hapticEngine: HapticEngine
    private val currentToken = mutableStateOf("")
    private val previousWord = mutableStateOf("")
    /** What was typed, what replaced it, and the space or mark that followed. */
    private var lastAutoCorrection: Triple<String, String, String>? = null
    private val fieldRules = mutableStateOf(FieldRules())
    private val sentenceStart = mutableStateOf(false)
    private val textVersion = mutableStateOf(0)
    private var lastSpaceMs: Long = 0L
    private var activeCode = "en_us"
    private val fieldSession = mutableStateOf(0)
    /** Pixels of the keyboard that would sit under the navigation bar. */
    private val bottomInset = mutableStateOf(0)
    private val numericField = mutableStateOf(false)
    private val appColor = mutableStateOf<Int?>(null)
    private val screenColor = mutableStateOf<Int?>(null)
    private var chameleonOn = false
    private var keyboardView: View? = null
    private var colorWatch: Job? = null
    private var colorApp = ""
    private val passwordField = mutableStateOf(false)
    /** The word just swiped: a following letter gets a space, backspace removes it whole. */
    private var swipedWord: String? = null
    private lateinit var clipHistory: ClipHistory
    private lateinit var voiceInput: VoiceInput
    private lateinit var accountSync: AccountSync
    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener { clipHistory.capture() }

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        preferences = KeyboardPreferencesRepository(applicationContext)
        hapticEngine = HapticEngine(applicationContext)
        Lexicons.init(applicationContext)
        clipHistory = ClipHistory(applicationContext)
        accountSync = AccountSync(applicationContext)
        serviceScope.launch { accountSync.sync() }
        voiceInput = VoiceInput(this, serviceScope) { spoken -> handleSpoken(spoken) }
        (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).addPrimaryClipChangedListener(clipListener)
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        if (decorView != null) {
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        val input = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@GoatKeyboardService)
            setViewTreeViewModelStoreOwner(this@GoatKeyboardService)
            setViewTreeSavedStateRegistryOwner(this@GoatKeyboardService)
            setContent {
                val account by accountSync.state.collectAsState()
                val bottom = with(LocalDensity.current) { bottomInset.value.toDp() }
                val settings by preferences.settingsFlow.collectAsState(initial = KeyboardSettings())
                activeCode = settings.activeLanguageCode
                chameleonOn = settings.chameleon && settings.chameleonScreen
                if (!chameleonOn) screenColor.value = null
                MyApplicationTheme {
                    // Re-applied when the choice changes or the window is measured again.
                    val lightScreen = settings.chameleon && settings.chameleonScreen && screenColor.value?.let { Color(it).luminance() > 0.4f } == true
                    LaunchedEffect(settings.transparentBlur, bottomInset.value, lightScreen) {
                        applyWindowLook(input = this@apply, seeThrough = settings.transparentBlur, lightScreen = lightScreen)
                    }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val rules = fieldRules.value
                        GoatGlassKeyboard(
                            settings = settings.copy(
                                autoCorrectEnabled = settings.autoCorrectEnabled && rules.words,
                                predictionsEnabled = settings.predictionsEnabled && rules.words,
                                autoCapitalize = settings.autoCapitalize && rules.prose,
                            ),
                            sentenceStart = sentenceStart.value,
                            textVersion = textVersion.value,
                            hapticEngine = hapticEngine,
                            currentToken = currentToken.value,
                            previousWord = previousWord.value,
                            showInternalBackdrop = true,
                            attached = true,
                            appColor = appColor.value?.let { Color(it) },
                            screenColor = screenColor.value?.let { Color(it) },
                            bottomInset = bottom,
                            onCommitText = { text -> handleCommit(text, settings) },
                            onCommitSuggestion = { suggestion -> handleSuggestion(suggestion, settings) },
                            onBackspace = { handleBackspace(settings) },
                            onEnter = { handleEnter() },
                            onSwitchLanguage = { code ->
                                activeCode = code
                                currentToken.value = ""
                                previousWord.value = ""
                                lastAutoCorrection = null
                                serviceScope.launch {
                                    preferences.update { it.copy(activeLanguageCode = code) }
                                }
                            },
                            onUpdateSettings = { transform ->
                                serviceScope.launch { preferences.update(transform) }
                            },
                            onOpenSettings = {
                                val intent = Intent(this@GoatKeyboardService, MainActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                startActivity(intent)
                            },
                            onEditAction = { action -> handleEditAction(action) },
                            onHideKeyboard = { requestHideSelf(0) },
                            fieldSession = fieldSession.value,
                            numericField = numericField.value,
                            onSwipeWord = { word -> handleSwipeWord(word) },
                            onCursorMove = { steps -> handleCursorMove(steps) },
                            // Nothing is dictated into password boxes.
                            onVoice = if (passwordField.value) null else {
                                { voiceInput.toggle(settings.activeLanguageCode) }
                            },
                            voiceStatus = voiceInput.status.value,
                            clipHistory = clipHistory,
                            account = account,
                            onManageAccount = {
                                runCatching {
                                    startActivity(accountSync.manageIntent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            },
                        )
                    }
                }
            }
        }
        keyboardView = input
        input.viewTreeObserver.addOnGlobalLayoutListener { measureBottomInset(input) }
        return input
    }

    /** Follows the screen while the keyboard is up: pages and dark mode change under it. */
    private fun watchScreenColor() {
        colorWatch?.cancel()
        colorWatch = serviceScope.launch {
            delay(350) // Let the keyboard finish sliding in.
            while (true) {
                val view = keyboardView
                if (chameleonOn && !passwordField.value && view != null && view.height > 0) {
                    val position = IntArray(2)
                    view.getLocationOnScreen(position)
                    val dp = resources.displayMetrics.density
                    val strip = Rect(
                        (position[0] + view.width * 0.08f).toInt(),
                        (position[1] - 20 * dp).toInt(),
                        (position[0] + view.width * 0.92f).toInt(),
                        (position[1] - 4 * dp).toInt(),
                    )
                    ScreenColorService.sample(strip) { screenColor.value = it }
                }
                delay(1500)
            }
        }
    }

    /**
     * Clears the system's own bar colour so the keyboard reaches the screen edge, and
     * blurs what is behind when asked. Blur needs Android 12 and a phone that allows it.
     */
    private fun applyWindowLook(input: View, seeThrough: Boolean, lightScreen: Boolean) {
        val keyboardWindow = window?.window ?: return
        // A light keyboard needs a dark back button.
        if (Build.VERSION.SDK_INT >= 30) {
            val light = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            keyboardWindow.insetsController?.setSystemBarsAppearance(if (lightScreen) light else 0, light)
        }
        keyboardWindow.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) keyboardWindow.isNavigationBarContrastEnforced = false
        if (Build.VERSION.SDK_INT >= 31) {
            // The blur covers the whole window, so only when the window is just the keyboard.
            val position = IntArray(2)
            input.getLocationInWindow(position)
            val fitsKeyboard = position[1] <= 48 * resources.displayMetrics.density
            keyboardWindow.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
            keyboardWindow.setBackgroundBlurRadius(
                if (seeThrough && fitsKeyboard) (24 * resources.displayMetrics.density).toInt() else 0,
            )
        }
    }

    /**
     * Read straight from the window: the keyboard's own window does not reliably
     * pass these on to Compose, which left the keys over the back button.
     */
    private fun measureBottomInset(view: View) {
        val decor = window?.window?.decorView ?: return
        val insets = decor.rootWindowInsets ?: return
        var bar = if (Build.VERSION.SDK_INT >= 30) {
            insets.getInsetsIgnoringVisibility(
                WindowInsets.Type.navigationBars() or WindowInsets.Type.tappableElement(),
            ).bottom
        } else {
            @Suppress("DEPRECATION") insets.stableInsetBottom
        }
        if (bar == 0 && Build.VERSION.SDK_INT >= 35) {
            val id = resources.getIdentifier("navigation_bar_frame_height", "dimen", "android")
                .takeIf { it != 0 } ?: resources.getIdentifier("navigation_bar_height", "dimen", "android")
            if (id != 0) bar = resources.getDimensionPixelSize(id)
        }
        // Only what really overlaps: older Android already places the keyboard above the bar.
        val position = IntArray(2)
        view.getLocationInWindow(position)
        val overlap = (position[1] + view.height - (decor.height - bar)).coerceIn(0, bar)
        if (bottomInset.value != overlap) bottomInset.value = overlap
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        fieldRules.value = TypingRules.rulesFor(info?.inputType ?: 0)
        currentToken.value = ""
        previousWord.value = ""
        lastAutoCorrection = null
        swipedWord = null
        val type = info?.inputType ?: 0
        val kind = type and InputType.TYPE_MASK_CLASS
        val variation = type and InputType.TYPE_MASK_VARIATION
        numericField.value = kind == InputType.TYPE_CLASS_NUMBER ||
            kind == InputType.TYPE_CLASS_PHONE || kind == InputType.TYPE_CLASS_DATETIME
        passwordField.value = (kind == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) ||
            (kind == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
        if (!restarting) fieldSession.value++
        if (info?.packageName != colorApp) {
            colorApp = info?.packageName.orEmpty()
            screenColor.value = null
        }
        watchScreenColor()
        info?.packageName?.let { app ->
            serviceScope.launch {
                appColor.value = withContext(Dispatchers.Default) { AppColor.of(applicationContext, app) }
            }
        }
        clipHistory.capture()
        serviceScope.launch { accountSync.syncIfStale() }
        refreshFromEditor()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    /** Also called when the user taps somewhere else in the text. */
    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        refreshFromEditor()
    }

    /** Reads the word and sentence position from the text itself instead of guessing them. */
    private fun refreshFromEditor() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        val code = activeCode
        currentToken.value = when {
            !fieldRules.value.words -> ""
            // Chinese and Japanese have no spaces: keep only what was typed here.
            code in UNSPACED -> currentToken.value.takeIf { before.endsWith(it) }.orEmpty()
            else -> TypingRules.wordBefore(before)
        }
        sentenceStart.value = TypingRules.startsSentence(before)
        textVersion.value++
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        voiceInput.stop()
        colorWatch?.cancel()
        // Picks up theme, word and snippet changes made from the keyboard itself.
        serviceScope.launch { accountSync.syncIfStale() }
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        voiceInput.release()
        (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).removePrimaryClipChangedListener(clipListener)
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun handleCommit(text: String, settings: KeyboardSettings) {
        val ic = currentInputConnection ?: return
        val lang = LanguageRegistry.getByCode(settings.activeLanguageCode)

        val swiped = swipedWord
        swipedWord = null
        if (swiped != null && text.length == 1 && text[0].isLetter() &&
            ic.getTextBeforeCursor(swiped.length, 0)?.toString() == swiped
        ) {
            ic.commitText(" ", 1)
            previousWord.value = swiped
            currentToken.value = ""
        }

        if (lang.code == "ko" && text.length == 1 && InputComposer.isHangulJamo(text[0])) {
            val prev = ic.getTextBeforeCursor(1, 0)?.firstOrNull()
            val (toDelete, replacement) = InputComposer.combineHangul(prev, text[0])
            if (toDelete > 0) ic.deleteSurroundingText(toDelete, 0)
            ic.commitText(replacement, 1)
            lastAutoCorrection = null
            return
        }

        // A double-space period is valid only for two consecutive space taps.
        // Any letter, punctuation, or other committed text breaks the sequence.
        if (text != " " || !settings.doubleSpacePeriod || !fieldRules.value.prose) {
            lastSpaceMs = 0L
        }

        if (text == " " && settings.doubleSpacePeriod && fieldRules.value.prose) {
            val now = System.currentTimeMillis()
            val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
            if (now - lastSpaceMs < 420L && before.length == 2 && before[1] == ' ' && before[0].isLetterOrDigit()) {
                ic.deleteSurroundingText(1, 0)
                ic.commitText(". ", 1)
                lastSpaceMs = 0L
                currentToken.value = ""
                lastAutoCorrection = null
                return
            }
            lastSpaceMs = now
        }

        val rules = fieldRules.value
        if (!rules.words) {
            // Passwords, addresses and numbers are typed exactly as they are.
            lastAutoCorrection = null
            ic.commitText(text, 1)
            return
        }

        val isBoundary = text.length == 1 && text[0] in BOUNDARIES
        if (isBoundary) {
            val before = ic.getTextBeforeCursor(64, 0)?.toString().orEmpty()
            val token = if (lang.code in UNSPACED) currentToken.value.takeIf { before.endsWith(it) }.orEmpty()
            else TypingRules.wordBefore(before)
            lastAutoCorrection = null
            if (token.isNotEmpty()) {
                val replacement = AutoCorrectEngine.analyze(
                    language = lang,
                    currentToken = token,
                    previousWord = previousWord.value,
                    personalWords = if (settings.arabizi && lang.scriptGroup == ScriptGroup.LATIN) {
                        settings.personalDictionary.toSet() + Arabizi.words
                    } else {
                        settings.personalDictionary.toSet()
                    },
                    autoCorrectEnabled = settings.autoCorrectEnabled,
                    predictionsEnabled = settings.predictionsEnabled
                ).autoCorrectReplacement
                if (replacement != null) {
                    ic.beginBatchEdit()
                    ic.deleteSurroundingText(token.length, 0)
                    ic.commitText(replacement + text, 1)
                    ic.endBatchEdit()
                    previousWord.value = replacement
                    lastAutoCorrection = Triple(token, replacement, text)
                } else {
                    ic.commitText(text, 1)
                    previousWord.value = token
                }
                currentToken.value = ""
                return
            }
            ic.commitText(text, 1)
            return
        }

        lastAutoCorrection = null
        currentToken.value = (currentToken.value + text).takeLast(48)
        ic.commitText(text, 1)
    }

    private fun handleSuggestion(suggestion: String, settings: KeyboardSettings) {
        val ic = currentInputConnection ?: return
        val lang = LanguageRegistry.getByCode(settings.activeLanguageCode)
        val before = ic.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        val tokenLen = currentToken.value.takeIf { before.endsWith(it) }?.length ?: 0
        if (tokenLen > 0) {
            ic.deleteSurroundingText(tokenLen, 0)
        }
        val suffix = if (lang.code in setOf("zh_cn", "yue", "ja")) "" else " "
        ic.commitText(suggestion + suffix, 1)
        previousWord.value = suggestion
        currentToken.value = ""
        lastAutoCorrection = null
        swipedWord = null
    }

    /** A whole word at once, from a swipe or from dictation. */
    private fun handleSwipeWord(word: String, spoken: Boolean = false) {
        val ic = currentInputConnection ?: return
        val last = ic.getTextBeforeCursor(1, 0)?.lastOrNull()
        val needsSpace = last != null && !last.isWhitespace() && last !in "([{\"'@#/-_"
        ic.commitText(if (needsSpace) " $word" else word, 1)
        lastAutoCorrection = null
        swipedWord = word
        if (!spoken) currentToken.value = word
    }

    /** Speech arrives in lower case, so a new sentence gets its capital here. */
    private fun handleSpoken(words: String) {
        val before = currentInputConnection?.getTextBeforeCursor(3, 0)?.trimEnd()
        val starts = before != null && (before.isEmpty() || before.last() in ".!?\n")
        handleSwipeWord(if (starts) words.replaceFirstChar { it.uppercase() } else words, spoken = true)
    }

    private fun handleCursorMove(steps: Int) {
        val ic = currentInputConnection ?: return
        // At either end of the text an arrow key would jump to another box.
        val room = if (steps < 0) ic.getTextBeforeCursor(1, 0) else ic.getTextAfterCursor(1, 0)
        if (room.isNullOrEmpty()) return
        swipedWord = null
        lastAutoCorrection = null
        sendDownUpKeyEvents(if (steps < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT)
    }

    private fun handleBackspace(settings: KeyboardSettings) {
        val ic = currentInputConnection ?: return
        val lang = LanguageRegistry.getByCode(settings.activeLanguageCode)

        if (!ic.getSelectedText(0).isNullOrEmpty()) {
            lastAutoCorrection = null
            ic.commitText("", 1)
            return
        }

        val swiped = swipedWord
        swipedWord = null
        if (swiped != null && ic.getTextBeforeCursor(swiped.length, 0)?.toString() == swiped) {
            ic.deleteSurroundingText(swiped.length, 0)
            currentToken.value = ""
            lastAutoCorrection = null
            return
        }

        val lastAuto = lastAutoCorrection
        if (lastAuto != null) {
            val (original, corrected, mark) = lastAuto
            val typed = corrected + mark
            if (ic.getTextBeforeCursor(typed.length, 0)?.toString() == typed) {
                ic.deleteSurroundingText(typed.length, 0)
                ic.commitText(original, 1)
                currentToken.value = original
                lastAutoCorrection = null
                return
            }
        }
        lastAutoCorrection = null

        if (lang.code == "ko") {
            val prev = ic.getTextBeforeCursor(1, 0)?.firstOrNull()
            val decomposed = InputComposer.backspaceHangul(prev)
            if (decomposed != null) {
                ic.deleteSurroundingText(1, 0)
                ic.commitText(decomposed, 1)
                return
            }
        }
        if (currentToken.value.isNotEmpty()) {
            currentToken.value = currentToken.value.dropLast(1)
        }
        val length = TypingRules.backspaceLength(ic.getTextBeforeCursor(32, 0)?.toString().orEmpty())
        if (length > 0) {
            ic.deleteSurroundingText(length, 0)
        } else {
            // The box does not let us read it: let it handle the key itself.
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
    }

    private fun handleEditAction(action: String) {
        val ic = currentInputConnection ?: return
        when (action) {
            "select_all" -> ic.performContextMenuAction(android.R.id.selectAll)
            "copy" -> ic.performContextMenuAction(android.R.id.copy)
            "cut" -> ic.performContextMenuAction(android.R.id.cut)
            "paste" -> ic.performContextMenuAction(android.R.id.paste)
            "move_left" -> sendDpad(ic, KeyEvent.KEYCODE_DPAD_LEFT)
            "move_right" -> sendDpad(ic, KeyEvent.KEYCODE_DPAD_RIGHT)
            "move_up" -> sendDpad(ic, KeyEvent.KEYCODE_DPAD_UP)
            "move_down" -> sendDpad(ic, KeyEvent.KEYCODE_DPAD_DOWN)
        }
    }

    private fun sendDpad(ic: android.view.inputmethod.InputConnection, keyCode: Int) {
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        currentToken.value = ""
        previousWord.value = ""
        lastAutoCorrection = null
        val options = currentInputEditorInfo?.imeOptions ?: 0
        val action = options and EditorInfo.IME_MASK_ACTION
        // Chat boxes set this flag to say that Enter means a new line, not Send.
        val newLine = options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0
        if (!newLine && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        }
    }

    private companion object {
        val UNSPACED = setOf("zh_cn", "zh_tw", "yue", "ja")
        const val BOUNDARIES = " .,!?،؟"
    }
}
