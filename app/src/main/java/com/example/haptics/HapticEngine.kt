package com.example.haptics

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import com.example.data.HapticProfile
import com.example.data.KeyboardSettings
import com.example.data.MechanicalSoundProfile
import kotlin.math.roundToInt

enum class KeyFeedbackType {
    KEY_TAP,
    MODIFIER_TAP,
    SPACE_ENTER,
    DELETE_TAP,
    LONG_PRESS,
    LANG_SWITCH
}

class HapticEngine(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mechanicalSoundEngine = MechanicalSoundEngine()

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun perform(
        type: KeyFeedbackType,
        settings: KeyboardSettings,
        view: View? = null
    ) {
        if (settings.gamingModeEnabled && settings.mechanicalSound != MechanicalSoundProfile.OFF) {
            mechanicalSoundEngine.play(settings.mechanicalSound, type)
        } else if (settings.soundEnabled) {
            if (settings.mechanicalSound != MechanicalSoundProfile.OFF) {
                mechanicalSoundEngine.play(settings.mechanicalSound, type)
            } else {
                playKeySound(type)
            }
        }
        val profile = settings.hapticProfile
        if (profile == HapticProfile.OFF) return

        val strength = settings.hapticStrength.coerceIn(0.1f, 1.0f)
        val vibr = vibrator
        if (vibr == null || !vibr.hasVibrator()) {
            view?.performHapticFeedback(
                HapticFeedbackConstants.KEYBOARD_TAP,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
            )
            return
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && profile == HapticProfile.CRISP && strength >= 0.72f) {
                val effectId = when (type) {
                    KeyFeedbackType.KEY_TAP -> VibrationEffect.EFFECT_TICK
                    KeyFeedbackType.MODIFIER_TAP -> VibrationEffect.EFFECT_CLICK
                    KeyFeedbackType.SPACE_ENTER -> VibrationEffect.EFFECT_CLICK
                    KeyFeedbackType.DELETE_TAP -> VibrationEffect.EFFECT_TICK
                    KeyFeedbackType.LONG_PRESS -> VibrationEffect.EFFECT_HEAVY_CLICK
                    KeyFeedbackType.LANG_SWITCH -> VibrationEffect.EFFECT_DOUBLE_CLICK
                }
                vibr.vibrate(VibrationEffect.createPredefined(effectId))
                return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                when (type) {
                    KeyFeedbackType.LANG_SWITCH -> {
                        val amp = (profile.baseAmplitude * strength).roundToInt().coerceIn(20, 255)
                        val dur = (profile.baseDurationMs * 0.85f).roundToInt().toLong().coerceIn(6L, 28L)
                        vibr.vibrate(
                            VibrationEffect.createWaveform(
                                longArrayOf(0L, dur, 38L, dur),
                                intArrayOf(0, amp, 0, (amp * 0.8f).roundToInt().coerceIn(20, 255)),
                                -1
                            )
                        )
                    }
                    else -> {
                        val multiplier = when (type) {
                            KeyFeedbackType.KEY_TAP -> 1.0f
                            KeyFeedbackType.MODIFIER_TAP -> 1.15f
                            KeyFeedbackType.SPACE_ENTER -> 1.25f
                            KeyFeedbackType.DELETE_TAP -> 0.9f
                            KeyFeedbackType.LONG_PRESS -> 1.45f
                            KeyFeedbackType.LANG_SWITCH -> 1.1f
                        }
                        val duration = (profile.baseDurationMs * multiplier).roundToInt().toLong().coerceIn(6L, 48L)
                        val amplitude = (profile.baseAmplitude * strength * multiplier).roundToInt().coerceIn(18, 255)
                        vibr.vibrate(VibrationEffect.createOneShot(duration, amplitude))
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                vibr.vibrate(profile.baseDurationMs.coerceIn(8L, 40L))
            }
        } catch (_: Exception) {
            view?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    fun playSwitchPreview(profile: MechanicalSoundProfile) {
        if (profile != MechanicalSoundProfile.OFF) {
            mechanicalSoundEngine.play(profile, KeyFeedbackType.KEY_TAP)
        }
    }

    private fun playKeySound(type: KeyFeedbackType) {
        val effect = when (type) {
            KeyFeedbackType.DELETE_TAP -> AudioManager.FX_KEYPRESS_DELETE
            KeyFeedbackType.SPACE_ENTER -> AudioManager.FX_KEYPRESS_SPACEBAR
            KeyFeedbackType.MODIFIER_TAP, KeyFeedbackType.LANG_SWITCH -> AudioManager.FX_KEYPRESS_RETURN
            else -> AudioManager.FX_KEYPRESS_STANDARD
        }
        try {
            audioManager?.playSoundEffect(effect, -1f)
        } catch (_: Exception) {
            // Audio service may be unavailable in some environments.
        }
    }
}
