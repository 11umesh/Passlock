package com.umesh.passlock.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.umesh.passlock.repository.PasswordRepository
import com.umesh.passlock.ui.entry.EntryViewModel
import com.umesh.passlock.ui.home.HomeViewModel
import com.umesh.passlock.ui.lock.LockViewModel

class ViewModelFactory(private val repository: PasswordRepository) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return when {
      modelClass.isAssignableFrom(LockViewModel::class.java) -> LockViewModel(repository) as T
      modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(repository) as T
      modelClass.isAssignableFrom(EntryViewModel::class.java) -> EntryViewModel(repository) as T
      else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
  }
}
