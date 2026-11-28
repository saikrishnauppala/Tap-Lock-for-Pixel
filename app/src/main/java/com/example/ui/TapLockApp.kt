package com.example.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.system.ScreenLockManager
import com.example.ui.screens.TapLockMinimalScreen
import com.example.ui.theme.TapLockTheme

@Composable
fun TapLockApp(
  viewModel: TapLockViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    viewModel.refreshServiceState()
  }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is TapLockUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
      }
    }
  }

  TapLockTheme(dynamicColor = uiState.settings.dynamicColorEnabled) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
      TapLockMinimalScreen(
        uiState = uiState,
        onOpenAccessibilitySettings = {
          ScreenLockManager.openAccessibilitySettings(context)
        },
        onOpenAppInfoSettings = {
          ScreenLockManager.openAppInfoSettings(context)
        },
        onWidgetStyleSelected = viewModel::setWidgetStyle,
        onPinWidgetClick = viewModel::requestPinHomeWidget,
        onDoubleTapWindowChange = viewModel::setDoubleTapWindowMs,
        onHapticsToggle = viewModel::setHapticFeedbackEnabled,
        onDynamicColorToggle = viewModel::setDynamicColorEnabled,
        modifier = Modifier.padding(innerPadding),
      )
    }
  }
}
