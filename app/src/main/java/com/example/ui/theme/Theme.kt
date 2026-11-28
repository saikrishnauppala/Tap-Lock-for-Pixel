package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val TapLockDarkColorScheme = darkColorScheme(
  primary = MintPrimaryDark,
  onPrimary = MintOnPrimaryDark,
  primaryContainer = MintContainerDark,
  onPrimaryContainer = MintOnContainerDark,
  secondary = CyanSecondaryDark,
  onSecondary = CyanOnSecondaryDark,
  secondaryContainer = CyanContainerDark,
  onSecondaryContainer = CyanOnContainerDark,
  tertiary = AmberTertiaryDark,
  onTertiary = AmberOnTertiaryDark,
  tertiaryContainer = AmberContainerDark,
  onTertiaryContainer = AmberOnContainerDark,
  background = ObsidianBg,
  onBackground = ObsidianOnSurface,
  surface = ObsidianSurface,
  onSurface = ObsidianOnSurface,
  surfaceVariant = ObsidianSurfaceVariant,
  onSurfaceVariant = ObsidianOnSurfaceVariant,
  surfaceContainerHighest = ObsidianSurfaceHigh,
  outline = ObsidianOutline,
  outlineVariant = ObsidianOutlineVariant,
)

private val TapLockLightColorScheme = lightColorScheme(
  primary = TealPrimaryLight,
  onPrimary = TealOnPrimaryLight,
  primaryContainer = TealContainerLight,
  onPrimaryContainer = TealOnContainerLight,
  secondary = SlateSecondaryLight,
  onSecondary = SlateOnSecondaryLight,
  secondaryContainer = SlateContainerLight,
  onSecondaryContainer = SlateOnContainerLight,
  tertiary = OchreTertiaryLight,
  onTertiary = OchreOnTertiaryLight,
  tertiaryContainer = OchreContainerLight,
  onTertiaryContainer = OchreOnContainerLight,
  background = AlabasterBg,
  onBackground = AlabasterOnSurface,
  surface = AlabasterSurface,
  onSurface = AlabasterOnSurface,
  surfaceVariant = AlabasterSurfaceVariant,
  onSurfaceVariant = AlabasterOnSurfaceVariant,
  outline = AlabasterOutline,
  outlineVariant = AlabasterOutlineVariant,
)

val TapLockShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(28.dp),
  extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun TapLockTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> TapLockDarkColorScheme
      else -> TapLockLightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = TapLockTypography,
    shapes = TapLockShapes,
    content = content,
  )
}
