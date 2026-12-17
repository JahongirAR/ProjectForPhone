package com.example.projectforphone

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class NotchAccessibilityService : AccessibilityService() {

    companion object {
        var instance: NotchAccessibilityService? = null

        fun takeScreenshot() {
            instance?.performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Bizga barcha voqealar emas, faqat skrinshot funksiyasi kerak
    }

    override fun onInterrupt() {
        // To'xtatilganda
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }
}
