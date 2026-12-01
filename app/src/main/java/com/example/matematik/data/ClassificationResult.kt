package com.example.matematik.data

data class SymbolPrediction(
    val label: String,
    val confidence: Float
)

sealed class ClassifierState {
    object ModelMissing : ClassifierState()
    data class Ready(val predictions: List<SymbolPrediction>) : ClassifierState()
    data class Error(val message: String) : ClassifierState()
}