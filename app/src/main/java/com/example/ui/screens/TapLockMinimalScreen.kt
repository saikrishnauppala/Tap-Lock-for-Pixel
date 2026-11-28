package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.SettingsApplications
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SettingsRepository
import com.example.data.WidgetStyle
import com.example.ui.TapLockUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TapLockMinimalScreen(
  uiState: TapLockUiState,
  onOpenAccessibilitySettings: () -> Unit,
  onOpenAppInfoSettings: () -> Unit,
  onWidgetStyleSelected: (WidgetStyle) -> Unit,
  onPinWidgetClick: () -> Unit,
  onDoubleTapWindowChange: (Int) -> Unit,
  onHapticsToggle: (Boolean) -> Unit,
  onDynamicColorToggle: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Minimal Header + Live Service Status Pill
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = stringResource(R.string.app_tagline),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          StatusPill(
            isActive = uiState.isLockServiceActive,
            onClick = {
              if (!uiState.isLockServiceActive) onOpenAccessibilitySettings()
            },
          )
        }
      }

      // Guided Accessibility Lock Service Setup Card (shown only when service is inactive)
      if (!uiState.isLockServiceActive) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.AccessibilityNew,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(22.dp),
                )
                Text(
                  text = stringResource(R.string.setup_banner_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = stringResource(R.string.setup_accessibility_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              Button(
                onClick = onOpenAccessibilitySettings,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("open_accessibility_settings_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.action_open_accessibility))
              }

              // Helpful Pixel Restricted Settings shortcut
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Text(
                  text = stringResource(R.string.restricted_settings_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                  onClick = onOpenAppInfoSettings,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_app_info_button"),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.SettingsApplications,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(text = stringResource(R.string.action_open_app_info))
                }
              }
            }
          }
        }
      }

      // Home Screen Double-Tap Widget Hero Card
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.extraLarge,
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 1.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = stringResource(R.string.widget_card_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.widget_card_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            WidgetStylePreviewBox(style = uiState.settings.widgetStyle)

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val styles = listOf(
                WidgetStyle.INVISIBLE to R.string.widget_style_invisible,
                WidgetStyle.GLASS_PILL to R.string.widget_style_glass,
                WidgetStyle.MINIMAL_DOT to R.string.widget_style_dot,
              )
              styles.forEach { (style, labelRes) ->
                FilterChip(
                  selected = uiState.settings.widgetStyle == style,
                  onClick = { onWidgetStyleSelected(style) },
                  label = { Text(stringResource(labelRes)) },
                  modifier = Modifier.testTag("widget_style_chip_${style.key}"),
                )
              }
            }

            Button(
              onClick = onPinWidgetClick,
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("pin_home_widget_button"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.PushPin,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = stringResource(R.string.widget_pin_button))
            }
          }
        }
      }

      // Compact Timing & Haptics Preferences Card
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 1.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Speed,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = stringResource(R.string.settings_speed_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Text(
                  text = "${uiState.settings.doubleTapWindowMs} ms",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.primary,
                )
              }

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf(
                  250 to R.string.speed_fast,
                  400 to R.string.speed_balanced,
                  600 to R.string.speed_relaxed,
                ).forEach { (ms, labelRes) ->
                  FilterChip(
                    selected = uiState.settings.doubleTapWindowMs == ms,
                    onClick = { onDoubleTapWindowChange(ms) },
                    label = { Text(stringResource(labelRes)) },
                    modifier = Modifier.testTag("speed_preset_${ms}_chip"),
                  )
                }
              }

              Slider(
                value = uiState.settings.doubleTapWindowMs.toFloat(),
                onValueChange = { value ->
                  val snapped = (value / 10f).roundToInt() * 10
                  onDoubleTapWindowChange(snapped)
                },
                valueRange = SettingsRepository.MIN_WINDOW_MS.toFloat()..SettingsRepository.MAX_WINDOW_MS.toFloat(),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("double_tap_window_slider"),
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Vibration,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.settings_haptics_title),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.settings_haptics_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = uiState.settings.hapticFeedbackEnabled,
                onCheckedChange = onHapticsToggle,
                modifier = Modifier.testTag("haptic_feedback_switch"),
              )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.ColorLens,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = stringResource(R.string.settings_dynamic_color_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = stringResource(R.string.settings_dynamic_color_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = uiState.settings.dynamicColorEnabled,
                  onCheckedChange = onDynamicColorToggle,
                  modifier = Modifier.testTag("dynamic_color_switch"),
                )
              }
            }
          }
        }
      }

      // Quiet shortcut back to Accessibility Settings when active
      if (uiState.isLockServiceActive) {
        item {
          OutlinedButton(
            onClick = onOpenAccessibilitySettings,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("manage_accessibility_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(stringResource(R.string.action_manage_accessibility))
          }
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun StatusPill(
  isActive: Boolean,
  onClick: () -> Unit,
) {
  val bgColor = if (isActive) {
    MaterialTheme.colorScheme.primaryContainer
  } else {
    MaterialTheme.colorScheme.tertiaryContainer
  }
  val contentColor = if (isActive) {
    MaterialTheme.colorScheme.onPrimaryContainer
  } else {
    MaterialTheme.colorScheme.onTertiaryContainer
  }

  Surface(
    modifier = Modifier
      .clip(CircleShape)
      .clickable(enabled = !isActive, onClick = onClick)
      .testTag("lock_service_status_pill"),
    shape = CircleShape,
    color = bgColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = if (isActive) Icons.Filled.CheckCircle else Icons.Filled.Warning,
        contentDescription = stringResource(R.string.cd_status_icon),
        tint = contentColor,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = stringResource(if (isActive) R.string.status_ready else R.string.status_setup_required),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = contentColor,
      )
    }
  }
}

@Composable
private fun WidgetStylePreviewBox(
  style: WidgetStyle,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
  val surface = MaterialTheme.colorScheme.surface

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(132.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(
        Brush.linearGradient(
          colors = listOf(
            surfaceVariant,
            primary.copy(alpha = 0.16f),
            secondary.copy(alpha = 0.16f),
          )
        )
      ),
    contentAlignment = Alignment.Center,
  ) {
    when (style) {
      WidgetStyle.INVISIBLE -> {
        Box(
          modifier = Modifier.size(width = 176.dp, height = 82.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
              color = primary.copy(alpha = 0.65f),
              cornerRadius = CornerRadius(18.dp.toPx()),
              style = Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
              ),
            )
          }
          Text(
            text = stringResource(R.string.widget_preview_invisible_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      WidgetStyle.GLASS_PILL -> {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = surface.copy(alpha = 0.86f),
          border = BorderStroke(1.2.dp, primary.copy(alpha = 0.55f)),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = null,
              tint = primary,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = stringResource(R.string.widget_hint_double_tap),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      WidgetStyle.MINIMAL_DOT -> {
        Box(
          modifier = Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(surface.copy(alpha = 0.86f))
            .border(1.5.dp, primary.copy(alpha = 0.7f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = primary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun TapLockMinimalScreenPreview() {
  com.example.ui.theme.TapLockTheme {
    TapLockMinimalScreen(
      uiState = TapLockUiState(),
      onOpenAccessibilitySettings = {},
      onOpenAppInfoSettings = {},
      onWidgetStyleSelected = {},
      onPinWidgetClick = {},
      onDoubleTapWindowChange = {},
      onHapticsToggle = {},
      onDynamicColorToggle = {},
    )
  }
}
