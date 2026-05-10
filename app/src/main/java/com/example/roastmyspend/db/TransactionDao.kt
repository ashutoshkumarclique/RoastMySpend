package com.example.roastmyspend.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Query("SELECT * FROM transactions ORDER BY importedAt DESC")
    suspend fun getAll(): List<TransactionEntity>

    @Query("SELECT smsId FROM transactions WHERE smsId IS NOT NULL")
    suspend fun getStoredSmsIds(): List<String>
}
