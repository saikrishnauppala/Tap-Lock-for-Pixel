package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.SettingsRepository
import com.example.data.TapLockSettings
import com.example.data.WidgetStyle
import com.example.system.ScreenLockManager
import com.example.widget.DoubleTapWidgetProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TapLockUiState(
  val settings: TapLockSettings = TapLockSettings(),
  val isLockServiceActive: Boolean = false,
)

sealed interface TapLockUiEvent {
  data class ShowMessage(val message: String) : TapLockUiEvent
}

class TapLockViewModel(application: Application) : AndroidViewModel(application) {

  private val appContext = application.applicationContext
  private val repository = SettingsRepository(appContext)

  private val _uiState = MutableStateFlow(
    TapLockUiState(
      isLockServiceActive = ScreenLockManager.isLockServiceEnabled(appContext),
    )
  )
  val uiState: StateFlow<TapLockUiState> = _uiState.asStateFlow()

  private val _events = MutableSharedFlow<TapLockUiEvent>(extraBufferCapacity = 4)
  val events: SharedFlow<TapLockUiEvent> = _events.asSharedFlow()

  init {
    viewModelScope.launch {
      repository.settingsFlow.collect { settings ->
        _uiState.update { it.copy(settings = settings) }
      }
    }
  }

  fun refreshServiceState() {
    _uiState.update {
      it.copy(isLockServiceActive = ScreenLockManager.isLockServiceEnabled(appContext))
    }
  }

  fun setWidgetStyle(style: WidgetStyle) {
    viewModelScope.launch {
      repository.setWidgetStyle(style)
      DoubleTapWidgetProvider.refreshAllWidgets(appContext)
    }
  }

  fun setDoubleTapWindowMs(windowMs: Int) {
    viewModelScope.launch {
      repository.setDoubleTapWindowMs(windowMs)
    }
  }

  fun setHapticFeedbackEnabled(enabled: Boolean) {
    viewModelScope.launch {
      repository.setHapticFeedbackEnabled(enabled)
      if (enabled) {
        ScreenLockManager.triggerSoftTapHaptic(appContext, true)
      }
    }
  }

  fun setDynamicColorEnabled(enabled: Boolean) {
    viewModelScope.launch {
      repository.setDynamicColorEnabled(enabled)
    }
  }

  fun requestPinHomeWidget() {
    val pinned = DoubleTapWidgetProvider.requestPinWidget(appContext)
    val msgRes = if (pinned) R.string.msg_widget_pin_requested else R.string.msg_widget_pin_manual
    _events.tryEmit(TapLockUiEvent.ShowMessage(appContext.getString(msgRes)))
  }
}
