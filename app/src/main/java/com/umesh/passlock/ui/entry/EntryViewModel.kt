package com.umesh.passlock.ui.entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umesh.passlock.domain.model.PasswordEntry
import com.umesh.passlock.repository.PasswordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EntryFormState(
    val serviceName: String = "",
    val username: String = "",
    val password: String = "",
    val notes: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null,
)

data class EntryDetailState(
    val entry: PasswordEntry? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val deleteSuccess: Boolean = false,
    val copyMessage: String? = null,
)

class EntryViewModel(private val repository: PasswordRepository) : ViewModel() {

  private val _formState = MutableStateFlow(EntryFormState())
  val formState: StateFlow<EntryFormState> = _formState.asStateFlow()

  private val _detailState = MutableStateFlow(EntryDetailState())
  val detailState: StateFlow<EntryDetailState> = _detailState.asStateFlow()

  private var editingEntryId: Long? = null
  private var loadedCreatedAt: Long = 0L

  fun resetForm() {
    editingEntryId = null
    loadedCreatedAt = 0L
    _formState.value = EntryFormState()
  }

  fun loadForEdit(entryId: Long) {
    editingEntryId = entryId
    viewModelScope.launch {
      _formState.update { it.copy(isLoading = true, errorMessage = null) }
      val result = repository.getEntry(entryId)
      _formState.update {
        if (result.isSuccess) {
          val entry = result.getOrThrow()
          loadedCreatedAt = entry.createdAt
          it.copy(
              serviceName = entry.serviceName,
              username = entry.username,
              password = entry.password,
              notes = entry.notes,
              isLoading = false,
          )
        } else {
          it.copy(
              isLoading = false,
              errorMessage = result.exceptionOrNull()?.message ?: "Unable to load entry",
          )
        }
      }
    }
  }

  fun loadDetail(entryId: Long) {
    viewModelScope.launch {
      _detailState.update { it.copy(isLoading = true, errorMessage = null, deleteSuccess = false) }
      val result = repository.getEntry(entryId)
      _detailState.update {
        if (result.isSuccess) {
          it.copy(entry = result.getOrThrow(), isLoading = false)
        } else {
          it.copy(
              isLoading = false,
              errorMessage = result.exceptionOrNull()?.message ?: "Unable to read entry",
          )
        }
      }
    }
  }

  fun updateServiceName(value: String) {
    _formState.update { it.copy(serviceName = value) }
  }

  fun updateUsername(value: String) {
    _formState.update { it.copy(username = value) }
  }

  fun updatePassword(value: String) {
    _formState.update { it.copy(password = value) }
  }

  fun updateNotes(value: String) {
    _formState.update { it.copy(notes = value) }
  }

  fun clearFormError() {
    _formState.update { it.copy(errorMessage = null) }
  }

  fun clearSaveSuccess() {
    _formState.update { it.copy(saveSuccess = false) }
  }

  fun clearDetailError() {
    _detailState.update { it.copy(errorMessage = null) }
  }

  fun clearCopyMessage() {
    _detailState.update { it.copy(copyMessage = null) }
  }

  fun clearDeleteSuccess() {
    _detailState.update { it.copy(deleteSuccess = false) }
  }

  fun saveEntry() {
    val state = _formState.value
    if (state.serviceName.isBlank()) {
      _formState.update { it.copy(errorMessage = "Service name is required") }
      return
    }
    if (state.username.isBlank()) {
      _formState.update { it.copy(errorMessage = "Username is required") }
      return
    }
    if (state.password.isBlank()) {
      _formState.update { it.copy(errorMessage = "Password hint is required") }
      return
    }

    viewModelScope.launch {
      _formState.update { it.copy(isSaving = true, errorMessage = null) }
      val result =
          if (editingEntryId == null) {
            repository.insertEntry(
                serviceName = state.serviceName,
                username = state.username,
                password = state.password,
                notes = state.notes,
            ).map { }
          } else {
            repository.updateEntry(
                PasswordEntry(
                    id = editingEntryId!!,
                    serviceName = state.serviceName,
                    username = state.username,
                    password = state.password,
                    notes = state.notes,
                    createdAt = loadedCreatedAt,
                    updatedAt = System.currentTimeMillis(),
                )
            )
          }
      _formState.update {
        if (result.isSuccess) {
          it.copy(isSaving = false, saveSuccess = true)
        } else {
          it.copy(
              isSaving = false,
              errorMessage = result.exceptionOrNull()?.message ?: "Failed to save entry",
          )
        }
      }
    }
  }

  fun deleteEntry(entryId: Long) {
    viewModelScope.launch {
      val result = repository.deleteEntry(entryId)
      _detailState.update {
        if (result.isSuccess) {
          it.copy(deleteSuccess = true)
        } else {
          it.copy(errorMessage = result.exceptionOrNull()?.message ?: "Failed to delete entry")
        }
      }
    }
  }

  fun onCopied(label: String) {
    _detailState.update { it.copy(copyMessage = "$label copied to clipboard") }
  }
}
