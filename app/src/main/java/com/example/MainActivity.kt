package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.system.ScreenLockManager
import com.example.ui.TapLockApp

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    ScreenLockManager.cleanupLegacyDeviceAdminIfActive(applicationContext)
    enableEdgeToEdge()
    setContent {
      TapLockApp()
    }
  }
}
