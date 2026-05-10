package com.example.roastmyspend.repository

import android.content.Context
import com.example.roastmyspend.db.AppDatabase
import com.example.roastmyspend.db.TransactionEntity
import com.example.roastmyspend.model.Transaction

class TransactionRepository(context: Context) {
    private val dao = AppDatabase.getInstance(context).transactionDao()

    suspend fun saveTransactions(transactions: List<Transaction>) {
        dao.insertAll(transactions.map { it.toEntity() })
    }

    suspend fun getAllTransactions(): List<Transaction> {
        return dao.getAll().map { it.toModel() }
    }

    suspend fun getTransactionsForLastWeek(): List<Transaction> {
        val oneWeekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        return dao.getAll().map { it.toModel() }.filter { (it.timestamp ?: 0) >= oneWeekAgo }
    }
}

private fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        sourceAppOrBank = sourceAppOrBank,
        merchant = merchant,
        amount = amount,
        transactionId = transactionId,
        category = category,
        rawText = rawText,
        timestamp = timestamp,
        importedAt = importedAt ?: System.currentTimeMillis(),
        smsId = smsId,
        lowConfidence = lowConfidence
    )
}
