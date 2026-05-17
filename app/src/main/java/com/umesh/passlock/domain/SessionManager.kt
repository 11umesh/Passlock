package com.umesh.passlock.domain

import javax.crypto.SecretKey

/** Holds the derived encryption key in memory while the vault is unlocked. */
class SessionManager {
  @Volatile private var encryptionKey: SecretKey? = null

  fun isUnlocked(): Boolean = encryptionKey != null

  fun setKey(key: SecretKey) {
    encryptionKey = key
  }

  fun getKey(): SecretKey =
      encryptionKey ?: throw IllegalStateException("Vault is locked. Unlock with master password first.")

  fun lock() {
    encryptionKey = null
  }
}
