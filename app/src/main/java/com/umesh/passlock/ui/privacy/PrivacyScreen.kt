package com.umesh.passlock.ui.privacy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(onBack: () -> Unit) {
  Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
            title = {
              Text(
                  text = "Privacy Policy",
                  fontWeight = FontWeight.SemiBold,
              )
            },
            navigationIcon = {
              IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
              }
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
        )
      },
  ) { padding ->
    Column(
        modifier =
            Modifier.fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      PrivacySection(
          title = "Data stored on this device",
          body =
              "Passlock stores vault entries, master password settings, and encrypted password data locally on your device.",
      )
      PrivacySection(
          title = "No account or cloud sync",
          body =
              "Passlock does not create an online account, upload vault data, sell data, or share vault data with third parties.",
      )
      PrivacySection(
          title = "Security",
          body =
              "Vault data is encrypted before it is saved locally. Android backup is disabled for this app to reduce the chance of vault data leaving the device through system backup.",
      )
      PrivacySection(
          title = "Deleting data",
          body =
              "You can delete saved entries in the app. Uninstalling Passlock removes the app's local data from the device.",
      )
      PrivacySection(
          title = "Contact",
          body =
              "For privacy questions, contact the developer using the email address listed on the Google Play store page.",
      )
    }
  }
}

@Composable
private fun PrivacySection(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
