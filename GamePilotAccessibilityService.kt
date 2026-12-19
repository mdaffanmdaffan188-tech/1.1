package com.aigamepilot.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import com.aigamepilot.app.services.PilotRuntimeState

/**
 * Transparent, read-only Accessibility observer.
 * - Reports foreground app package name to the dashboard and Room history.
 * - Does NOT dispatch clicks, click advertisements, farm rewards, or bypass app protections.
 */
class GamePilotAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg.isBlank() || pkg == packageName) return
        if (pkg == "com.android.systemui") return

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            PilotRuntimeState.currentPackage.value = pkg
        }
    }

    override fun onInterrupt() {
        PilotRuntimeState.isUserPaused.value = true
        PilotRuntimeState.lastEventSummary.value = "Accessibility interrupted — paused"
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val expected = ComponentName(context, GamePilotAccessibilityService::class.java)
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false

            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabledServices)
            while (splitter.hasNext()) {
                val componentName = ComponentName.unflattenFromString(splitter.next())
                if (componentName == expected) return true
            }
            return false
        }
    }
}
