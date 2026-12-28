package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import com.example.data.AccountProfile
import com.example.data.AccountState
import com.example.data.AccountStatus
import com.example.data.AccountSync
import com.example.data.GlassStyle
import com.example.data.KeyboardSettings
import com.example.data.RgbEffect
import com.example.haptics.HapticEngine
import com.example.ime.ImeActivationState
import com.example.keyboard.ui.GoatGlassKeyboard
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream

/** Draws the keyboard and the home screen and prints them into the build log for review. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h860dp-mdpi")
class ScreenshotTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun print(name: String) {
        // Drawn straight from the view: captureToImage waits for frames Robolectric never sends.
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val bytes = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        Base64.encodeToString(bytes, Base64.NO_WRAP).chunked(4000).forEach { println("SHOT $name $it") }
    }

    private fun keyboard(name: String, settings: KeyboardSettings, account: AccountState? = null, appColor: Color? = null, screenColor: Color? = null) {
        val haptics = HapticEngine(RuntimeEnvironment.getApplication())
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MyApplicationTheme {
                Box(Modifier.background(Color.Black)) {
                    GoatGlassKeyboard(
                        settings = settings,
                        account = account,
                        appColor = appColor,
                        screenColor = screenColor,
                        attached = true,
                        bottomInset = 48.dp,
                        onVoice = {},
                        hapticEngine = haptics,
                        currentToken = "",
                        onCommitText = {},
                        onCommitSuggestion = {},
                        onBackspace = {},
                        onEnter = {},
                        onSwitchLanguage = {},
                    )
                }
            }
        }
        compose.mainClock.advanceTimeBy(600)
        print(name)
    }

    @Test
    fun plainKeyboard() = keyboard(
        "keyboard",
        KeyboardSettings(),
        AccountState(
            AccountStatus.CONNECTED,
            "goat@example.com",
            profile = AccountProfile("Goat", "@goat", 100001L, "", "", 0L, null),
        ),
    )

    @Test
    fun glassKeyboard() = keyboard("glass", KeyboardSettings(glassStyle = GlassStyle.CRYSTAL))

    @Test
    fun chameleonKeyboard() = keyboard("chameleon", KeyboardSettings(chameleon = true), appColor = Color(0xFF25D366))

    @Test
    fun matchingALightScreen() = keyboard(
        "light",
        KeyboardSettings(chameleon = true, chameleonScreen = true),
        appColor = Color(0xFF25D366),
        screenColor = Color(0xFFF9F9F7),
    )

    @Test
    fun litKeyboard() = keyboard("rgb", KeyboardSettings(gamingModeEnabled = true, rgbEffect = RgbEffect.WAVE))

    @Test
    fun tapsInOrderEvenWhenFingersOverlap() {
        val haptics = HapticEngine(RuntimeEnvironment.getApplication())
        val typed = StringBuilder()
        compose.setContent {
            MyApplicationTheme {
                GoatGlassKeyboard(
                    settings = KeyboardSettings(autoCapitalize = false),
                    hapticEngine = haptics,
                    currentToken = "",
                    onCommitText = { typed.append(it) },
                    onCommitSuggestion = {},
                    onBackspace = {},
                    onEnter = {},
                    onSwitchLanguage = {},
                )
            }
        }
        compose.waitForIdle()
        fun centre(label: String) = compose.onNodeWithContentDescription(label).fetchSemanticsNode().boundsInRoot.center
        val a = centre("a")
        val l = centre("l")
        compose.onRoot().performTouchInput {
            down(0, a)
            down(1, l)
            up(1)
            up(0)
            down(0, a)
            up(0)
        }
        compose.waitForIdle()
        assertEquals("ala", typed.toString())

        // One space, then a letter: the space must not come a second time.
        typed.clear()
        val space = compose.onNodeWithTag("key_space").fetchSemanticsNode().boundsInRoot.center
        compose.onRoot().performTouchInput {
            down(0, space)
            up(0)
            down(0, a)
            up(0)
            down(0, space)
            down(1, l)
            up(0)
            up(1)
            down(0, a)
            up(0)
        }
        compose.waitForIdle()
        assertEquals(" a la", typed.toString())
    }

    @Test
    fun home() {
        val account = AccountSync(RuntimeEnvironment.getApplication())
        compose.setContent {
            MyApplicationTheme {
                Box(Modifier.background(Color(0xFF0B0F1A))) {
                    HomeScreen(KeyboardSettings(), ImeActivationState.DISABLED, account, {}, {})
                }
            }
        }
        print("home")
    }
}
