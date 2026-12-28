package com.example.ime

import android.accessibilityservice.AccessibilityService
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import com.example.keyboard.AppColor

/**
 * Lets chameleon mode match what is really on screen. It takes a picture only when
 * the keyboard asks, keeps one colour from a thin strip above the keys, and throws
 * the picture away. It does not listen to anything or read any text.
 */
class ScreenColorService : AccessibilityService() {
    override fun onServiceConnected() {
        running = this
    }

    override fun onDestroy() {
        if (running === this) running = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    private fun read(area: Rect, onColour: (Int) -> Unit) {
        if (Build.VERSION.SDK_INT < 30) return
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(screenshot: ScreenshotResult) {
                val buffer = screenshot.hardwareBuffer
                runCatching {
                    val hardware = Bitmap.wrapHardwareBuffer(buffer, screenshot.colorSpace) ?: return@runCatching
                    val picture = hardware.copy(Bitmap.Config.ARGB_8888, false)
                    hardware.recycle()
                    val strip = Rect(area)
                    if (strip.intersect(0, 0, picture.width, picture.height)) {
                        val pixels = IntArray(strip.width() * strip.height())
                        picture.getPixels(pixels, 0, strip.width(), strip.left, strip.top, strip.width(), strip.height())
                        onColour(AppColor.background(pixels))
                    }
                    picture.recycle()
                }
                buffer.close()
            }

            // Protected screens refuse, and so do requests closer than a second apart.
            override fun onFailure(errorCode: Int) = Unit
        })
    }

    companion object {
        private var running: ScreenColorService? = null

        val isOn: Boolean get() = running != null

        /** Reports the main colour inside [area] of the screen, if the permission is on. */
        fun sample(area: Rect, onColour: (Int) -> Unit) {
            running?.read(area, onColour)
        }
    }
}
