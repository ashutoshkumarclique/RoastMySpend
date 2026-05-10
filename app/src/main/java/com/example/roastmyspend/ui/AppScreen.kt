package com.example.roastmyspend.ui

sealed interface AppScreen {
    object Home : AppScreen
    object SmsScan : AppScreen
    object Ocr : AppScreen
    object WeeklyDamageReport : AppScreen
}
