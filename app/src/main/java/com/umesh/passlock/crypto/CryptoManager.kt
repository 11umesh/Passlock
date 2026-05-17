package com.umesh.passlock.crypto

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Handles PBKDF2 key derivation and AES-GCM encryption for sensitive vault data.
 *
 * Master password is never stored; only a salt and hash of the derived key are persisted.
 * Each encrypted field uses its own 12-byte IV (packed into the entity [iv] column).
 */
class CryptoManager {

  data class EncryptedData(val ciphertext: ByteArray, val iv: ByteArray)

  /** Three 12-byte GCM IVs concatenated: username || password || notes. */
  data class PackedIv(
      val usernameIv: ByteArray,
      val passwordIv: ByteArray,
      val notesIv: ByteArray,
  ) {
    fun toByteArray(): ByteArray = usernameIv + passwordIv + notesIv

    companion object {
      const val IV_LENGTH = 12
      const val PACKED_LENGTH = IV_LENGTH * 3

      fun fromByteArray(bytes: ByteArray): PackedIv {
        require(bytes.size == PACKED_LENGTH) {
          "Expected $PACKED_LENGTH bytes for packed IV, got ${bytes.size}"
        }
        return PackedIv(
            usernameIv = bytes.copyOfRange(0, IV_LENGTH),
            passwordIv = bytes.copyOfRange(IV_LENGTH, IV_LENGTH * 2),
            notesIv = bytes.copyOfRange(IV_LENGTH * 2, PACKED_LENGTH),
        )
      }
    }
  }

  /** Generates a random 16-byte salt for PBKDF2. */
  fun generateSalt(): ByteArray {
    val salt = ByteArray(SALT_LENGTH)
    SecureRandom().nextBytes(salt)
    return salt
  }

  /**
   * Derives a 256-bit AES key from the master password using PBKDF2-HMAC-SHA256.
   * High iteration count slows offline brute-force attacks.
   */
  fun deriveKey(masterPassword: CharArray, salt: ByteArray): SecretKey {
    val spec = PBEKeySpec(masterPassword, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
    val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
    val keyBytes = factory.generateSecret(spec).encoded
    return SecretKeySpec(keyBytes, AES_ALGORITHM)
  }

  /** SHA-256 hash of derived key bytes for master-password verification (not the password itself). */
  fun hashDerivedKey(key: SecretKey): ByteArray {
    return MessageDigest.getInstance("SHA-256").digest(key.encoded)
  }

  fun verifyDerivedKey(key: SecretKey, storedHash: ByteArray): Boolean {
    val computed = hashDerivedKey(key)
    return MessageDigest.isEqual(computed, storedHash)
  }

  /**
   * Encrypts plaintext with AES-GCM. A fresh random IV is generated per call —
   * never reuse the same (key, IV) pair with GCM.
   */
  fun encrypt(plaintext: String, key: SecretKey): EncryptedData {
    val iv = ByteArray(GCM_IV_LENGTH)
    SecureRandom().nextBytes(iv)
    val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
    val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
    return EncryptedData(ciphertext, iv)
  }

  /** Decrypts AES-GCM ciphertext using the provided IV. */
  fun decrypt(ciphertext: ByteArray, key: SecretKey, iv: ByteArray): String {
    val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
    cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
    val plaintext = cipher.doFinal(ciphertext)
    return String(plaintext, Charsets.UTF_8)
  }

  companion object {
    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val AES_ALGORITHM = "AES"
    private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
    private const val PBKDF2_ITERATIONS = 310_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH = 16
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH_BITS = 128
  }
}
