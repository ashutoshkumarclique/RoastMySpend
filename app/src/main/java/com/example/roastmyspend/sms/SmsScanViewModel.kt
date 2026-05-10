package com.example.roastmyspend.sms

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.roastmyspend.model.SmsMessage
import com.example.roastmyspend.model.Transaction
import com.example.roastmyspend.parser.SmsTransactionParser
import com.example.roastmyspend.parser.SmsParseResult
import com.example.roastmyspend.repository.TransactionRepository
import kotlinx.coroutines.launch

sealed interface SmsScanUiState {
    object Idle : SmsScanUiState
    object Loading : SmsScanUiState
    object PermissionDenied : SmsScanUiState
    object PermissionPermanentlyDenied : SmsScanUiState
    data class Success(
        val acceptedTransactions: List<Transaction>,
        val reviewNeededTransactions: List<Transaction>,
        val stats: SmsParseResult
    ) : SmsScanUiState
    data class Error(val message: String) : SmsScanUiState
}

class SmsScanViewModel : ViewModel() {
    var uiState: SmsScanUiState by mutableStateOf(SmsScanUiState.Idle)
        private set

    fun scanSmsTransactions(context: Context) {
        if (uiState is SmsScanUiState.Loading) return

        uiState = SmsScanUiState.Loading

        viewModelScope.launch {
            try {
                val messages = querySmsInbox(context)
                val result = SmsTransactionParser.parse(messages)
                Log.d(
                    "RoastDebug",
                    "SMS scan totals scanned=${result.scannedCount} senderFiltered=${result.senderFilteredCount} keywordFiltered=${result.keywordFilteredCount} parsed=${result.parsedCount} rejected=${result.rejectedCount} review=${result.reviewCount}"
                )
                val allTransactions = result.acceptedTransactions + result.reviewNeededTransactions
                TransactionRepository(context).saveTransactions(allTransactions)
                uiState = SmsScanUiState.Success(
                    acceptedTransactions = result.acceptedTransactions,
                    reviewNeededTransactions = result.reviewNeededTransactions,
                    stats = result
                )
            } catch (cause: Exception) {
                uiState = SmsScanUiState.Error("Unable to scan SMS transactions: ${cause.message}")
            }
        }
    }

    private fun querySmsInbox(context: Context): List<SmsMessage> {
        val thirtyDaysAgo = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        val inboxUri = Uri.parse("content://sms/inbox")
        val projection = arrayOf("_id", "address", "body", "date")
        val selection = "date >= ?"
        val selectionArgs = arrayOf(thirtyDaysAgo.toString())
        val sortOrder = "date DESC"

        val messages = mutableListOf<SmsMessage>()
        val cursor = context.contentResolver.query(
            inboxUri,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )

        cursor?.use {
            val idIndex = cursor.getColumnIndex("_id")
            val addressIndex = cursor.getColumnIndex("address")
            val bodyIndex = cursor.getColumnIndex("body")
            val dateIndex = cursor.getColumnIndex("date")

            while (cursor.moveToNext()) {
                val id = if (idIndex >= 0) cursor.getString(idIndex) else null
                val sender = if (addressIndex >= 0) cursor.getString(addressIndex).orEmpty() else "Unknown"
                val body = if (bodyIndex >= 0) cursor.getString(bodyIndex).orEmpty() else ""
                val timestamp = if (dateIndex >= 0) cursor.getLong(dateIndex) else null

                if (body.isNotBlank()) {
                    messages.add(
                        SmsMessage(
                            id = id,
                            sender = sender,
                            body = body,
                            timestamp = timestamp
                        )
                    )
                }
            }
        }

        if (messages.isEmpty()) {
            Log.d("RoastDebug", "SMS inbox query returned 0 messages from last 30 days with selection date >= $thirtyDaysAgo")
        } else {
            val oldest = messages.minOfOrNull { it.timestamp ?: Long.MAX_VALUE }
            val newest = messages.maxOfOrNull { it.timestamp ?: 0L }
            Log.d(
                "RoastDebug",
                "SMS inbox query counted=${messages.size} oldest=$oldest newest=$newest threshold=$thirtyDaysAgo"
            )
        }

        return messages
    }

    fun setPermissionDenied() {
        uiState = SmsScanUiState.PermissionDenied
    }

    fun setPermissionPermanentlyDenied() {
        uiState = SmsScanUiState.PermissionPermanentlyDenied
    }
}
