package com.umesh.passlock.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordEntryDao {
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  fun insert(entry: PasswordEntryEntity): Long

  @Update fun update(entry: PasswordEntryEntity): Int

  @Delete fun delete(entry: PasswordEntryEntity): Int

  @Query("SELECT * FROM password_entries ORDER BY serviceName ASC")
  fun getAll(): Flow<List<PasswordEntryEntity>>

  @Query(
      "SELECT * FROM password_entries WHERE serviceName LIKE '%' || :query || '%' ORDER BY serviceName ASC"
  )
  fun searchByServiceName(query: String): Flow<List<PasswordEntryEntity>>

  @Query("SELECT * FROM password_entries WHERE id = :id")
  fun getById(id: Long): PasswordEntryEntity?
}
