package com.umesh.passlock.ui.entry

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.umesh.passlock.ui.components.IconTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryFormScreen(
    viewModel: EntryViewModel,
    isEditMode: Boolean,
    entryId: Long?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
  val formState by viewModel.formState.collectAsStateWithLifecycle()
  var passwordVisible by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(entryId, isEditMode) {
    if (isEditMode && entryId != null) {
      viewModel.loadForEdit(entryId)
    } else {
      viewModel.resetForm()
    }
  }

  LaunchedEffect(formState.saveSuccess) {
    if (formState.saveSuccess) {
      viewModel.clearSaveSuccess()
      onSaved()
    }
  }

  LaunchedEffect(formState.errorMessage) {
    formState.errorMessage?.let {
      snackbarHostState.showSnackbar(it)
      viewModel.clearFormError()
    }
  }

  Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
            title = {
              Text(
                  text = if (isEditMode) "Edit entry" else "Add entry",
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
      snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { padding ->
    if (formState.isLoading) {
      Column(modifier = Modifier.fillMaxSize().padding(padding)) {
        CircularProgressIndicator(
            modifier = Modifier.padding(24.dp),
            color = MaterialTheme.colorScheme.primary,
        )
      }
      return@Scaffold
    }

    Column(
        modifier =
            Modifier.fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
    ) {
      IconTextField(
          value = formState.serviceName,
          onValueChange = viewModel::updateServiceName,
          label = "Service",
          leadingIcon = Icons.Default.Business,
          modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(12.dp))
      IconTextField(
          value = formState.username,
          onValueChange = viewModel::updateUsername,
          label = "Username",
          leadingIcon = Icons.Default.Person,
          modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(12.dp))
      IconTextField(
          value = formState.password,
          onValueChange = viewModel::updatePassword,
          label = "Password hint",
          leadingIcon = Icons.Default.Lightbulb,
          visualTransformation =
              if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
              Icon(
                  imageVector =
                      if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                  contentDescription = "Toggle visibility",
              )
            }
          },
          modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(12.dp))
      IconTextField(
          value = formState.notes,
          onValueChange = viewModel::updateNotes,
          label = "Notes",
          leadingIcon = Icons.AutoMirrored.Filled.Notes,
          singleLine = false,
          minLines = 3,
          modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(28.dp))
      Button(
          onClick = viewModel::saveEntry,
          enabled = !formState.isSaving,
          modifier = Modifier.fillMaxWidth().height(52.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
      ) {
        if (formState.isSaving) {
          CircularProgressIndicator(
              modifier = Modifier.height(22.dp),
              color = MaterialTheme.colorScheme.onPrimary,
              strokeWidth = 2.dp,
          )
        } else {
          Icon(
              imageVector = Icons.Default.Save,
              contentDescription = null,
              modifier = Modifier.padding(end = 8.dp),
          )
          Text("Save entry")
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
