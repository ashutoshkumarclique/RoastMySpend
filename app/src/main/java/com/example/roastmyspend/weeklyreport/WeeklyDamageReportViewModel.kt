package com.example.roastmyspend.weeklyreport

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.roastmyspend.model.DamageReport
import com.example.roastmyspend.model.Transaction
import com.example.roastmyspend.repository.TransactionRepository
import com.example.roastmyspend.roast.RoastEngine
import kotlinx.coroutines.launch

sealed interface WeeklyReportUiState {
    object Loading : WeeklyReportUiState
    data class Success(val report: DamageReport) : WeeklyReportUiState
    data class Error(val message: String) : WeeklyReportUiState
    object NoData : WeeklyReportUiState
}

class WeeklyDamageReportViewModel : ViewModel() {
    var uiState: WeeklyReportUiState by mutableStateOf(WeeklyReportUiState.Loading)
        private set

    fun loadWeeklyReport(context: Context) {
        uiState = WeeklyReportUiState.Loading

        viewModelScope.launch {
            try {
                val transactions = TransactionRepository(context).getTransactionsForLastWeek()

                if (transactions.isEmpty()) {
                    uiState = WeeklyReportUiState.NoData
                    return@launch
                }

                val report = calculateDamageReport(transactions)
                uiState = WeeklyReportUiState.Success(report)
            } catch (e: Exception) {
                uiState = WeeklyReportUiState.Error("Failed to load report: ${e.message}")
            }
        }
    }

    private fun calculateDamageReport(transactions: List<Transaction>): DamageReport {
        val totalSpending = transactions.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }

        val categoryTotals = transactions
            .groupBy { it.category }
            .mapValues { (_, txns) ->
                txns.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
            }
            .entries
            .sortedByDescending { it.value }
            .associate { it.key to it.value }

        val categoryCounts = transactions
            .groupBy { it.category }
            .mapValues { (_, txns) -> txns.size }

        val categoryPercentages = categoryTotals.mapValues { (_, total) ->
            if (totalSpending > 0) (total / totalSpending) * 100 else 0.0
        }

        val topCategory = categoryTotals.maxByOrNull { it.value }?.key ?: "Other"

        val merchantTotals = transactions
            .groupBy { it.merchant }
            .mapValues { (_, txns) ->
                txns.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
            }
        val topMerchant = merchantTotals.maxByOrNull { it.value }?.key ?: "Unknown"

        val damageLevel = when {
            totalSpending >= 50000 -> "Dangerous"
            totalSpending >= 25000 -> "High"
            totalSpending >= 10000 -> "Medium"
            totalSpending >= 5000 -> "Low"
            else -> "Minimal"
        }

        val shareHeadline = when (damageLevel) {
            "Dangerous" -> "Your wallet is on fire."
            "High" -> "This week had serious damage."
            "Medium" -> "You're in the red, but aware."
            "Low" -> "A cautious slide into spend mode."
            else -> "Nice restraint. Keep it going."
        }

        val roastEngine = RoastEngine()
        val (personalityTitle, roastLines) = roastEngine.generateRoast(
            totalSpending,
            categoryTotals,
            categoryCounts,
            topCategory,
            topMerchant
        )

        return DamageReport(
            totalSpending = totalSpending,
            damageLevel = damageLevel,
            shareHeadline = shareHeadline,
            categoryTotals = categoryTotals,
            categoryCounts = categoryCounts,
            categoryPercentages = categoryPercentages,
            topCategory = topCategory,
            topMerchant = topMerchant,
            personalityTitle = personalityTitle,
            roastLines = roastLines
        )
    }
}