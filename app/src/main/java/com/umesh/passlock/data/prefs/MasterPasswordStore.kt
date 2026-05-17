package com.umesh.passlock.data.prefs

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.masterPasswordDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "master_password_prefs")

/** Persists salt and derived-key hash only — never the master password. */
class MasterPasswordStore(private val context: Context) {

  suspend fun isMasterPasswordSet(): Boolean {
    val prefs = context.masterPasswordDataStore.data.first()
    return prefs[SALT_KEY] != null && prefs[HASH_KEY] != null
  }

  suspend fun saveMasterPasswordData(salt: ByteArray, derivedKeyHash: ByteArray) {
    context.masterPasswordDataStore.edit { prefs ->
      prefs[SALT_KEY] = Base64.encodeToString(salt, Base64.NO_WRAP)
      prefs[HASH_KEY] = Base64.encodeToString(derivedKeyHash, Base64.NO_WRAP)
    }
  }

  suspend fun getSalt(): ByteArray? {
    val encoded = context.masterPasswordDataStore.data.map { it[SALT_KEY] }.first() ?: return null
    return Base64.decode(encoded, Base64.NO_WRAP)
  }

  suspend fun getDerivedKeyHash(): ByteArray? {
    val encoded = context.masterPasswordDataStore.data.map { it[HASH_KEY] }.first() ?: return null
    return Base64.decode(encoded, Base64.NO_WRAP)
  }

  companion object {
    private val SALT_KEY = stringPreferencesKey("salt")
    private val HASH_KEY = stringPreferencesKey("derived_key_hash")
  }
}
