package com.example.matematik.domain

data class SolutionStep(
    val stepNumber: Int,
    val title: String,
    val detail: String,
    val snapshot: String
)

sealed class ParseResult {
    data class Success(
        val expression: String,
        val result: Double,
        val formattedResult: String,
        val steps: List<SolutionStep>
    ) : ParseResult()

    data class Error(
        val expression: String,
        val message: String
    ) : ParseResult()
}