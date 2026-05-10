package com.example.roastmyspend.model

/**
 * Simple SMS message model used for filtering payment-related SMS entries.
 */
data class SmsMessage(
    val id: String? = null,
    val sender: String,
    val body: String,
    val timestamp: Long? = null,
)
