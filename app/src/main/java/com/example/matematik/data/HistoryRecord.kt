package com.example.matematik.data

data class CalculationHistoryItem(
    val id: Long,
    val rawExpression: String,
    val verifiedExpression: String,
    val resultText: String,
    val stepCount: Int,
    val timestampMillis: Long
)