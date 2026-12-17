package com.zeeai.app.control

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ZeeAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: ZeeAccessibilityService? = null
            private set
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Lightweight passive hook; actions are triggered on-demand via ActionExecutor
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) instance = null
    }

    fun performTap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 80))
            .build()
        dispatchGesture(gesture, null, null)
    }

    fun performScroll(direction: String) {
        val metrics = resources.displayMetrics
        val cx = metrics.widthPixels / 2f
        val cy = metrics.heightPixels / 2f
        val path = Path()

        when (direction.uppercase()) {
            "DOWN" -> {
                path.moveTo(cx, metrics.heightPixels * 0.75f)
                path.lineTo(cx, metrics.heightPixels * 0.25f)
            }
            "UP" -> {
                path.moveTo(cx, metrics.heightPixels * 0.25f)
                path.lineTo(cx, metrics.heightPixels * 0.75f)
            }
            "LEFT" -> {
                path.moveTo(metrics.widthPixels * 0.8f, cy)
                path.lineTo(metrics.widthPixels * 0.2f, cy)
            }
            "RIGHT" -> {
                path.moveTo(metrics.widthPixels * 0.2f, cy)
                path.lineTo(metrics.widthPixels * 0.8f, cy)
            }
            else -> return
        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 320))
            .build()
        dispatchGesture(gesture, null, null)
    }

    fun performTypeText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        return focused.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }
}
