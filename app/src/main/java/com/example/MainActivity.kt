package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.LocalAppLaunchScreen
import com.example.ui.screens.SpaceDashboard
import com.example.ui.screens.SpaceSecurityLockScreen
import com.example.ui.screens.WebViewCloneScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ActiveScreen
import com.example.ui.viewmodel.SpaceViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: SpaceViewModel = viewModel()
        val isUnlocked by viewModel.isSpaceUnlocked.collectAsState()
        val savedPin by viewModel.savedPin.collectAsState()

        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          if (!savedPin.isNullOrEmpty() && !isUnlocked) {
            SpaceSecurityLockScreen(viewModel = viewModel)
          } else {
            val activeScreen by viewModel.activeScreen.collectAsState()
            when (val screen = activeScreen) {
              is ActiveScreen.Dashboard -> {
                SpaceDashboard(viewModel = viewModel)
              }
              is ActiveScreen.WebViewClone -> {
                WebViewCloneScreen(app = screen.app, viewModel = viewModel)
              }
              is ActiveScreen.LocalAppDetail -> {
                LocalAppLaunchScreen(app = screen.app, viewModel = viewModel)
              }
            }
          }
        }
      }
    }
  }
}
