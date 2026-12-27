package com.example.ime

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import com.example.MainActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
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
import com.example.data.KeyboardPreferencesRepository
import com.example.data.KeyboardSettings
import com.example.haptics.HapticEngine
import com.example.keyboard.AutoCorrectEngine
import com.example.keyboard.InputComposer
import com.example.keyboard.LanguageRegistry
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
    private var lastAutoCorrection: Pair<String, String>? = null
    private var lastSpaceMs: Long = 0L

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
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        if (decorView != null) {
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        return ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@GoatKeyboardService)
            setViewTreeViewModelStoreOwner(this@GoatKeyboardService)
            setViewTreeSavedStateRegistryOwner(this@GoatKeyboardService)
            setContent {
                val settings by preferences.settingsFlow.collectAsState(initial = KeyboardSettings())
                MyApplicationTheme {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        GoatGlassKeyboard(
                            settings = settings,
                            hapticEngine = hapticEngine,
                            currentToken = currentToken.value,
                            previousWord = previousWord.value,
                            showInternalBackdrop = true,
                            onCommitText = { text -> handleCommit(text, settings) },
                            onCommitSuggestion = { suggestion -> handleSuggestion(suggestion, settings) },
                            onBackspace = { handleBackspace(settings) },
                            onEnter = { handleEnter() },
                            onSwitchLanguage = { code ->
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
                            onHideKeyboard = { requestHideSelf(0) }
                        )
                    }
                }
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        currentToken.value = ""
        previousWord.value = ""
        lastAutoCorrection = null
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun handleCommit(text: String, settings: KeyboardSettings) {
        val ic = currentInputConnection ?: return
        val lang = LanguageRegistry.getByCode(settings.activeLanguageCode)

        if (lang.code == "ko" && text.length == 1 && InputComposer.isHangulJamo(text[0])) {
            val prev = ic.getTextBeforeCursor(1, 0)?.firstOrNull()
            val (toDelete, replacement) = InputComposer.combineHangul(prev, text[0])
            if (toDelete > 0) ic.deleteSurroundingText(toDelete, 0)
            ic.commitText(replacement, 1)
            lastAutoCorrection = null
            return
        }

        if (text == " " && settings.doubleSpacePeriod) {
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

        val isBoundary = text == " " || text == "." || text == "," || text == "!" || text == "?" || text == "،"
        if (isBoundary) {
            val token = currentToken.value
            if (token.isNotEmpty()) {
                val result = AutoCorrectEngine.analyze(
                    language = lang,
                    currentToken = token,
                    previousWord = previousWord.value,
                    personalWords = settings.personalDictionary.toSet(),
                    autoCorrectEnabled = settings.autoCorrectEnabled,
                    predictionsEnabled = settings.predictionsEnabled
                )
                val replacement = result.autoCorrectReplacement
                if (replacement != null) {
                    ic.deleteSurroundingText(token.length, 0)
                    ic.commitText(replacement + text, 1)
                    previousWord.value = replacement
                    lastAutoCorrection = token to replacement
                } else {
                    ic.commitText(text, 1)
                    previousWord.value = token
                    lastAutoCorrection = null
                }
                currentToken.value = ""
                return
            }
            lastAutoCorrection = null
            ic.commitText(text, 1)
            return
        }

        lastAutoCorrection = null
        currentToken.value = (currentToken.value + text).takeLast(24)
        ic.commitText(text, 1)
    }

    private fun handleSuggestion(suggestion: String, settings: KeyboardSettings) {
        val ic = currentInputConnection ?: return
        val lang = LanguageRegistry.getByCode(settings.activeLanguageCode)
        val tokenLen = currentToken.value.length
        if (tokenLen > 0) {
            ic.deleteSurroundingText(tokenLen, 0)
        }
        val suffix = if (lang.code in setOf("zh_cn", "yue", "ja")) "" else " "
        ic.commitText(suggestion + suffix, 1)
        previousWord.value = suggestion
        currentToken.value = ""
        lastAutoCorrection = null
    }

    private fun handleBackspace(settings: KeyboardSettings) {
        val ic = currentInputConnection ?: return
        val lang = LanguageRegistry.getByCode(settings.activeLanguageCode)

        val lastAuto = lastAutoCorrection
        if (lastAuto != null) {
            val (orig, corrected) = lastAuto
            val before = ic.getTextBeforeCursor(corrected.length + 1, 0)?.toString().orEmpty()
            if (before == "$corrected ") {
                ic.deleteSurroundingText(corrected.length + 1, 0)
                ic.commitText(orig, 1)
                currentToken.value = orig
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
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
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
        val editorInfo = currentInputEditorInfo
        val action = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_UNSPECIFIED
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }
}
