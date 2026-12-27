package com.example.haptics

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.MechanicalSoundProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Low-latency procedural mechanical keyboard switch acoustic synthesizer.
 * Generates authentic clicky/linear/tactile/thocky/arcade PCM waveforms with
 * zero bundled audio assets.
 */
class MechanicalSoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val cache = HashMap<String, ShortArray>()

    fun play(profile: MechanicalSoundProfile, keyType: KeyFeedbackType) {
        if (profile == MechanicalSoundProfile.OFF) return
        val pitchScale = when (keyType) {
            KeyFeedbackType.SPACE_ENTER -> 0.72f
            KeyFeedbackType.DELETE_TAP -> 0.86f
            KeyFeedbackType.MODIFIER_TAP -> 0.90f
            KeyFeedbackType.LANG_SWITCH -> 1.15f
            KeyFeedbackType.LONG_PRESS -> 0.78f
            KeyFeedbackType.KEY_TAP -> 0.96f + Random.nextFloat() * 0.08f
        }
        val cacheKey = "${profile.id}_${(pitchScale * 10).toInt()}"
        val pcm = synchronized(cache) {
            cache.getOrPut(cacheKey) { synthesize(profile, pitchScale) }
        }
        scope.launch {
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(0.75f)
                track.play()
                val durationMs = ((pcm.size.toFloat() / sampleRate) * 1000f).toLong() + 35L
                kotlinx.coroutines.delay(durationMs)
                track.release()
            } catch (_: Exception) {
                // Ignore audio output errors in restricted/headless environments.
            }
        }
    }

    private fun synthesize(profile: MechanicalSoundProfile, pitch: Float): ShortArray {
        val durationSec = when (profile) {
            MechanicalSoundProfile.BLUE_CLICKY -> 0.045
            MechanicalSoundProfile.RED_LINEAR -> 0.040
            MechanicalSoundProfile.BROWN_TACTILE -> 0.044
            MechanicalSoundProfile.THOCKY_CUSTOM -> 0.062
            MechanicalSoundProfile.LASER_SCI_FI -> 0.055
            MechanicalSoundProfile.OFF -> 0.01
        }
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        val rng = Random(42)

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env: Double
            val wave: Double

            when (profile) {
                MechanicalSoundProfile.BLUE_CLICKY -> {
                    // Crisp metallic high click snap + resonant housing pop
                    val clickEnv = exp(-t * 210.0)
                    val bodyEnv = exp(-t * 95.0)
                    val snap = (rng.nextDouble() * 2.0 - 1.0) * clickEnv * 0.72
                    val clickTone = sin(2.0 * PI * 3200.0 * pitch * t) * exp(-t * 260.0) * 0.52
                    val body = sin(2.0 * PI * 520.0 * pitch * t) * bodyEnv * 0.35
                    wave = snap + clickTone + body
                    env = 1.0
                }
                MechanicalSoundProfile.RED_LINEAR -> {
                    // Smooth deep rapid linear gaming keystroke
                    env = exp(-t * 115.0)
                    val body = sin(2.0 * PI * 270.0 * pitch * t) * 0.72
                    val tap = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 240.0) * 0.35
                    wave = body + tap
                }
                MechanicalSoundProfile.BROWN_TACTILE -> {
                    // Warm tactile mid-bump followed by soft bottom-out
                    val bump = sin(2.0 * PI * 980.0 * pitch * t) * exp(-t * 185.0) * 0.42
                    val bottom = sin(2.0 * PI * 340.0 * pitch * t) * exp(-t * 98.0) * 0.58
                    val noise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 190.0) * 0.28
                    wave = bump + bottom + noise
                    env = 1.0
                }
                MechanicalSoundProfile.THOCKY_CUSTOM -> {
                    // Deep lubed gasket-mount marble thock
                    val subFreq = (195.0 - t * 650.0).coerceAtLeast(110.0) * pitch
                    val sub = sin(2.0 * PI * subFreq * t) * exp(-t * 78.0) * 0.85
                    val mid = sin(2.0 * PI * 410.0 * pitch * t) * exp(-t * 130.0) * 0.32
                    val noise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 210.0) * 0.22
                    wave = sub + mid + noise
                    env = 1.0
                }
                MechanicalSoundProfile.LASER_SCI_FI -> {
                    // Futuristic crisp arcade synth blip
                    val freq = (1450.0 - t * 14000.0).coerceAtLeast(320.0) * pitch
                    env = exp(-t * 88.0)
                    wave = sin(2.0 * PI * freq * t) * 0.62 + sin(2.0 * PI * freq * 1.5 * t) * 0.18
                }
                MechanicalSoundProfile.OFF -> {
                    env = 0.0
                    wave = 0.0
                }
            }
            val clamped = (wave * env).coerceIn(-0.98, 0.98)
            samples[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return samples
    }
}
