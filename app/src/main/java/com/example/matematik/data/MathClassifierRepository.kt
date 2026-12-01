package com.example.matematik.data

import android.content.Context
import java.io.IOException

class MathClassifierRepository(
    private val context: Context,
    private val assetFileName: String = "math_symbol_classifier.tflite"
) {
    fun inspectModelAsset(): ClassifierState {
        return try {
            val assetList = context.assets.list("") ?: emptyArray()
            if (assetFileName !in assetList) {
                ClassifierState.ModelMissing
            } else {
                context.assets.openFd(assetFileName).use { fd ->
                    val sizeKb = fd.length / 1024.0
                    ClassifierState.Ready(
                        predictions = listOf(
                            SymbolPrediction(
                                label = "TFLite Hazır (${String.format("%.1f", sizeKb)} KB)",
                                confidence = 0.99f
                            )
                        )
                    )
                }
            }
        } catch (e: IOException) {
            ClassifierState.Error("Model dosyası okunamadı: ${e.message}")
        }
    }
}