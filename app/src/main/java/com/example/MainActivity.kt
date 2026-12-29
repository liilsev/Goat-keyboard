package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AccountSync
import com.example.data.HapticProfile
import com.example.data.KeyboardSettings
import com.example.haptics.KeyFeedbackType
import com.example.keyboard.ui.GlassBackdropImage
import com.example.ui.KeyboardStudioViewModel
import com.example.ui.StudioTab
import com.example.ui.screens.GlassTuningScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguagesScreen
import com.example.ui.screens.StudioPlaygroundScreen
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.FrostSecondary
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                GoatKeyboardApp()
            }
        }
        openedForVoice(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openedForVoice(intent)
    }

    private fun openedForVoice(intent: Intent?) {
        if (intent?.getBooleanExtra(SET_UP_VOICE, false) != true) return
        intent.removeExtra(SET_UP_VOICE)
        voiceRequested.value = true
    }

    companion object {
        const val SET_UP_VOICE = "set_up_voice"

        /** Set when the keyboard sends the user here; the home screen then scrolls to voice typing. */
        val voiceRequested = mutableStateOf(false)
    }
}

@Composable
private fun GoatKeyboardApp(
    vm: KeyboardStudioViewModel = viewModel()
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    LaunchedEffect(MainActivity.voiceRequested.value) {
        if (MainActivity.voiceRequested.value) vm.selectTab(StudioTab.HOME)
    }
    val playgroundText by vm.playgroundText.collectAsStateWithLifecycle()
    val currentToken by vm.currentToken.collectAsStateWithLifecycle()
    val previousWord by vm.previousWord.collectAsStateWithLifecycle()
    val lastAutoCorrection by vm.lastAutoCorrection.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val scriptFilter by vm.selectedScriptFilter.collectAsStateWithLifecycle()
    val imeStatus by vm.imeStatus.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val account = androidx.compose.runtime.remember { AccountSync(context.applicationContext) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    // Refresh IME activation status whenever returning from Android Keyboard Settings.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshImeStatus()
            }
            // Links on opening the app, and backs up changes on leaving it.
            if (event == Lifecycle.Event.ON_RESUME || event == Lifecycle.Event.ON_STOP) {
                scope.launch { account.sync() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (selectedTab != StudioTab.HOME) {
        BackHandler {
            vm.selectTab(StudioTab.HOME)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Home has its own plain background; the other screens keep the wallpaper.
        if (selectedTab != StudioTab.HOME) {
            GlassBackdropImage(
                backdrop = if (settings.backdrop == com.example.data.GlassBackdrop.SIMPLE_SNOW) {
                    com.example.data.GlassBackdrop.PURE_CLEAR
                } else {
                    settings.backdrop
                },
                blurRadiusDp = if (selectedTab == StudioTab.STUDIO) 0f else 18f,
                scrimAlpha = if (selectedTab == StudioTab.STUDIO) 0.16f else 0.42f,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF121828), Color(0xFF07090F))))
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                GlassBottomNavBar(
                    selectedTab = selectedTab,
                    settings = settings,
                    onSelectTab = { tab ->
                        vm.hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                        vm.selectTab(tab)
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                ) {
                    when (selectedTab) {
                        StudioTab.HOME -> HomeScreen(
                            settings = settings,
                            imeStatus = imeStatus,
                            account = account,
                            onUpdateSettings = vm::updateSettingsTransform,
                            onOpenThemes = { vm.selectTab(StudioTab.GLASS) }
                        )

                        StudioTab.STUDIO -> StudioPlaygroundScreen(
                            settings = settings,
                            playgroundText = playgroundText,
                            currentToken = currentToken,
                            imeStatus = imeStatus,
                            hapticEngine = vm.hapticEngine,
                            onCommitText = vm::commitText,
                            onCommitSuggestion = vm::commitSuggestion,
                            onBackspace = vm::backspace,
                            onEnter = vm::enter,
                            onClearText = vm::clearPlayground,
                            onSamplePhrase = vm::setSamplePhraseForActiveLanguage,
                            onSwitchLanguage = vm::setActiveLanguage,
                            onCycleBackdrop = vm::cycleBackdrop,
                            onCycleHaptic = {
                                val all = HapticProfile.entries
                                val next = all[(all.indexOf(settings.hapticProfile) + 1) % all.size]
                                vm.setHapticProfile(next)
                                vm.hapticEngine.perform(
                                    KeyFeedbackType.SPACE_ENTER,
                                    settings.copy(hapticProfile = next),
                                    view
                                )
                            },
                            onOpenGlassTab = { vm.selectTab(StudioTab.GLASS) },
                            onOpenLanguagesTab = { vm.selectTab(StudioTab.LANGUAGES) },
                            previousWord = previousWord,
                            onSwipeWord = vm::swipeWord,
                            lastAutoCorrection = lastAutoCorrection,
                            onUpdateSettings = vm::updateSettingsTransform,
                            onEditAction = { action ->
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                when (action) {
                                    "copy" -> {
                                        cm?.setPrimaryClip(ClipData.newPlainText("Goat Keyboard", playgroundText))
                                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                    }
                                    "cut" -> {
                                        cm?.setPrimaryClip(ClipData.newPlainText("Goat Keyboard", playgroundText))
                                        vm.clearPlayground()
                                        Toast.makeText(context, "Cut", Toast.LENGTH_SHORT).show()
                                    }
                                    "paste" -> {
                                        val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                                        vm.performPlaygroundEdit("paste", clip)
                                    }
                                    "select_all" -> Toast.makeText(context, "Selected ${playgroundText.length} chars", Toast.LENGTH_SHORT).show()
                                    else -> vm.performPlaygroundEdit(action, null)
                                }
                            }
                        )

                        StudioTab.GLASS -> GlassTuningScreen(
                            settings = settings,
                            hapticEngine = vm.hapticEngine,
                            onApplyPreset = vm::applyPreset,
                            onSetBackdrop = vm::setBackdrop,
                            onSetTint = vm::setTint,
                            onSetGlassStyle = vm::setGlassStyle,
                            onSetOpacity = vm::setGlassOpacity,
                            onSetBlur = vm::setBlurRadius,
                            onSetBorderGlow = vm::setBorderGlow,
                            onSetCornerRadius = vm::setKeyCornerRadius,
                            onSetKeyHeight = vm::setKeyHeight,
                            onSetKeySpacing = vm::setKeySpacing,
                            onSetHapticProfile = vm::setHapticProfile,
                            onSetHapticStrength = vm::setHapticStrength,
                            onSetSound = vm::setSoundEnabled,
                            onSetGamingMode = vm::setGamingMode,
                            onSetRgbEffect = vm::setRgbEffect,
                            onSetRgbSpeed = vm::setRgbSpeed,
                            onSetRgbGlow = vm::setRgbGlow,
                            onSetMechanicalSound = vm::setMechanicalSound,
                            onSetNumberRow = vm::setShowNumberRow,
                            onSetKeyPopup = vm::setShowKeyPopup,
                            onSetAutoCap = vm::setAutoCapitalize,
                            onSetAutoCorrect = vm::setAutoCorrectEnabled,
                            onSetPredictions = vm::setPredictionsEnabled,
                            onSetDoubleSpacePeriod = vm::setDoubleSpacePeriod,
                            onSetSpaceSwipe = vm::setSpaceSwipeLangSwitch,
                            onSetLatinVariant = vm::setLatinLayoutVariant,
                            onAddPersonalWord = vm::addPersonalWord,
                            onRemovePersonalWord = vm::removePersonalWord
                        )

                        StudioTab.LANGUAGES -> LanguagesScreen(
                            settings = settings,
                            searchQuery = searchQuery,
                            scriptFilter = scriptFilter,
                            imeStatus = imeStatus,
                            hapticEngine = vm.hapticEngine,
                            onSearchChange = vm::onSearchQueryChange,
                            onSelectScriptFilter = vm::onSelectScriptFilter,
                            onToggleLanguage = vm::toggleLanguage,
                            onActivateLanguage = { code ->
                                vm.setActiveLanguage(code)
                                vm.selectTab(StudioTab.STUDIO)
                            },
                            onEnableAllInScript = vm::enableAllInScript
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassBottomNavBar(
    selectedTab: StudioTab,
    settings: KeyboardSettings,
    onSelectTab: (StudioTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF10192D).copy(alpha = 0.72f),
                            Color(0xFF060A14).copy(alpha = 0.84f)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.32f),
                            settings.tint.rimGlow.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavPillItem(
                label = "Home",
                icon = if (selectedTab == StudioTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                selected = selectedTab == StudioTab.HOME,
                accent = settings.tint.accent,
                testTag = "nav_home",
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(StudioTab.HOME) }
            )
            NavPillItem(
                label = stringResource(R.string.studio_tab_playground),
                icon = if (selectedTab == StudioTab.STUDIO) Icons.Filled.Keyboard else Icons.Outlined.Keyboard,
                selected = selectedTab == StudioTab.STUDIO,
                accent = settings.tint.accent,
                testTag = "nav_studio",
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(StudioTab.STUDIO) }
            )
            NavPillItem(
                label = stringResource(R.string.studio_tab_glass),
                icon = if (selectedTab == StudioTab.GLASS) Icons.Filled.Palette else Icons.Outlined.Palette,
                selected = selectedTab == StudioTab.GLASS,
                accent = settings.tint.accent,
                testTag = "nav_glass",
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(StudioTab.GLASS) }
            )
            NavPillItem(
                label = stringResource(R.string.studio_tab_languages),
                icon = if (selectedTab == StudioTab.LANGUAGES) Icons.Filled.Language else Icons.Outlined.Language,
                selected = selectedTab == StudioTab.LANGUAGES,
                accent = settings.tint.accent,
                testTag = "nav_languages",
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(StudioTab.LANGUAGES) }
            )
        }
    }
}

@Composable
private fun NavPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) accent.copy(alpha = 0.20f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) accent else FrostSecondary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) CrystalWhite else FrostSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

// Goat Keyboard CI build trigger.
