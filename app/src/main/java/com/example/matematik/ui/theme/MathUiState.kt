package com.example.matematik.ui

import com.example.matematik.data.CalculationHistoryItem
import com.example.matematik.data.ClassifierState
import com.example.matematik.domain.ParseResult

data class MathUiState(
    val expressionInput: String = "(18 + 6) / 4",
    val quickSymbols: List<String> = listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "+", "-", "*", "/", "(", ")"),
    val classifierState: ClassifierState = ClassifierState.ModelMissing,
    val parseResult: ParseResult? = null,
    val history: List<CalculationHistoryItem> = emptyList(),
    val selectedTab: Int = 0
)