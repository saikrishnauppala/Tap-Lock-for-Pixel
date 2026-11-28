package com.example.system

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.text.TextUtils

object ScreenLockManager {

  fun cleanupLegacyDeviceAdminIfActive(context: Context) {
    val appContext = context.applicationContext
    val dpm = appContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
      ?: return
    val component = ComponentName(appContext, TapLockDeviceAdminReceiver::class.java)
    try {
      if (dpm.isAdminActive(component)) {
        dpm.removeActiveAdmin(component)
      }
    } catch (_: Exception) {
      // Safe fallback if system disallows programmatic removal
    }
  }

  fun isLockServiceEnabled(context: Context): Boolean {
    if (TapLockAccessibilityService.isRunning()) return true

    val appContext = context.applicationContext
    val enabled = try {
      Settings.Secure.getInt(
        appContext.contentResolver,
        Settings.Secure.ACCESSIBILITY_ENABLED,
        0,
      ) == 1
    } catch (_: Exception) {
      false
    }
    if (!enabled) return false

    val enabledServices = Settings.Secure.getString(
      appContext.contentResolver,
      Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
    ) ?: return false

    val target = ComponentName(appContext, TapLockAccessibilityService::class.java)
    val targetFlattened = target.flattenToString()
    val targetShort = target.flattenToShortString()
    val splitter = TextUtils.SimpleStringSplitter(':')
    splitter.setString(enabledServices)
    while (splitter.hasNext()) {
      val component = splitter.next()
      if (component.equals(targetFlattened, ignoreCase = true) ||
        component.equals(targetShort, ignoreCase = true)
      ) {
        return true
      }
    }
    return false
  }

  fun lockScreenNow(context: Context, hapticEnabled: Boolean): Boolean {
    if (!TapLockAccessibilityService.isRunning()) {
      return false
    }
    if (hapticEnabled) {
      performHaptic(context, isLockConfirmation = true)
    }
    return TapLockAccessibilityService.performLockScreen()
  }

  fun triggerSoftTapHaptic(context: Context, enabled: Boolean) {
    if (enabled) {
      performHaptic(context, isLockConfirmation = false)
    }
  }

  fun openAccessibilitySettings(context: Context) {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
      context.startActivity(intent)
    } catch (_: Exception) {
      val fallback = Intent(Settings.ACTION_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(fallback)
    }
  }

  fun openAppInfoSettings(context: Context) {
    val intent = Intent(
      Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
      Uri.fromParts("package", context.packageName, null),
    ).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
      context.startActivity(intent)
    } catch (_: Exception) {
      openAccessibilitySettings(context)
    }
  }

  private fun performHaptic(context: Context, isLockConfirmation: Boolean) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
      manager?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    } ?: return

    if (!vibrator.hasVibrator()) return

    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val effectId = if (isLockConfirmation) {
          VibrationEffect.EFFECT_HEAVY_CLICK
        } else {
          VibrationEffect.EFFECT_TICK
        }
        vibrator.vibrate(VibrationEffect.createPredefined(effectId))
      } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val durationMs = if (isLockConfirmation) 28L else 12L
        vibrator.vibrate(
          VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
        )
      } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(if (isLockConfirmation) 28L else 12L)
      }
    } catch (_: Exception) {
      // Ignore hardware vibration restrictions gracefully
    }
  }
}
