package com.umesh.passlock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.umesh.passlock.ui.navigation.PasslockNavHost
import com.umesh.passlock.ui.theme.PasslockTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PasslockTheme {
        val navController = rememberNavController()
        PasslockNavHost(navController = navController)
      }
    }
  }
}
