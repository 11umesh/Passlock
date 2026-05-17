package com.umesh.passlock.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umesh.passlock.repository.PasswordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LockUiState(
    val isFirstLaunch: Boolean = true,
    val isLoading: Boolean = true,
    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
    val unlockSuccess: Boolean = false,
)

class LockViewModel(private val repository: PasswordRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(LockUiState())
  val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      val isFirst = !repository.isMasterPasswordSet()
      _uiState.update { it.copy(isFirstLaunch = isFirst, isLoading = false) }
    }
  }

  fun clearError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  fun clearUnlockSuccess() {
    _uiState.update { it.copy(unlockSuccess = false) }
  }

  fun setupMasterPassword(password: String, confirmPassword: String) {
    if (password.isBlank()) {
      _uiState.update { it.copy(errorMessage = "Master password cannot be empty") }
      return
    }
    if (password != confirmPassword) {
      _uiState.update { it.copy(errorMessage = "Passwords do not match") }
      return
    }
    if (password.length < 8) {
      _uiState.update { it.copy(errorMessage = "Use at least 8 characters") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
      val result = repository.setupMasterPassword(password.toCharArray())
      _uiState.update {
        if (result.isSuccess) {
          it.copy(isProcessing = false, unlockSuccess = true, isFirstLaunch = false)
        } else {
          it.copy(
              isProcessing = false,
              errorMessage = result.exceptionOrNull()?.message ?: "Failed to set master password",
          )
        }
      }
    }
  }

  fun unlock(password: String) {
    if (password.isBlank()) {
      _uiState.update { it.copy(errorMessage = "Enter your master password") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
      val result = repository.unlock(password.toCharArray())
      _uiState.update {
        if (result.isSuccess) {
          it.copy(isProcessing = false, unlockSuccess = true)
        } else {
          val message =
              when (result.exceptionOrNull()) {
                is SecurityException -> "Incorrect master password"
                else -> result.exceptionOrNull()?.message ?: "Unlock failed"
              }
          it.copy(isProcessing = false, errorMessage = message)
        }
      }
    }
  }
}
