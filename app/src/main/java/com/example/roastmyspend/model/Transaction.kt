package com.example.roastmyspend.model

/**
 * Simple transaction model for parsed data.
 */
data class Transaction(
    val id: String,
    val sourceAppOrBank: String? = null,
    val merchant: String,
    val amount: String,
    val transactionId: String? = null,
    val category: String,
    val rawText: String,
    val timestamp: Long? = null,
    val importedAt: Long? = null,
    val smsId: String? = null,
    val lowConfidence: Boolean = false,
)
