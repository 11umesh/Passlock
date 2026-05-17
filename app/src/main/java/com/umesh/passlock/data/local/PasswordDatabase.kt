package com.umesh.passlock.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PasswordEntryEntity::class], version = 1, exportSchema = false)
abstract class PasswordDatabase : RoomDatabase() {
  abstract fun passwordEntryDao(): PasswordEntryDao

  companion object {
    private const val DATABASE_NAME = "passlock_vault.db"

    fun create(context: Context): PasswordDatabase =
        Room.databaseBuilder(context.applicationContext, PasswordDatabase::class.java, DATABASE_NAME)
            .build()
  }
}
