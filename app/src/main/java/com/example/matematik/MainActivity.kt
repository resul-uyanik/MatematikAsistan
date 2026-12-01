package com.example.matematik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.matematik.data.MathClassifierRepository
import com.example.matematik.ui.MatematikAsistanApp
import com.example.matematik.ui.theme.MatematikAsistanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val classifierState = MathClassifierRepository(this).inspectModelAsset()
        setContent {
            MatematikAsistanTheme {
                MatematikAsistanApp(initialClassifierState = classifierState)
            }
        }
    }
}