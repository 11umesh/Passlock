package com.umesh.passlock.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umesh.passlock.domain.model.PasswordEntryListItem
import com.umesh.passlock.repository.PasswordRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repository: PasswordRepository) : ViewModel() {

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  val entries: StateFlow<List<PasswordEntryListItem>> =
      _searchQuery
          .flatMapLatest { query -> repository.observeEntries(query) }
          .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
  }
}
