package com.example.system

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent

/**
 * Retained solely to allow clean in-place upgrades over earlier builds that activated
 * Device Admin, so the app can automatically revoke the legacy Device Admin on launch.
 */
class TapLockDeviceAdminReceiver : DeviceAdminReceiver() {
  override fun onEnabled(context: Context, intent: Intent) {
    super.onEnabled(context, intent)
  }

  override fun onDisabled(context: Context, intent: Intent) {
    super.onDisabled(context, intent)
  }
}
