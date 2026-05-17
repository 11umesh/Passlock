package com.umesh.passlock.ui.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.umesh.passlock.ui.components.IconTextField
import com.umesh.passlock.ui.components.VaultHeaderIcon

@Composable
fun LockScreen(viewModel: LockViewModel, onUnlocked: () -> Unit) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var password by rememberSaveable { mutableStateOf("") }
  var confirmPassword by rememberSaveable { mutableStateOf("") }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.unlockSuccess) {
    if (uiState.unlockSuccess) {
      viewModel.clearUnlockSuccess()
      onUnlocked()
    }
  }

  LaunchedEffect(uiState.errorMessage) {
    uiState.errorMessage?.let { message ->
      snackbarHostState.showSnackbar(message)
      viewModel.clearError()
    }
  }

  Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { padding ->
    if (uiState.isLoading) {
      Column(
          modifier = Modifier.fillMaxSize().padding(padding),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
      return@Scaffold
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      VaultHeaderIcon()
      Spacer(modifier = Modifier.height(20.dp))
      Text(
          text = "Passlock",
          style = MaterialTheme.typography.headlineLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
          text =
              if (uiState.isFirstLaunch) {
                "Create a master password to secure your vault"
              } else {
                "Enter your master password to unlock"
              },
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(36.dp))

      IconTextField(
          value = password,
          onValueChange = { password = it },
          label = "Master password",
          leadingIcon = Icons.Default.Lock,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          modifier = Modifier.fillMaxWidth(),
      )

      if (uiState.isFirstLaunch) {
        Spacer(modifier = Modifier.height(12.dp))
        IconTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Confirm password",
            leadingIcon = Icons.Default.VpnKey,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
        )
      }

      Spacer(modifier = Modifier.height(28.dp))

      Button(
          onClick = {
            if (uiState.isFirstLaunch) {
              viewModel.setupMasterPassword(password, confirmPassword)
            } else {
              viewModel.unlock(password)
            }
          },
          enabled = !uiState.isProcessing,
          modifier = Modifier.fillMaxWidth().height(52.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
      ) {
        if (uiState.isProcessing) {
          CircularProgressIndicator(
              modifier = Modifier.height(22.dp),
              color = MaterialTheme.colorScheme.onPrimary,
              strokeWidth = 2.dp,
          )
        } else {
          Text(
              text = if (uiState.isFirstLaunch) "Create vault" else "Unlock",
              style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}
