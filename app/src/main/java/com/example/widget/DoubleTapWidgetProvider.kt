package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews
import android.widget.Toast
import com.example.MainActivity
import com.example.R
import com.example.data.SettingsRepository
import com.example.data.WidgetStyle
import com.example.system.ScreenLockManager

/**
 * Resizable Pixel home-screen widget that strictly requires a double-tap to turn off the display.
 * A single tap intentionally does nothing (no lock, no vibration, no popup).
 */
class DoubleTapWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val repo = SettingsRepository(context.applicationContext)
    val style = repo.readSyncWidgetStyle()
    appWidgetIds.forEach { widgetId ->
      appWidgetManager.updateAppWidget(widgetId, buildRemoteViews(context, style))
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    if (intent.action == ACTION_WIDGET_TAP) {
      handleWidgetTap(context.applicationContext)
    }
  }

  private fun handleWidgetTap(context: Context) {
    val repo = SettingsRepository(context)
    val now = SystemClock.elapsedRealtime()
    val lastTap = repo.getLastWidgetTapElapsedMs()
    val windowMs = repo.readSyncDoubleTapWindowMs().toLong()

    // Single tap records timestamp silently and performs no action.
    if (lastTap <= 0L || now - lastTap !in 1L..windowMs) {
      repo.setLastWidgetTapElapsedMs(now)
      return
    }

    // Confirmed double-tap within configured window.
    repo.setLastWidgetTapElapsedMs(0L)

    val locked = ScreenLockManager.lockScreenNow(
      context = context,
      hapticEnabled = repo.readSyncHapticEnabled(),
    )

    if (!locked) {
      Toast.makeText(
        context,
        context.getString(R.string.msg_service_required_toast),
        Toast.LENGTH_SHORT,
      ).show()
      val setupIntent = Intent(context, MainActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
      }
      context.startActivity(setupIntent)
    }
  }

  companion object {
    const val ACTION_WIDGET_TAP = "com.example.ACTION_WIDGET_TAP"

    fun refreshAllWidgets(context: Context) {
      val appContext = context.applicationContext
      val manager = AppWidgetManager.getInstance(appContext)
      val component = ComponentName(appContext, DoubleTapWidgetProvider::class.java)
      val ids = manager.getAppWidgetIds(component)
      if (ids.isEmpty()) return

      val repo = SettingsRepository(appContext)
      val style = repo.readSyncWidgetStyle()
      ids.forEach { id ->
        manager.updateAppWidget(id, buildRemoteViews(appContext, style))
      }
    }

    fun requestPinWidget(context: Context): Boolean {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
      val appWidgetManager = AppWidgetManager.getInstance(context)
      if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
      val provider = ComponentName(context.applicationContext, DoubleTapWidgetProvider::class.java)
      return appWidgetManager.requestPinAppWidget(provider, null, null)
    }

    private fun buildRemoteViews(
      context: Context,
      style: WidgetStyle,
    ): RemoteViews {
      val layoutRes = when (style) {
        WidgetStyle.GLASS_PILL -> R.layout.widget_double_tap_glass
        WidgetStyle.MINIMAL_DOT -> R.layout.widget_double_tap_dot
        WidgetStyle.INVISIBLE -> R.layout.widget_double_tap_invisible
      }

      val views = RemoteViews(context.packageName, layoutRes)
      if (style == WidgetStyle.GLASS_PILL) {
        views.setTextViewText(R.id.widget_label, context.getString(R.string.widget_hint_double_tap))
      }

      val tapIntent = Intent(context, DoubleTapWidgetProvider::class.java).apply {
        action = ACTION_WIDGET_TAP
      }
      val pendingIntent = PendingIntent.getBroadcast(
        context,
        202,
        tapIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
      views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
      return views
    }
  }
}
