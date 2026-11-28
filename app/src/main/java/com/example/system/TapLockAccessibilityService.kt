package com.example.system

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.view.accessibility.AccessibilityEvent

/**
 * Minimal AccessibilityService that reads zero screen content and listens to zero events.
 * Its sole purpose is invoking Android's GLOBAL_ACTION_LOCK_SCREEN when the user double-taps
 * the home screen widget, preserving normal fingerprint and face unlock.
 */
class TapLockAccessibilityService : AccessibilityService() {

  override fun onServiceConnected() {
    super.onServiceConnected()
    activeService = this
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    // Intentionally empty: zero screen reading or event observation.
  }

  override fun onInterrupt() {
    // Intentionally empty.
  }

  override fun onUnbind(intent: Intent?): Boolean {
    if (activeService === this) {
      activeService = null
    }
    return super.onUnbind(intent)
  }

  override fun onDestroy() {
    if (activeService === this) {
      activeService = null
    }
    super.onDestroy()
  }

  companion object {
    @Volatile
    private var activeService: TapLockAccessibilityService? = null

    fun isRunning(): Boolean = activeService != null

    fun performLockScreen(): Boolean {
      val service = activeService ?: return false
      return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
      } else {
        false
      }
    }
  }
}
