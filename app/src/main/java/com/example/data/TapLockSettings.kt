package com.example.data

enum class WidgetStyle(val key: String) {
  INVISIBLE("invisible"),
  GLASS_PILL("glass_pill"),
  MINIMAL_DOT("minimal_dot");

  companion object {
    fun fromKey(key: String?): WidgetStyle =
      entries.firstOrNull { it.key == key } ?: INVISIBLE
  }
}

data class TapLockSettings(
  val doubleTapWindowMs: Int = 400,
  val hapticFeedbackEnabled: Boolean = true,
  val widgetStyle: WidgetStyle = WidgetStyle.INVISIBLE,
  val dynamicColorEnabled: Boolean = false,
)
