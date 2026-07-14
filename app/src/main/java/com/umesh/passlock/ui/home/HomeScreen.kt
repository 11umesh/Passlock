package com.umesh.passlock.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.umesh.passlock.ui.components.EmptyState
import com.umesh.passlock.ui.components.EntryCard
import com.umesh.passlock.ui.components.IconTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAddEntry: () -> Unit,
    onEntryClick: (Long) -> Unit,
    onPrivacyClick: () -> Unit = {},
    onLock: () -> Unit = {},
) {
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val entries by viewModel.entries.collectAsStateWithLifecycle()

  Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
            title = {
              Text(
                  text = "My Vault",
                  fontWeight = FontWeight.Bold,
              )
            },
            actions = {
              IconButton(onClick = onPrivacyClick) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Privacy policy",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              IconButton(onClick = onLock) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock vault",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
        )
      },
      floatingActionButton = {
        FloatingActionButton(
            onClick = onAddEntry,
            containerColor = MaterialTheme.colorScheme.primary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
        ) {
          Icon(
              Icons.Default.Add,
              contentDescription = "Add entry",
              tint = MaterialTheme.colorScheme.onPrimary,
          )
        }
      },
  ) { padding ->
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        IconTextField(
            value = searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            label = "Search by service",
            leadingIcon = Icons.Default.Search,
            modifier = Modifier.fillMaxWidth(),
        )
      }
      if (entries.isEmpty()) {
        item {
          EmptyState(
              icon = Icons.Outlined.Inbox,
              title = if (searchQuery.isBlank()) "No entries yet" else "No results found",
              subtitle =
                  if (searchQuery.isBlank()) {
                    "Tap + to save your first password"
                  } else {
                    "Try a different search term"
                  },
              modifier = Modifier.fillMaxWidth(),
          )
        }
      } else {
        items(entries, key = { it.id }) { entry ->
          EntryCard(entry = entry, onClick = { onEntryClick(entry.id) })
        }
      }
    }
  }
}
