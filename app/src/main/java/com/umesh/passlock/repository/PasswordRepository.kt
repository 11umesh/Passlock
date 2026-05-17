package com.umesh.passlock.repository

import com.umesh.passlock.crypto.CryptoManager
import com.umesh.passlock.data.local.PasswordDatabase
import com.umesh.passlock.data.local.PasswordEntryEntity
import com.umesh.passlock.data.prefs.MasterPasswordStore
import com.umesh.passlock.domain.SessionManager
import com.umesh.passlock.domain.model.PasswordEntry
import com.umesh.passlock.domain.model.PasswordEntryListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class PasswordRepository(
    private val database: PasswordDatabase,
    private val masterPasswordStore: MasterPasswordStore,
    private val sessionManager: SessionManager,
    private val cryptoManager: CryptoManager = CryptoManager(),
) {
  private val dao = database.passwordEntryDao()

  suspend fun isMasterPasswordSet(): Boolean = masterPasswordStore.isMasterPasswordSet()

  suspend fun setupMasterPassword(masterPassword: CharArray): Result<Unit> =
      withContext(Dispatchers.IO) {
        try {
          val salt = cryptoManager.generateSalt()
          val key = cryptoManager.deriveKey(masterPassword, salt)
          val hash = cryptoManager.hashDerivedKey(key)
          masterPasswordStore.saveMasterPasswordData(salt, hash)
          sessionManager.setKey(key)
          Result.success(Unit)
        } catch (e: Exception) {
          Result.failure(e)
        }
      }

  suspend fun unlock(masterPassword: CharArray): Result<Unit> =
      withContext(Dispatchers.IO) {
        try {
          val salt =
              masterPasswordStore.getSalt()
                  ?: return@withContext Result.failure(IllegalStateException("Master password not configured"))
          val storedHash =
              masterPasswordStore.getDerivedKeyHash()
                  ?: return@withContext Result.failure(IllegalStateException("Master password not configured"))
          val key = cryptoManager.deriveKey(masterPassword, salt)
          if (!cryptoManager.verifyDerivedKey(key, storedHash)) {
            return@withContext Result.failure(SecurityException("Incorrect master password"))
          }
          sessionManager.setKey(key)
          Result.success(Unit)
        } catch (e: Exception) {
          Result.failure(e)
        }
      }

  fun lock() {
    sessionManager.lock()
  }

  fun observeEntries(searchQuery: String): Flow<List<PasswordEntryListItem>> {
    val flow =
        if (searchQuery.isBlank()) {
          dao.getAll()
        } else {
          dao.searchByServiceName(searchQuery.trim())
        }
    return flow.map { entities -> entities.mapNotNull { entity -> entity.toListItemOrNull() } }
  }

  suspend fun getEntry(id: Long): Result<PasswordEntry> =
      withContext(Dispatchers.IO) {
        try {
          val entity =
              dao.getById(id) ?: return@withContext Result.failure(NoSuchElementException("Entry not found"))
          Result.success(entity.toPasswordEntry())
        } catch (e: Exception) {
          Result.failure(e)
        }
      }

  suspend fun insertEntry(
      serviceName: String,
      username: String,
      password: String,
      notes: String,
  ): Result<Long> =
      withContext(Dispatchers.IO) {
        try {
          val now = System.currentTimeMillis()
          val entity = encryptFields(serviceName, username, password, notes, now, now, id = 0)
          val id = dao.insert(entity)
          Result.success(id)
        } catch (e: Exception) {
          Result.failure(e)
        }
      }

  suspend fun updateEntry(entry: PasswordEntry): Result<Unit> =
      withContext(Dispatchers.IO) {
        try {
          val now = System.currentTimeMillis()
          val entity =
              encryptFields(
                  entry.serviceName,
                  entry.username,
                  entry.password,
                  entry.notes,
                  entry.createdAt,
                  now,
                  entry.id,
              )
          dao.update(entity)
          Result.success(Unit)
        } catch (e: Exception) {
          Result.failure(e)
        }
      }

  suspend fun deleteEntry(id: Long): Result<Unit> =
      withContext(Dispatchers.IO) {
        try {
          val entity =
              dao.getById(id) ?: return@withContext Result.failure(NoSuchElementException("Entry not found"))
          dao.delete(entity)
          Result.success(Unit)
        } catch (e: Exception) {
          Result.failure(e)
        }
      }

  private fun encryptFields(
      serviceName: String,
      username: String,
      password: String,
      notes: String,
      createdAt: Long,
      updatedAt: Long,
      id: Long,
  ): PasswordEntryEntity {
    val key = sessionManager.getKey()
    val encUsername = cryptoManager.encrypt(username, key)
    val encPassword = cryptoManager.encrypt(password, key)
    val encNotes = cryptoManager.encrypt(notes, key)
    val packedIv =
        CryptoManager.PackedIv(
            usernameIv = encUsername.iv,
            passwordIv = encPassword.iv,
            notesIv = encNotes.iv,
        )
    return PasswordEntryEntity(
        id = id,
        serviceName = serviceName.trim(),
        usernameEncrypted = encUsername.ciphertext,
        passwordEncrypted = encPassword.ciphertext,
        notesEncrypted = encNotes.ciphertext,
        iv = packedIv.toByteArray(),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
  }

  private fun PasswordEntryEntity.toPasswordEntry(): PasswordEntry {
    val key = sessionManager.getKey()
    val ivs = CryptoManager.PackedIv.fromByteArray(iv)
    return PasswordEntry(
        id = id,
        serviceName = serviceName,
        username = cryptoManager.decrypt(usernameEncrypted, key, ivs.usernameIv),
        password = cryptoManager.decrypt(passwordEncrypted, key, ivs.passwordIv),
        notes = cryptoManager.decrypt(notesEncrypted, key, ivs.notesIv),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
  }

  private fun PasswordEntryEntity.toListItemOrNull(): PasswordEntryListItem? {
    return try {
      val key = sessionManager.getKey()
      val ivs = CryptoManager.PackedIv.fromByteArray(iv)
      PasswordEntryListItem(
          id = id,
          serviceName = serviceName,
          username = cryptoManager.decrypt(usernameEncrypted, key, ivs.usernameIv),
          updatedAt = updatedAt,
      )
    } catch (_: Exception) {
      null
    }
  }
}
