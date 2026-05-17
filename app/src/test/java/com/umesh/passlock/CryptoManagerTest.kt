package com.umesh.passlock

import com.umesh.passlock.crypto.CryptoManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CryptoManagerTest {

  private val crypto = CryptoManager()

  @Test
  fun encryptDecrypt_roundTrip() {
    val salt = crypto.generateSalt()
    val key = crypto.deriveKey("master-password".toCharArray(), salt)
    val encrypted = crypto.encrypt("secret-value", key)
    val decrypted = crypto.decrypt(encrypted.ciphertext, key, encrypted.iv)
    assertEquals("secret-value", decrypted)
  }

  @Test
  fun decrypt_wrongKey_fails() {
    val salt = crypto.generateSalt()
    val key1 = crypto.deriveKey("password-one".toCharArray(), salt)
    val key2 = crypto.deriveKey("password-two".toCharArray(), salt)
    val encrypted = crypto.encrypt("data", key1)
    try {
      crypto.decrypt(encrypted.ciphertext, key2, encrypted.iv)
      assertFalse("Expected decryption to fail with wrong key", true)
    } catch (e: Exception) {
      assertTrue(e is javax.crypto.AEADBadTagException || e.cause is javax.crypto.AEADBadTagException)
    }
  }

  @Test
  fun deriveKey_differentSalts_produceDifferentKeys() {
    val salt1 = crypto.generateSalt()
    val salt2 = crypto.generateSalt()
    val key1 = crypto.deriveKey("same-password".toCharArray(), salt1)
    val key2 = crypto.deriveKey("same-password".toCharArray(), salt2)
    assertFalse(key1.encoded.contentEquals(key2.encoded))
  }

  @Test
  fun hashDerivedKey_isDeterministic() {
    val salt = crypto.generateSalt()
    val key = crypto.deriveKey("test".toCharArray(), salt)
    val hash1 = crypto.hashDerivedKey(key)
    val hash2 = crypto.hashDerivedKey(key)
    assertTrue(hash1.contentEquals(hash2))
    assertNotEquals(0, hash1.size)
  }

  @Test
  fun packedIv_roundTrip() {
    val packed =
        CryptoManager.PackedIv(
            usernameIv = ByteArray(12) { 1 },
            passwordIv = ByteArray(12) { 2 },
            notesIv = ByteArray(12) { 3 },
        )
    val bytes = packed.toByteArray()
    val restored = CryptoManager.PackedIv.fromByteArray(bytes)
    assertTrue(packed.usernameIv.contentEquals(restored.usernameIv))
    assertTrue(packed.passwordIv.contentEquals(restored.passwordIv))
    assertTrue(packed.notesIv.contentEquals(restored.notesIv))
  }
}
