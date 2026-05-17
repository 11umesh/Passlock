package com.umesh.passlock.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for password entries.
 *
 * [serviceName] is stored in plaintext for search.
 * Username, password, and notes are AES-GCM encrypted (separate ciphertext per field).
 * [iv] stores three 12-byte IVs packed together (see [com.umesh.passlock.crypto.CryptoManager.PackedIv]).
 */
@Entity(tableName = "password_entries")
data class PasswordEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serviceName: String,
    val usernameEncrypted: ByteArray,
    val passwordEncrypted: ByteArray,
    val notesEncrypted: ByteArray,
    val iv: ByteArray,
    val createdAt: Long,
    val updatedAt: Long,
) {
  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (javaClass != other?.javaClass) return false
    other as PasswordEntryEntity
    return id == other.id &&
        serviceName == other.serviceName &&
        usernameEncrypted.contentEquals(other.usernameEncrypted) &&
        passwordEncrypted.contentEquals(other.passwordEncrypted) &&
        notesEncrypted.contentEquals(other.notesEncrypted) &&
        iv.contentEquals(other.iv) &&
        createdAt == other.createdAt &&
        updatedAt == other.updatedAt
  }

  override fun hashCode(): Int {
    var result = id.hashCode()
    result = 31 * result + serviceName.hashCode()
    result = 31 * result + usernameEncrypted.contentHashCode()
    result = 31 * result + passwordEncrypted.contentHashCode()
    result = 31 * result + notesEncrypted.contentHashCode()
    result = 31 * result + iv.contentHashCode()
    result = 31 * result + createdAt.hashCode()
    result = 31 * result + updatedAt.hashCode()
    return result
  }
}
