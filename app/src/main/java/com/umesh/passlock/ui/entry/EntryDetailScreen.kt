package com.umesh.passlock.ui.entry

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.umesh.passlock.ui.components.DetailFieldCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryDetailScreen(
    viewModel: EntryViewModel,
    entryId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDeleted: () -> Unit,
) {
  val detailState by viewModel.detailState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  var showDeleteDialog by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(entryId) { viewModel.loadDetail(entryId) }

  LaunchedEffect(detailState.deleteSuccess) {
    if (detailState.deleteSuccess) {
      viewModel.clearDeleteSuccess()
      onDeleted()
    }
  }

  LaunchedEffect(detailState.errorMessage) {
    detailState.errorMessage?.let {
      snackbarHostState.showSnackbar(it)
      viewModel.clearDetailError()
    }
  }

  LaunchedEffect(detailState.copyMessage) {
    detailState.copyMessage?.let {
      snackbarHostState.showSnackbar(it)
      viewModel.clearCopyMessage()
    }
  }

  if (showDeleteDialog) {
    AlertDialog(
        onDismissRequest = { showDeleteDialog = false },
        icon = {
          Icon(
              imageVector = Icons.Default.Delete,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
          )
        },
        title = { Text("Delete entry?") },
        text = { Text("This action cannot be undone.") },
        confirmButton = {
          TextButton(
              onClick = {
                showDeleteDialog = false
                viewModel.deleteEntry(entryId)
              }
          ) {
            Text("Delete", color = MaterialTheme.colorScheme.error)
          }
        },
        dismissButton = {
          TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
        },
    )
  }

  Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
            title = {
              Text(
                  text = detailState.entry?.serviceName ?: "Details",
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
    when {
      detailState.isLoading -> {
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.Center,
        ) {
          CircularProgressIndicator(
              modifier = Modifier.padding(24.dp),
              color = MaterialTheme.colorScheme.primary,
          )
        }
      }
      detailState.entry != null -> {
        val entry = detailState.entry!!
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Spacer(modifier = Modifier.height(4.dp))
          DetailFieldCard(
              label = "Service",
              value = entry.serviceName,
              icon = Icons.Default.Business,
          )
          DetailFieldCard(
              label = "Username",
              value = entry.username,
              icon = Icons.Default.Person,
              onCopy = {
                copyToClipboard(context, entry.username, "Username")
                viewModel.onCopied("Username")
              },
          )
          DetailFieldCard(
              label = "Password hint",
              value = entry.password,
              icon = Icons.Default.Lightbulb,
              onCopy = {
                copyToClipboard(context, entry.password, "Password hint")
                viewModel.onCopied("Password hint")
              },
          )
          if (entry.notes.isNotBlank()) {
            DetailFieldCard(
                label = "Notes",
                value = entry.notes,
                icon = Icons.AutoMirrored.Filled.Notes,
                onCopy = {
                  copyToClipboard(context, entry.notes, "Notes")
                  viewModel.onCopied("Notes")
                },
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Button(
                onClick = { onEdit(entry.id) },
                modifier = Modifier.weight(1f).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
              Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
              Text("Edit")
            }
            OutlinedButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
              Icon(
                  Icons.Default.Delete,
                  contentDescription = null,
                  modifier = Modifier.padding(end = 6.dp),
                  tint = MaterialTheme.colorScheme.error,
              )
              Text("Delete", color = MaterialTheme.colorScheme.error)
            }
          }
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}

private fun copyToClipboard(context: Context, text: String, label: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
