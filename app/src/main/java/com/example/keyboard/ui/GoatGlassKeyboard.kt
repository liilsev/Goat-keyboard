package com.example.keyboard.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardCapslock
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.R
import com.example.data.GlassBackdrop
import com.example.data.GlassStyle
import com.example.data.GlassTint
import com.example.data.HapticProfile
import com.example.data.KeyboardSettings
import com.example.data.LatinLayoutVariant
import com.example.data.OneHandedMode
import com.example.data.RgbEffect
import com.example.haptics.HapticEngine
import com.example.haptics.KeyFeedbackType
import com.example.keyboard.AutoCorrectEngine
import com.example.keyboard.EmojiData
import com.example.keyboard.LanguageDef
import com.example.keyboard.LanguageRegistry
import com.example.keyboard.LayoutMode
import com.example.keyboard.ScriptLayouts
import com.example.keyboard.ShiftState
import com.example.keyboard.SuggestionCandidate
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.FrostSecondary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianDeep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun GoatGlassKeyboard(
    settings: KeyboardSettings,
    hapticEngine: HapticEngine,
    currentToken: String,
    onCommitText: (String) -> Unit,
    onCommitSuggestion: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    onSwitchLanguage: (String) -> Unit,
    modifier: Modifier = Modifier,
    showInternalBackdrop: Boolean = true,
    onOpenLanguageManager: (() -> Unit)? = null,
    previousWord: String = "",
    onUpdateSettings: (((KeyboardSettings) -> KeyboardSettings) -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onEditAction: ((String) -> Unit)? = null,
    onHideKeyboard: (() -> Unit)? = null,
    /** From the text box: whether a sentence starts at the cursor. Null when there is no text box. */
    sentenceStart: Boolean? = null,
    textVersion: Int = 0
) {
    val view = LocalView.current
    val activeLang = remember(settings.activeLanguageCode) {
        LanguageRegistry.getByCode(settings.activeLanguageCode)
    }
    val enabledLangs = remember(settings.enabledLanguageCodes) {
        settings.enabledLanguageCodes.map { LanguageRegistry.getByCode(it) }.ifEmpty {
            listOf(LanguageRegistry.allLanguages.first())
        }
    }
    val effectiveLayoutId = remember(activeLang.layoutId, settings.latinLayoutVariant) {
        if (activeLang.layoutId == "qwerty" && activeLang.code !in setOf("zh_cn", "yue")) {
            when (settings.latinLayoutVariant) {
                LatinLayoutVariant.DVORAK -> "dvorak"
                LatinLayoutVariant.COLEMAK -> "colemak"
                LatinLayoutVariant.STANDARD -> activeLang.layoutId
            }
        } else {
            activeLang.layoutId
        }
    }
    val alphaLayout = remember(effectiveLayoutId) {
        ScriptLayouts.getLayout(effectiveLayoutId)
    }

    var mode by remember { mutableStateOf(LayoutMode.ALPHA) }
    var activePanel by remember { mutableStateOf(KeyboardPanel.NONE) }
    var shiftState by remember(activeLang.code) {
        mutableStateOf(if (settings.autoCapitalize && alphaLayout.hasShiftCase) ShiftState.ONCE else ShiftState.OFF)
    }
    // Follows the text after every change, so capitals return after ". ", "! " or a new line.
    // Shift pressed by hand stays until the text changes, and caps lock is never touched.
    LaunchedEffect(textVersion, sentenceStart, settings.autoCapitalize, activeLang.code) {
        if (sentenceStart != null && shiftState != ShiftState.LOCKED) {
            shiftState = if (settings.autoCapitalize && alphaLayout.hasShiftCase && sentenceStart) {
                ShiftState.ONCE
            } else {
                ShiftState.OFF
            }
        }
    }
    var activeEmojiCatIdx by remember { mutableIntStateOf(0) }

    val activeLayout = when (mode) {
        LayoutMode.ALPHA -> alphaLayout
        LayoutMode.SYMBOLS_1 -> ScriptLayouts.symbolsLayer1
        LayoutMode.SYMBOLS_2 -> ScriptLayouts.symbolsLayer2
        LayoutMode.EMOJI -> alphaLayout
    }
    val isShifted = mode == LayoutMode.ALPHA && alphaLayout.hasShiftCase && shiftState != ShiftState.OFF
    val personalSet = remember(settings.personalDictionary) { settings.personalDictionary.toSet() }
    val autoResult = remember(
        activeLang.code,
        currentToken,
        previousWord,
        personalSet,
        settings.autoCorrectEnabled,
        settings.predictionsEnabled
    ) {
        AutoCorrectEngine.analyze(
            language = activeLang,
            currentToken = currentToken,
            previousWord = previousWord,
            personalWords = personalSet,
            autoCorrectEnabled = settings.autoCorrectEnabled,
            predictionsEnabled = settings.predictionsEnabled
        )
    }
    val suggestions = autoResult.candidates

    val cycleLanguage: () -> Unit = {
        val idx = enabledLangs.indexOfFirst { it.code == activeLang.code }
        val next = enabledLangs[(idx + 1) % enabledLangs.size]
        hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
        onSwitchLanguage(next.code)
        mode = LayoutMode.ALPHA
    }

    val commitChar: (String) -> Unit = { ch ->
        onCommitText(ch)
        if (shiftState == ShiftState.ONCE) shiftState = ShiftState.OFF
        if (settings.autoCapitalize && (ch == ". " || ch == "!" || ch == "?")) {
            if (alphaLayout.hasShiftCase) shiftState = ShiftState.ONCE
        }
    }

    val deckShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    val spacing = settings.keySpacingDp.dp
    val keyHeight = settings.keyHeightDp.dp
    val keyCorner = settings.keyCornerRadiusDp.dp
    val isLightMode = settings.glassStyle == GlassStyle.SIMPLE_LIGHT
    val isSimpleDark = settings.glassStyle == GlassStyle.SIMPLE_DARK
    val rgbActive = settings.gamingModeEnabled
    val rgbReactiveOnly = rgbActive && settings.rgbEffect == RgbEffect.REACTIVE

    val rgbPhase = if (rgbActive && settings.rgbEffect != RgbEffect.STATIC_NEON) {
        val durationMs = (2800f / settings.rgbSpeed.coerceIn(0.4f, 2.5f)).toInt().coerceIn(850, 7000)
        val infinite = rememberInfiniteTransition(label = "rgb_gaming")
        val animated by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rgb_phase"
        )
        animated
    } else {
        0f
    }

    fun keyRgbColor(posX: Float): Color? = if (rgbActive) {
        rgbColorAt(settings.rgbEffect, rgbPhase, posX, settings.tint)
    } else null

    val deckBorderBrush = when {
        rgbActive -> Brush.horizontalGradient(
            colors = listOf(
                rgbColorAt(settings.rgbEffect, rgbPhase, 0.0f, settings.tint).copy(alpha = 0.88f * settings.rgbGlow),
                rgbColorAt(settings.rgbEffect, rgbPhase, 0.35f, settings.tint).copy(alpha = 0.92f * settings.rgbGlow),
                rgbColorAt(settings.rgbEffect, rgbPhase, 0.70f, settings.tint).copy(alpha = 0.92f * settings.rgbGlow),
                rgbColorAt(settings.rgbEffect, rgbPhase, 1.0f, settings.tint).copy(alpha = 0.88f * settings.rgbGlow)
            )
        )
        isLightMode -> Brush.verticalGradient(
            listOf(Color(0xFFCBD5E1), Color(0xFFB8C4D4))
        )
        isSimpleDark -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.05f))
        )
        settings.glassStyle == GlassStyle.PRISM_IRIDESCENT -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF67E8F9).copy(alpha = 0.65f * settings.borderGlow),
                Color(0xFFC084FC).copy(alpha = 0.55f * settings.borderGlow),
                Color(0xFFFB7185).copy(alpha = 0.55f * settings.borderGlow),
                Color(0xFFFDE68A).copy(alpha = 0.60f * settings.borderGlow)
            )
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (0.48f * settings.borderGlow).coerceIn(0.1f, 0.72f)),
                settings.tint.rimGlow.copy(alpha = (0.24f * settings.borderGlow).coerceIn(0.05f, 0.45f)),
                Color.White.copy(alpha = 0.08f)
            )
        )
    }

    // Always render the keyboard grid LTR for consistent physical layout, while text inputs honor RTL.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val isOneHanded = settings.oneHandedMode != OneHandedMode.FULL
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(bottom = settings.bottomLiftDp.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (settings.oneHandedMode == OneHandedMode.RIGHT) Arrangement.End else Arrangement.Start
        ) {
            if (settings.oneHandedMode == OneHandedMode.RIGHT && onUpdateSettings != null) {
                OneHandedSideRail(
                    settings = settings,
                    onSwap = {
                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                        onUpdateSettings { it.copy(oneHandedMode = OneHandedMode.LEFT) }
                    },
                    onExpand = {
                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                        onUpdateSettings { it.copy(oneHandedMode = OneHandedMode.FULL) }
                    }
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(if (isOneHanded) Modifier.padding(horizontal = 2.dp) else Modifier)
                    .clip(deckShape)
                .border(
                    width = when {
                        rgbActive -> 1.5.dp
                        settings.glassStyle == GlassStyle.BORDERLESS -> 0.5.dp
                        else -> 1.dp
                    },
                    brush = deckBorderBrush,
                    shape = deckShape
                )
        ) {
            if (showInternalBackdrop && !isLightMode && (!isSimpleDark || rgbActive)) {
                // True GPU-accelerated frosted blur behind the clear glass deck.
                GlassBackdropImage(
                    backdrop = settings.backdrop,
                    blurRadiusDp = if (rgbActive) settings.blurRadiusDp.coerceAtLeast(14f) else settings.blurRadiusDp,
                    scrimAlpha = if (rgbActive) 0.16f else 0.14f,
                    modifier = Modifier.matchParentSize()
                )
            }
            // Deck base wash tuned for Simple Light, Simple Dark, RGB Glass Reflection, or Crystal Glass.
            if (rgbActive) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .rgbGlassDeckReflection(
                            leftColor = rgbColorAt(settings.rgbEffect, rgbPhase, 0.12f, settings.tint),
                            centerColor = rgbColorAt(settings.rgbEffect, rgbPhase, 0.50f, settings.tint),
                            rightColor = rgbColorAt(settings.rgbEffect, rgbPhase, 0.88f, settings.tint),
                            rgbGlow = settings.rgbGlow,
                            phase = rgbPhase,
                            isLightSurface = isLightMode
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            when {
                                isLightMode -> Brush.verticalGradient(
                                    listOf(Color(0xFFF1F5F9), Color(0xFFE5ECF4))
                                )
                                isSimpleDark -> Brush.verticalGradient(
                                    listOf(Color(0xFF13151B), Color(0xFF101217))
                                )
                                else -> Brush.verticalGradient(
                                    colors = listOf(
                                        settings.tint.glassWash.copy(alpha = (settings.glassOpacity * 0.70f).coerceIn(0.03f, 0.32f)),
                                        Color(0xFF060A14).copy(alpha = (0.12f + (settings.blurRadiusDp / 32f) * 0.18f).coerceIn(0.10f, 0.36f))
                                    )
                                )
                            }
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                // ─── SMART SUGGESTION & SHORTCUTS TOOLBAR ──────────
                SuggestionToolbar(
                    activeLang = activeLang,
                    suggestions = suggestions,
                    settings = settings,
                    shortcutsOpen = activePanel == KeyboardPanel.SHORTCUTS,
                    themeOpen = activePanel == KeyboardPanel.THEME,
                    emojiActive = mode == LayoutMode.EMOJI && activePanel == KeyboardPanel.NONE,
                    rgbAccent = keyRgbColor(0.5f),
                    onToggleShortcuts = {
                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                        activePanel = if (activePanel == KeyboardPanel.SHORTCUTS) KeyboardPanel.NONE else KeyboardPanel.SHORTCUTS
                    },
                    onPickSuggestion = { text ->
                        hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                        onCommitSuggestion(text)
                    },
                    onOpenTheme = {
                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                        activePanel = if (activePanel == KeyboardPanel.THEME) KeyboardPanel.NONE else KeyboardPanel.THEME
                    },
                    onOpenEmoji = {
                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                        activePanel = KeyboardPanel.NONE
                        mode = if (mode == LayoutMode.EMOJI) LayoutMode.ALPHA else LayoutMode.EMOJI
                    },
                    onOpenLangPicker = {
                        hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
                        activePanel = if (activePanel == KeyboardPanel.LANGUAGES) KeyboardPanel.NONE else KeyboardPanel.LANGUAGES
                    }
                )

                // ─── INLINE QUICK LANGUAGE STRIP ───────────────────
                AnimatedVisibility(
                    visible = activePanel == KeyboardPanel.LANGUAGES,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    QuickLanguageStrip(
                        enabledLangs = enabledLangs,
                        activeLang = activeLang,
                        settings = settings,
                        onSelect = { code ->
                            hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
                            onSwitchLanguage(code)
                            activePanel = KeyboardPanel.NONE
                            mode = LayoutMode.ALPHA
                        },
                        onClose = { activePanel = KeyboardPanel.NONE },
                        onOpenAll = onOpenLanguageManager
                    )
                }

                when {
                    activePanel == KeyboardPanel.SHORTCUTS -> {
                        ShortcutsGridPanel(
                            settings = settings,
                            hapticEngine = hapticEngine,
                            onOpenPanel = { activePanel = it },
                            onOpenSettings = {
                                activePanel = KeyboardPanel.NONE
                                onOpenSettings?.invoke()
                            },
                            onCycleOneHand = {
                                val all = OneHandedMode.entries
                                val next = all[(all.indexOf(settings.oneHandedMode) + 1) % all.size]
                                onUpdateSettings?.invoke { it.copy(oneHandedMode = next) }
                            },
                            onCycleHaptic = {
                                val all = HapticProfile.entries
                                val next = all[(all.indexOf(settings.hapticProfile) + 1) % all.size]
                                onUpdateSettings?.invoke { it.copy(hapticProfile = next) }
                                hapticEngine.perform(KeyFeedbackType.SPACE_ENTER, settings.copy(hapticProfile = next), view)
                            },
                            onToggleAutoCorrect = {
                                onUpdateSettings?.invoke { it.copy(autoCorrectEnabled = !it.autoCorrectEnabled) }
                            },
                            onToggleGamingMode = {
                                val next = !settings.gamingModeEnabled
                                onUpdateSettings?.invoke { it.copy(gamingModeEnabled = next) }
                                hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings.copy(gamingModeEnabled = next), view)
                            },
                            onCycleSimpleTheme = {
                                onUpdateSettings?.invoke { s ->
                                    when (s.glassStyle) {
                                        GlassStyle.SIMPLE_DARK -> s.copy(
                                            glassStyle = GlassStyle.SIMPLE_LIGHT,
                                            backdrop = GlassBackdrop.SIMPLE_SNOW,
                                            tint = GlassTint.COBALT,
                                            blurRadiusDp = 0f,
                                            gamingModeEnabled = false
                                        )
                                        GlassStyle.SIMPLE_LIGHT -> s.copy(
                                            glassStyle = GlassStyle.CRYSTAL,
                                            backdrop = GlassBackdrop.AURORA,
                                            tint = GlassTint.GLACIER,
                                            blurRadiusDp = 20f
                                        )
                                        else -> s.copy(
                                            glassStyle = GlassStyle.SIMPLE_DARK,
                                            backdrop = GlassBackdrop.SIMPLE_CHARCOAL,
                                            tint = GlassTint.TITANIUM,
                                            blurRadiusDp = 0f,
                                            gamingModeEnabled = false
                                        )
                                    }
                                }
                            },
                            onHideKeyboard = onHideKeyboard,
                            onClose = { activePanel = KeyboardPanel.NONE }
                        )
                    }
                    activePanel == KeyboardPanel.RESIZE -> {
                        InlineResizePanel(
                            settings = settings,
                            hapticEngine = hapticEngine,
                            onUpdateSettings = { fn -> onUpdateSettings?.invoke(fn) },
                            onClose = { activePanel = KeyboardPanel.NONE }
                        )
                    }
                    activePanel == KeyboardPanel.THEME -> {
                        InlineThemePanel(
                            settings = settings,
                            hapticEngine = hapticEngine,
                            onUpdateSettings = { fn -> onUpdateSettings?.invoke(fn) },
                            onOpenFullCustomize = {
                                activePanel = KeyboardPanel.NONE
                                onOpenSettings?.invoke()
                            },
                            onClose = { activePanel = KeyboardPanel.NONE }
                        )
                    }
                    activePanel == KeyboardPanel.CLIPBOARD -> {
                        InlineClipboardPanel(
                            settings = settings,
                            hapticEngine = hapticEngine,
                            onPasteText = onCommitText,
                            onClose = { activePanel = KeyboardPanel.NONE }
                        )
                    }
                    activePanel == KeyboardPanel.CURSOR -> {
                        InlineCursorEditPanel(
                            settings = settings,
                            hapticEngine = hapticEngine,
                            onEditAction = { act -> onEditAction?.invoke(act) },
                            onClose = { activePanel = KeyboardPanel.NONE }
                        )
                    }
                    activePanel == KeyboardPanel.NUMPAD -> {
                        InlineNumpadPanel(
                            settings = settings,
                            hapticEngine = hapticEngine,
                            onCommitText = onCommitText,
                            onBackspace = onBackspace,
                            onEnter = onEnter,
                            onClose = { activePanel = KeyboardPanel.NONE }
                        )
                    }
                    activePanel == KeyboardPanel.SNIPPETS -> {
                        InlineSnippetsPanel(
                            settings = settings,
                            hapticEngine = hapticEngine,
                            onInsert = onCommitText,
                            onClose = { activePanel = KeyboardPanel.NONE }
                        )
                    }
                    mode == LayoutMode.EMOJI -> {
                        EmojiGlassPanel(
                            activeCategoryIdx = activeEmojiCatIdx,
                            settings = settings,
                            onSelectCategory = {
                                hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                activeEmojiCatIdx = it
                            },
                            onEmojiClick = { emoji ->
                                hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                onCommitText(emoji)
                            },
                            onBackToAlpha = {
                                hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                mode = LayoutMode.ALPHA
                            },
                            onBackspace = {
                                hapticEngine.perform(KeyFeedbackType.DELETE_TAP, settings, view)
                                onBackspace()
                            }
                        )
                    }
                    else -> {
                    // ─── OPTIONAL NUMBER ROW (script-localized!) ────
                    if (settings.showNumberRow && mode == LayoutMode.ALPHA) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing)
                        ) {
                            activeLayout.numberRow.forEachIndexed { idx, num ->
                                val px = (idx + 0.5f) / activeLayout.numberRow.size.coerceAtLeast(1)
                                GlassCharKey(
                                    label = num,
                                    alternates = activeLayout.alternates[num].orEmpty(),
                                    settings = settings,
                                    height = (keyHeight * 0.78f).coerceAtLeast(36.dp),
                                    cornerRadius = keyCorner,
                                    hapticEngine = hapticEngine,
                                    isSubtle = true,
                                    rgbColor = keyRgbColor(px),
                                    rgbReactiveOnly = rgbReactiveOnly,
                                    modifier = Modifier.weight(1f),
                                    onTap = { commitChar(it) }
                                )
                            }
                        }
                    }

                    // ─── ROW 1 ───────────────────────────────────────
                    val row1 = if (isShifted) activeLayout.row1Shifted else activeLayout.row1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        row1.forEachIndexed { idx, ch ->
                            val baseCh = activeLayout.row1.getOrElse(idx) { ch }
                            val alts = activeLayout.alternates[baseCh].orEmpty()
                            val px = (idx + 0.5f) / row1.size.coerceAtLeast(1)
                            GlassCharKey(
                                label = ch,
                                alternates = if (isShifted) alts.map { it.uppercase() } else alts,
                                settings = settings,
                                height = keyHeight,
                                cornerRadius = keyCorner,
                                hapticEngine = hapticEngine,
                                rgbColor = keyRgbColor(px),
                                rgbReactiveOnly = rgbReactiveOnly,
                                modifier = Modifier.weight(1f),
                                onTap = { commitChar(it) }
                            )
                        }
                    }

                    // ─── ROW 2 ───────────────────────────────────────
                    val row2 = if (isShifted) activeLayout.row2Shifted else activeLayout.row2
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (row2.size <= 9) 14.dp else 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        row2.forEachIndexed { idx, ch ->
                            val baseCh = activeLayout.row2.getOrElse(idx) { ch }
                            val alts = activeLayout.alternates[baseCh].orEmpty()
                            val px = (idx + 0.5f) / row2.size.coerceAtLeast(1)
                            GlassCharKey(
                                label = ch,
                                alternates = if (isShifted) alts.map { it.uppercase() } else alts,
                                settings = settings,
                                height = keyHeight,
                                cornerRadius = keyCorner,
                                hapticEngine = hapticEngine,
                                rgbColor = keyRgbColor(px),
                                rgbReactiveOnly = rgbReactiveOnly,
                                modifier = Modifier.weight(1f),
                                onTap = { commitChar(it) }
                            )
                        }
                    }

                    // ─── ROW 3 (Shift / Row 3 / Backspace) ───────────
                    val row3 = if (isShifted) activeLayout.row3Shifted else activeLayout.row3
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        when (mode) {
                            LayoutMode.ALPHA -> {
                                if (alphaLayout.hasShiftCase) {
                                    GlassActionKey(
                                        icon = if (shiftState == ShiftState.LOCKED) Icons.Default.KeyboardCapslock else Icons.Default.KeyboardArrowUp,
                                        contentDescription = stringResource(R.string.cd_shift),
                                        settings = settings,
                                        height = keyHeight,
                                        cornerRadius = keyCorner,
                                        isAccent = shiftState != ShiftState.OFF,
                                        rgbColor = keyRgbColor(0.05f),
                                        rgbReactiveOnly = rgbReactiveOnly,
                                        modifier = Modifier
                                            .weight(1.38f)
                                            .testTag("key_shift"),
                                        onClick = {
                                            hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                            shiftState = when (shiftState) {
                                                ShiftState.OFF -> ShiftState.ONCE
                                                ShiftState.ONCE -> ShiftState.LOCKED
                                                ShiftState.LOCKED -> ShiftState.OFF
                                            }
                                        }
                                    )
                                }
                            }
                            LayoutMode.SYMBOLS_1 -> {
                                GlassTextActionKey(
                                    text = "=\\<",
                                    settings = settings,
                                    height = keyHeight,
                                    cornerRadius = keyCorner,
                                    rgbColor = keyRgbColor(0.05f),
                                    rgbReactiveOnly = rgbReactiveOnly,
                                    modifier = Modifier.weight(1.4f),
                                    onClick = {
                                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                        mode = LayoutMode.SYMBOLS_2
                                    }
                                )
                            }
                            LayoutMode.SYMBOLS_2 -> {
                                GlassTextActionKey(
                                    text = "?123",
                                    settings = settings,
                                    height = keyHeight,
                                    cornerRadius = keyCorner,
                                    rgbColor = keyRgbColor(0.05f),
                                    rgbReactiveOnly = rgbReactiveOnly,
                                    modifier = Modifier.weight(1.4f),
                                    onClick = {
                                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                        mode = LayoutMode.SYMBOLS_1
                                    }
                                )
                            }
                            LayoutMode.EMOJI -> Unit
                        }

                        row3.forEachIndexed { idx, ch ->
                            val baseCh = activeLayout.row3.getOrElse(idx) { ch }
                            val alts = activeLayout.alternates[baseCh].orEmpty()
                            val px = 0.14f + (idx + 0.5f) / row3.size.coerceAtLeast(1) * 0.72f
                            GlassCharKey(
                                label = ch,
                                alternates = if (isShifted) alts.map { it.uppercase() } else alts,
                                settings = settings,
                                height = keyHeight,
                                cornerRadius = keyCorner,
                                hapticEngine = hapticEngine,
                                rgbColor = keyRgbColor(px),
                                rgbReactiveOnly = rgbReactiveOnly,
                                modifier = Modifier.weight(1f),
                                onTap = { commitChar(it) }
                            )
                        }

                        GlassBackspaceKey(
                            settings = settings,
                            height = keyHeight,
                            cornerRadius = keyCorner,
                            hapticEngine = hapticEngine,
                            rgbColor = keyRgbColor(0.95f),
                            rgbReactiveOnly = rgbReactiveOnly,
                            modifier = Modifier
                                .weight(1.38f)
                                .testTag("key_backspace"),
                            onBackspace = onBackspace
                        )
                    }

                    // ─── ROW 4 (Symbols / Globe / Space / Period / Enter)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        GlassTextActionKey(
                            text = if (mode == LayoutMode.ALPHA) "?123" else activeLang.shortBadge,
                            settings = settings,
                            height = keyHeight,
                            cornerRadius = keyCorner,
                            rgbColor = keyRgbColor(0.06f),
                            rgbReactiveOnly = rgbReactiveOnly,
                            modifier = Modifier
                                .weight(1.25f)
                                .testTag("key_symbols_toggle"),
                            onClick = {
                                hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                                mode = if (mode == LayoutMode.ALPHA) LayoutMode.SYMBOLS_1 else LayoutMode.ALPHA
                            }
                        )

                        GlassActionKey(
                            icon = Icons.Default.Language,
                            contentDescription = stringResource(R.string.cd_switch_language),
                            settings = settings,
                            height = keyHeight,
                            cornerRadius = keyCorner,
                            rgbColor = keyRgbColor(0.20f),
                            rgbReactiveOnly = rgbReactiveOnly,
                            modifier = Modifier
                                .weight(1.0f)
                                .testTag("key_globe"),
                            onClick = cycleLanguage
                        )

                        GlassSpacebarKey(
                            label = activeLang.spaceLabel,
                            settings = settings,
                            height = keyHeight,
                            cornerRadius = keyCorner,
                            hapticEngine = hapticEngine,
                            rgbColor = keyRgbColor(0.50f),
                            rgbReactiveOnly = rgbReactiveOnly,
                            modifier = Modifier
                                .weight(3.8f)
                                .testTag("key_space"),
                            onTap = { commitChar(" ") },
                            onSwipeDirection = { dir ->
                                if (settings.spaceSwipeLangSwitch && enabledLangs.size > 1) {
                                    val idx = enabledLangs.indexOfFirst { it.code == activeLang.code }
                                    val nextIdx = (idx + dir + enabledLangs.size) % enabledLangs.size
                                    hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
                                    onSwitchLanguage(enabledLangs[nextIdx].code)
                                    mode = LayoutMode.ALPHA
                                }
                            }
                        )

                        GlassCharKey(
                            label = if (activeLang.isRtl) "،" else ".",
                            alternates = listOf(",", "!", "?", "…", "।", "。", "؟", "-"),
                            settings = settings,
                            height = keyHeight,
                            cornerRadius = keyCorner,
                            hapticEngine = hapticEngine,
                            rgbColor = keyRgbColor(0.80f),
                            rgbReactiveOnly = rgbReactiveOnly,
                            modifier = Modifier.weight(0.95f),
                            onTap = { commitChar(it) }
                        )

                        GlassActionKey(
                            icon = Icons.AutoMirrored.Filled.KeyboardReturn,
                            contentDescription = stringResource(R.string.cd_enter),
                            settings = settings,
                            height = keyHeight,
                            cornerRadius = keyCorner,
                            isAccent = true,
                            rgbColor = keyRgbColor(0.96f),
                            rgbReactiveOnly = rgbReactiveOnly,
                            modifier = Modifier
                                .weight(1.38f)
                                .testTag("key_enter"),
                            onClick = {
                                hapticEngine.perform(KeyFeedbackType.SPACE_ENTER, settings, view)
                                onEnter()
                                if (sentenceStart == null && settings.autoCapitalize && alphaLayout.hasShiftCase) {
                                    shiftState = ShiftState.ONCE
                                }
                            }
                        )
                    }
                }
            }
            }
            }
            if (settings.oneHandedMode == OneHandedMode.LEFT && onUpdateSettings != null) {
                OneHandedSideRail(
                    settings = settings,
                    onSwap = {
                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                        onUpdateSettings { it.copy(oneHandedMode = OneHandedMode.RIGHT) }
                    },
                    onExpand = {
                        hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                        onUpdateSettings { it.copy(oneHandedMode = OneHandedMode.FULL) }
                    }
                )
            }
        }
    }
}

@Composable
private fun OneHandedSideRail(
    settings: KeyboardSettings,
    onSwap: () -> Unit,
    onExpand: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(44.dp)
            .padding(horizontal = 3.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(0.8.dp, settings.tint.rimGlow.copy(alpha = 0.5f), CircleShape)
                .clickable(onClick = onExpand),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.OpenInFull, contentDescription = "Expand keyboard", tint = CrystalWhite, modifier = Modifier.size(18.dp))
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(0.8.dp, settings.tint.rimGlow.copy(alpha = 0.5f), CircleShape)
                .clickable(onClick = onSwap),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.SwapHoriz, contentDescription = "Switch side", tint = settings.tint.accent, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SuggestionToolbar(
    activeLang: LanguageDef,
    suggestions: List<SuggestionCandidate>,
    settings: KeyboardSettings,
    shortcutsOpen: Boolean,
    themeOpen: Boolean,
    emojiActive: Boolean,
    rgbAccent: Color? = null,
    onToggleShortcuts: () -> Unit,
    onPickSuggestion: (String) -> Unit,
    onOpenTheme: () -> Unit,
    onOpenEmoji: () -> Unit,
    onOpenLangPicker: () -> Unit
) {
    val isLight = settings.glassStyle == GlassStyle.SIMPLE_LIGHT
    val ink = keyboardKeyTextColor(settings.glassStyle)
    val accent = rgbAccent ?: settings.tint.accent
    val pillBg = if (isLight) Color(0xFF0F172A).copy(alpha = 0.06f) else Color.White.copy(alpha = 0.09f)
    val pillBorder = if (isLight) Color(0xFFCBD5E1) else Color.White.copy(alpha = 0.14f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Shortcuts / Tools Grid button
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (shortcutsOpen) accent.copy(alpha = 0.28f) else pillBg)
                .border(0.8.dp, if (shortcutsOpen) accent else pillBorder, RoundedCornerShape(12.dp))
                .clickable(onClick = onToggleShortcuts)
                .padding(horizontal = 8.dp, vertical = 7.dp)
                .semantics { contentDescription = "Keyboard shortcuts" }
                .testTag("toolbar_shortcuts_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.GridView,
                contentDescription = null,
                tint = if (shortcutsOpen) accent else ink.copy(alpha = 0.90f),
                modifier = Modifier.size(18.dp)
            )
        }

        // Active language pill button
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(0.8.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenLangPicker)
                .padding(horizontal = 9.dp, vertical = 6.dp)
                .testTag("toolbar_lang_pill"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = activeLang.shortBadge,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }

        // Glowing RGB live badge when Gaming Mode is active
        if (settings.gamingModeEnabled) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.22f))
                    .border(1.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenTheme)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("toolbar_rgb_badge"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "RGB",
                    fontSize = 10.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Scrollable smart suggestions, next-word predictions & auto-correct candidate
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            suggestions.forEach { item ->
                val isAuto = item.isAutoCorrect
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isAuto) accent.copy(alpha = 0.22f)
                            else if (isLight) Color.White.copy(alpha = 0.80f)
                            else Color.White.copy(alpha = 0.08f)
                        )
                        .then(
                            if (isAuto) {
                                Modifier.border(
                                    0.9.dp,
                                    accent.copy(alpha = 0.78f),
                                    RoundedCornerShape(10.dp)
                                )
                            } else Modifier
                        )
                        .clickable { onPickSuggestion(item.text) }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isAuto) accent else ink,
                        fontWeight = if (isAuto) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Quick Theme shortcut button
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (themeOpen) accent.copy(alpha = 0.28f) else pillBg)
                .clickable(onClick = onOpenTheme)
                .padding(horizontal = 8.dp, vertical = 7.dp)
                .semantics { contentDescription = "Quick themes" }
                .testTag("toolbar_theme_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = null,
                tint = if (themeOpen) accent else ink.copy(alpha = 0.85f),
                modifier = Modifier.size(17.dp)
            )
        }

        // Emoji button
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (emojiActive) accent.copy(alpha = 0.28f) else pillBg)
                .clickable(onClick = onOpenEmoji)
                .padding(horizontal = 8.dp, vertical = 7.dp)
                .semantics { contentDescription = "Emoji" }
                .testTag("toolbar_emoji_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEmotions,
                contentDescription = null,
                tint = if (emojiActive) accent else ink.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun QuickLanguageStrip(
    enabledLangs: List<LanguageDef>,
    activeLang: LanguageDef,
    settings: KeyboardSettings,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
    onOpenAll: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianDeep.copy(alpha = 0.55f))
            .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            enabledLangs.forEach { lang ->
                val selected = lang.code == activeLang.code
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) settings.tint.accent.copy(alpha = 0.28f)
                            else Color.White.copy(alpha = 0.08f)
                        )
                        .border(
                            0.8.dp,
                            if (selected) settings.tint.accent else Color.White.copy(alpha = 0.12f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelect(lang.code) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = lang.nativeName,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selected) settings.tint.accent else CrystalWhite,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
            if (onOpenAll != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable {
                            onClose()
                            onOpenAll()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "+ All ${LanguageRegistry.totalCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = settings.tint.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
                .clickable(onClick = onClose)
                .semantics { contentDescription = "Close language picker" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                tint = CrystalWhite,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun GlassCharKey(
    label: String,
    alternates: List<String>,
    settings: KeyboardSettings,
    height: Dp,
    cornerRadius: Dp,
    hapticEngine: HapticEngine,
    modifier: Modifier = Modifier,
    isSubtle: Boolean = false,
    rgbColor: Color? = null,
    rgbReactiveOnly: Boolean = false,
    onTap: (String) -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val currentLabel by rememberUpdatedState(label)
    val currentAlts by rememberUpdatedState(alternates)
    val currentSettings by rememberUpdatedState(settings)
    val currentOnTap by rememberUpdatedState(onTap)

    var pressed by remember { mutableStateOf(false) }
    var showAltPopup by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.65f),
        label = "key_scale"
    )
    val ink = keyboardKeyTextColor(settings.glassStyle)
    val labelColor = when {
        rgbColor != null && (!rgbReactiveOnly || pressed) -> rgbLegendColor(
            rgbColor = rgbColor,
            pressed = pressed,
            isLightSurface = settings.glassStyle == GlassStyle.SIMPLE_LIGHT
        )
        isSubtle -> ink.copy(alpha = 0.84f)
        else -> ink
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clearGlassKeySurface(
                    tint = settings.tint,
                    opacity = if (isSubtle) settings.glassOpacity * 0.72f else settings.glassOpacity,
                    borderGlow = settings.borderGlow,
                    cornerRadius = cornerRadius,
                    pressed = pressed,
                    glassStyle = settings.glassStyle,
                    rgbColor = rgbColor,
                    rgbGlow = settings.rgbGlow,
                    rgbReactiveOnly = rgbReactiveOnly
                )
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        pressed = true
                        hapticEngine.perform(KeyFeedbackType.KEY_TAP, currentSettings, view)

                        var longPressTriggered = false
                        val job = scope.launch {
                            delay(340L)
                            if (currentAlts.isNotEmpty()) {
                                longPressTriggered = true
                                showAltPopup = true
                                hapticEngine.perform(KeyFeedbackType.LONG_PRESS, currentSettings, view)
                            }
                        }
                        val up = waitForUpOrCancellation()
                        job.cancel()
                        pressed = false
                        if (!longPressTriggered && up != null) {
                            currentOnTap(currentLabel)
                        }
                    }
                }
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center
        ) {
            if (alternates.isNotEmpty() && !isSubtle) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 5.dp)
                        .size(3.dp)
                        .clip(CircleShape)
                        .background((rgbColor ?: settings.tint.rimGlow).copy(alpha = 0.65f))
                )
            }
            Text(
                text = label,
                fontFamily = if (isSubtle) JetBrainsMonoFontFamily else InterFontFamily,
                fontSize = if (isSubtle) 13.sp else if (label.length > 1) 14.sp else 19.sp,
                fontWeight = if (isSubtle) FontWeight.Medium else FontWeight.Medium,
                color = labelColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }

        // Floating glass preview lens while pressed
        if (pressed && settings.showKeyPopup && !showAltPopup) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -148),
                properties = PopupProperties(focusable = false, clippingEnabled = false)
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 52.dp)
                        .height(56.dp)
                        .shadow(14.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianDeep.copy(alpha = 0.78f))
                        .border(
                            1.2.dp,
                            (rgbColor ?: settings.tint.rimGlow).copy(alpha = 0.90f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (rgbColor != null) rgbLegendColor(rgbColor, pressed = true) else CrystalWhite
                    )
                }
            }
        }

        // Long-press alternate accent/script popup
        if (showAltPopup && alternates.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -156),
                onDismissRequest = { showAltPopup = false },
                properties = PopupProperties(focusable = true, clippingEnabled = false)
            ) {
                Row(
                    modifier = Modifier
                        .shadow(18.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(ObsidianDeep.copy(alpha = 0.90f))
                        .border(1.dp, settings.tint.rimGlow.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    alternates.forEach { alt ->
                        Box(
                            modifier = Modifier
                                .widthIn(min = 40.dp)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable {
                                    hapticEngine.perform(KeyFeedbackType.KEY_TAP, currentSettings, view)
                                    currentOnTap(alt)
                                    showAltPopup = false
                                }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = alt,
                                fontSize = 20.sp,
                                color = CrystalWhite,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassActionKey(
    icon: ImageVector,
    contentDescription: String,
    settings: KeyboardSettings,
    height: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false,
    rgbColor: Color? = null,
    rgbReactiveOnly: Boolean = false,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "action_scale"
    )
    val currentClick by rememberUpdatedState(onClick)
    val ink = if (rgbColor != null && (!rgbReactiveOnly || pressed || isAccent)) {
        rgbLegendColor(
            rgbColor = rgbColor,
            pressed = pressed,
            isLightSurface = settings.glassStyle == GlassStyle.SIMPLE_LIGHT
        )
    } else {
        keyboardKeyTextColor(settings.glassStyle)
    }
    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clearGlassKeySurface(
                tint = settings.tint,
                opacity = settings.glassOpacity,
                borderGlow = settings.borderGlow,
                cornerRadius = cornerRadius,
                pressed = pressed,
                glassStyle = settings.glassStyle,
                isAccent = isAccent,
                isModifier = !isAccent,
                rgbColor = rgbColor,
                rgbGlow = settings.rgbGlow,
                rgbReactiveOnly = rgbReactiveOnly
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    val up = waitForUpOrCancellation()
                    pressed = false
                    if (up != null) currentClick()
                }
            }
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isAccent) ink else ink.copy(alpha = 0.92f),
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun GlassBackspaceKey(
    settings: KeyboardSettings,
    height: Dp,
    cornerRadius: Dp,
    hapticEngine: HapticEngine,
    modifier: Modifier = Modifier,
    rgbColor: Color? = null,
    rgbReactiveOnly: Boolean = false,
    onBackspace: () -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val currentOnBackspace by rememberUpdatedState(onBackspace)
    val currentSettings by rememberUpdatedState(settings)
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "bksp_scale"
    )
    val cd = stringResource(R.string.cd_backspace)
    val ink = if (rgbColor != null && (!rgbReactiveOnly || pressed)) {
        rgbLegendColor(
            rgbColor = rgbColor,
            pressed = pressed,
            isLightSurface = settings.glassStyle == GlassStyle.SIMPLE_LIGHT
        )
    } else {
        keyboardKeyTextColor(settings.glassStyle)
    }

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clearGlassKeySurface(
                tint = settings.tint,
                opacity = settings.glassOpacity,
                borderGlow = settings.borderGlow,
                cornerRadius = cornerRadius,
                pressed = pressed,
                glassStyle = settings.glassStyle,
                isModifier = true,
                rgbColor = rgbColor,
                rgbGlow = settings.rgbGlow,
                rgbReactiveOnly = rgbReactiveOnly
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    hapticEngine.perform(KeyFeedbackType.DELETE_TAP, currentSettings, view)
                    currentOnBackspace()
                    val repeatJob = scope.launch {
                        delay(380L)
                        while (pressed) {
                            hapticEngine.perform(KeyFeedbackType.DELETE_TAP, currentSettings, view)
                            currentOnBackspace()
                            delay(65L)
                        }
                    }
                    waitForUpOrCancellation()
                    pressed = false
                    repeatJob.cancel()
                }
            }
            .semantics { contentDescription = cd },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = null,
            tint = ink.copy(alpha = 0.92f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun GlassTextActionKey(
    text: String,
    settings: KeyboardSettings,
    height: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    rgbColor: Color? = null,
    rgbReactiveOnly: Boolean = false,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "txt_action_scale"
    )
    val currentClick by rememberUpdatedState(onClick)
    val ink = if (rgbColor != null && (!rgbReactiveOnly || pressed)) {
        rgbLegendColor(
            rgbColor = rgbColor,
            pressed = pressed,
            isLightSurface = settings.glassStyle == GlassStyle.SIMPLE_LIGHT
        )
    } else {
        keyboardKeyTextColor(settings.glassStyle)
    }
    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clearGlassKeySurface(
                tint = settings.tint,
                opacity = settings.glassOpacity,
                borderGlow = settings.borderGlow,
                cornerRadius = cornerRadius,
                pressed = pressed,
                glassStyle = settings.glassStyle,
                isModifier = true,
                rgbColor = rgbColor,
                rgbGlow = settings.rgbGlow,
                rgbReactiveOnly = rgbReactiveOnly
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    val up = waitForUpOrCancellation()
                    pressed = false
                    if (up != null) currentClick()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontSize = 13.sp,
            color = ink.copy(alpha = 0.92f),
            maxLines = 1
        )
    }
}

@Composable
private fun GlassSpacebarKey(
    label: String,
    settings: KeyboardSettings,
    height: Dp,
    cornerRadius: Dp,
    hapticEngine: HapticEngine,
    modifier: Modifier = Modifier,
    rgbColor: Color? = null,
    rgbReactiveOnly: Boolean = false,
    onTap: () -> Unit,
    onSwipeDirection: (Int) -> Unit
) {
    val view = LocalView.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "space_scale"
    )
    val currentTap by rememberUpdatedState(onTap)
    val currentSwipe by rememberUpdatedState(onSwipeDirection)
    val currentSettings by rememberUpdatedState(settings)
    val ink = if (rgbColor != null && (!rgbReactiveOnly || pressed)) {
        rgbLegendColor(
            rgbColor = rgbColor,
            pressed = pressed,
            isLightSurface = settings.glassStyle == GlassStyle.SIMPLE_LIGHT
        )
    } else {
        keyboardKeyTextColor(settings.glassStyle)
    }

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clearGlassKeySurface(
                tint = settings.tint,
                opacity = (settings.glassOpacity * 1.12f).coerceIn(0.05f, 0.56f),
                borderGlow = settings.borderGlow,
                cornerRadius = cornerRadius,
                pressed = pressed,
                glassStyle = settings.glassStyle,
                rgbColor = rgbColor,
                rgbGlow = settings.rgbGlow,
                rgbReactiveOnly = rgbReactiveOnly
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    var totalDx = 0f
                    var lastX = down.position.x
                    var cancelled = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) break
                        totalDx += change.position.x - lastX
                        lastX = change.position.x
                        if (change.isConsumed) {
                            cancelled = true
                        }
                    }
                    pressed = false
                    if (!cancelled) {
                        if (abs(totalDx) > 58f) {
                            currentSwipe(if (totalDx > 0f) 1 else -1)
                        } else {
                            hapticEngine.perform(KeyFeedbackType.SPACE_ENTER, currentSettings, view)
                            currentTap()
                        }
                    }
                }
            }
            .semantics { contentDescription = "Space, $label" },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "‹",
                fontSize = 12.sp,
                color = ink.copy(alpha = 0.52f)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = ink.copy(alpha = 0.80f),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "›",
                fontSize = 12.sp,
                color = ink.copy(alpha = 0.52f)
            )
        }
    }
}

@Composable
private fun EmojiGlassPanel(
    activeCategoryIdx: Int,
    settings: KeyboardSettings,
    onSelectCategory: (Int) -> Unit,
    onEmojiClick: (String) -> Unit,
    onBackToAlpha: () -> Unit,
    onBackspace: () -> Unit
) {
    val cat = EmojiData.categories[activeCategoryIdx.coerceIn(0, EmojiData.categories.lastIndex)]
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((settings.keyHeightDp * 4.35f).dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 44.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(cat.emojis) { emoji ->
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .clickable { onEmojiClick(emoji) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 23.sp)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassTextActionKey(
                text = "ABC",
                settings = settings,
                height = 42.dp,
                cornerRadius = 12.dp,
                modifier = Modifier.width(64.dp),
                onClick = onBackToAlpha
            )
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
            ) {
                EmojiData.categories.forEachIndexed { idx, category ->
                    val selected = idx == activeCategoryIdx
                    Box(
                        modifier = Modifier
                            .height(42.dp)
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) settings.tint.accent.copy(alpha = 0.25f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .clickable { onSelectCategory(idx) }
                            .semantics { contentDescription = category.label },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = category.icon, fontSize = 18.sp)
                    }
                }
            }
            GlassActionKey(
                icon = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                settings = settings,
                height = 42.dp,
                cornerRadius = 12.dp,
                modifier = Modifier.width(56.dp),
                onClick = onBackspace
            )
        }
    }
}
