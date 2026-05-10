package com.example.roastmyspend.model

data class DamageReport(
    val totalSpending: Double,
    val damageLevel: String,
    val shareHeadline: String,
    val categoryTotals: Map<String, Double>,
    val categoryCounts: Map<String, Int>,
    val categoryPercentages: Map<String, Double>,
    val topCategory: String,
    val topMerchant: String,
    val personalityTitle: String,
    val roastLines: List<String>
)