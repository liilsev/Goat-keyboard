package com.example.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas

/** The main colour of an app, read from its icon, for chameleon mode. */
object AppColor {
    /** Used for apps whose icon is black, white or grey. */
    const val NEUTRAL = 0xFF5B6270.toInt()
    private val cache = HashMap<String, Int>()

    @Synchronized
    fun of(context: Context, packageName: String): Int? = cache[packageName] ?: runCatching {
        val icon = context.packageManager.getApplicationIcon(packageName)
        val size = 48
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        icon.setBounds(0, 0, size, size)
        icon.draw(Canvas(bitmap))
        val pixels = IntArray(size * size)
        bitmap.getPixels(pixels, 0, size, 0, 0, size, size)
        dominant(pixels)
    }.getOrNull()?.also { cache[packageName] = it }

    /** The most common colour of a patch of screen: the background rather than the text on it. */
    fun background(pixels: IntArray): Int {
        if (pixels.isEmpty()) return NEUTRAL
        val counts = IntArray(4096)
        fun bucket(p: Int) = ((p shr 12) and 0xF00) or ((p shr 8) and 0xF0) or ((p shr 4) and 0x0F)
        for (p in pixels) counts[bucket(p)]++
        var best = 0
        for (i in counts.indices) if (counts[i] > counts[best]) best = i
        var red = 0L
        var green = 0L
        var blue = 0L
        for (p in pixels) {
            if (bucket(p) != best) continue
            red += (p shr 16) and 0xFF
            green += (p shr 8) and 0xFF
            blue += p and 0xFF
        }
        val n = counts[best]
        return (0xFF shl 24) or ((red / n).toInt() shl 16) or ((green / n).toInt() shl 8) or (blue / n).toInt()
    }

    /** The strongest colour family among the solid pixels, averaged; [NEUTRAL] if there is hardly any colour. */
    fun dominant(pixels: IntArray): Int {
        val weight = FloatArray(12)
        val red = FloatArray(12)
        val green = FloatArray(12)
        val blue = FloatArray(12)
        var solid = 0
        var colourful = 0
        for (p in pixels) {
            if ((p ushr 24) < 200) continue
            solid++
            val r = (p shr 16) and 0xFF
            val g = (p shr 8) and 0xFF
            val b = p and 0xFF
            val max = maxOf(r, g, b)
            val range = max - minOf(r, g, b)
            if (max < 70 || range < max * 0.3f) continue
            colourful++
            val hue = 60f * when (max) {
                r -> ((g - b).toFloat() / range + 6f) % 6f
                g -> (b - r).toFloat() / range + 2f
                else -> (r - g).toFloat() / range + 4f
            }
            val family = (((hue + 15f) % 360f) / 30f).toInt().coerceIn(0, 11)
            val w = range / 255f
            weight[family] += w
            red[family] += r * w
            green[family] += g * w
            blue[family] += b * w
        }
        if (colourful < solid * 0.06f || colourful == 0) return NEUTRAL
        val best = weight.indices.maxBy { weight[it] }
        fun channel(sum: FloatArray) = (sum[best] / weight[best]).toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (channel(red) shl 16) or (channel(green) shl 8) or channel(blue)
    }
}
