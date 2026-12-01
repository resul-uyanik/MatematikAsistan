package com.example.matematik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.matematik.data.CalculationHistoryItem
import com.example.matematik.data.ClassifierState
import com.example.matematik.domain.ExpressionParser
import com.example.matematik.domain.ParseResult

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatematikAsistanApp(
    initialClassifierState: ClassifierState,
    modifier: Modifier = Modifier
) {
    val parser = remember { ExpressionParser() }
    var uiState by remember {
        mutableStateOf(
            MathUiState(classifierState = initialClassifierState)
        )
    }

    fun solveExpression(raw: String) {
        val outcome = parser.evaluateWithSteps(raw)
        val updatedHistory = if (outcome is ParseResult.Success) {
            val newItem = CalculationHistoryItem(
                id = System.currentTimeMillis(),
                rawExpression = raw,
                verifiedExpression = outcome.expression,
                resultText = outcome.formattedResult,
                stepCount = outcome.steps.size,
                timestampMillis = System.currentTimeMillis()
            )
            listOf(newItem) + uiState.history
        } else {
            uiState.history
        }
        uiState = uiState.copy(
            expressionInput = raw,
            parseResult = outcome,
            history = updatedHistory
        )
    }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Matematik Asistan",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            ModelStatusBanner(classifierState = uiState.classifierState)

            Spacer(modifier = Modifier.height(10.dp))

            TabRow(selectedTabIndex = uiState.selectedTab) {
                Tab(
                    selected = uiState.selectedTab == 0,
                    onClick = { uiState = uiState.copy(selectedTab = 0) },
                    text = { Text("Doğrula & Çöz") }
                )
                Tab(
                    selected = uiState.selectedTab == 1,
                    onClick = { uiState = uiState.copy(selectedTab = 1) },
                    text = { Text("Geçmiş (${uiState.history.size})") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.selectedTab == 0) {
                OutlinedTextField(
                    value = uiState.expressionInput,
                    onValueChange = { uiState = uiState.copy(expressionInput = it) },
                    label = { Text("Okunan / Düzenlenecek İfade") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.quickSymbols.forEach { symbol ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                uiState = uiState.copy(expressionInput = uiState.expressionInput + symbol)
                            },
                            label = { Text(symbol) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { solveExpression(uiState.expressionInput) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Onayla ve Çöz")
                    }
                    OutlinedButton(
                        onClick = {
                            uiState = uiState.copy(expressionInput = "", parseResult = null)
                        }
                    ) {
                        Text("Temizle")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (val res = uiState.parseResult) {
                    null -> {
                        Text(
                            text = "İfadeyi kontrol edip düzeltin, ardından 'Onayla ve Çöz' butonuna basın.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is ParseResult.Error -> {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Uyarı: ${res.message}",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    is ParseResult.Success -> {
                        Text(
                            text = "Sonuç: ${res.formattedResult}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(res.steps) { step ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Adım ${step.stepNumber}: ${step.title}",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(text = step.detail)
                                        Text(
                                            text = step.snapshot,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (uiState.history.isEmpty()) {
                    Text("Henüz çözülmüş ifade kaydı yok.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.history, key = { it.id }) { item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${item.verifiedExpression} = ${item.resultText}",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Adım sayısı: ${item.stepCount}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedButton(
                                        onClick = {
                                            uiState = uiState.copy(
                                                expressionInput = item.verifiedExpression,
                                                selectedTab = 0
                                            )
                                        }
                                    ) {
                                        Text("Yeniden Yükle")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModelStatusBanner(classifierState: ClassifierState) {
    val statusText = when (classifierState) {
        is ClassifierState.Ready -> classifierState.predictions.firstOrNull()?.label ?: "Model Hazır"
        ClassifierState.ModelMissing -> "Model dosyası assets/ içinde bulunamadı (manuel/düzenlenebilir mod aktif)"
        is ClassifierState.Error -> classifierState.message
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(8.dp)
        )
    }
}