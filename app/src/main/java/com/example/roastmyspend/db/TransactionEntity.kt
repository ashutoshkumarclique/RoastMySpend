package com.example.roastmyspend.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.roastmyspend.model.Transaction

@Entity(
    tableName = "transactions",
    indices = [Index(value = ["smsId"], unique = true)]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val sourceAppOrBank: String? = null,
    val merchant: String,
    val amount: String,
    val transactionId: String? = null,
    val category: String,
    val rawText: String,
    val timestamp: Long? = null,
    val importedAt: Long,
    val smsId: String?,
    val lowConfidence: Boolean = false
) {
    fun toModel(): Transaction {
        return Transaction(
            id = id,
            sourceAppOrBank = sourceAppOrBank,
            merchant = merchant,
            amount = amount,
            transactionId = transactionId,
            category = category,
            rawText = rawText,
            timestamp = timestamp,
            importedAt = importedAt,
            smsId = smsId,
            lowConfidence = lowConfidence
        )
    }
}
