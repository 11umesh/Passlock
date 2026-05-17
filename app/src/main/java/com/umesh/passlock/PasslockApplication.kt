package com.umesh.passlock

import android.app.Application
import com.umesh.passlock.crypto.CryptoManager
import com.umesh.passlock.data.local.PasswordDatabase
import com.umesh.passlock.data.prefs.MasterPasswordStore
import com.umesh.passlock.domain.SessionManager
import com.umesh.passlock.repository.PasswordRepository

class PasslockApplication : Application() {

  val sessionManager: SessionManager by lazy { SessionManager() }

  val passwordRepository: PasswordRepository by lazy {
    PasswordRepository(
        database = PasswordDatabase.create(this),
        masterPasswordStore = MasterPasswordStore(this),
        sessionManager = sessionManager,
        cryptoManager = CryptoManager(),
    )
  }
}
