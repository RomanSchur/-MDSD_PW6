package com.example.pw6_5.composables

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pw6_5.data.CompensationResult
import com.example.pw6_5.data.ReactivePowerCalculator
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicApp(modifier: Modifier = Modifier) {
    val calculator = remember { ReactivePowerCalculator() }
    var activePowerText by remember { mutableStateOf("250") }
    var initialCosText by remember { mutableStateOf("0.72") }
    var targetCosText by remember { mutableStateOf("0.95") }
    var result by remember { mutableStateOf<CompensationResult?>(null) }
    var stepsCount by remember { mutableStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Розрахунок КРП",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Компенсація реактивної потужності",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "⚡ Параметри навантаження мережі",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = activePowerText,
                        onValueChange = { activePowerText = it },
                        label = { Text("Активна потужність P (кВт)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = initialCosText,
                        onValueChange = { initialCosText = it },
                        label = { Text("Початковий cos φ₁ (напр. 0.72)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = targetCosText,
                        onValueChange = { targetCosText = it },
                        label = { Text("Бажаний cos φ₂ (напр. 0.95)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val p = activePowerText.replace(",", ".").toDoubleOrNull()
                            val cos1 = initialCosText.replace(",", ".").toDoubleOrNull()
                            val cos2 = targetCosText.replace(",", ".").toDoubleOrNull()

                            if (p == null || cos1 == null || cos2 == null) {
                                errorMessage = "Введіть коректні числові значення у всі поля."
                                result = null
                            } else {
                                try {
                                    val calcResult = calculator.calculateCompensation(p, cos1, cos2)
                                    result = calcResult
                                    stepsCount = calculator.calculateCapacitorSteps(calcResult.requiredPowerKvar)
                                    errorMessage = null
                                } catch (e: IllegalArgumentException) {
                                    errorMessage = e.message
                                    result = null
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Розрахувати параметри КРП",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
            errorMessage?.let { err ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = "⚠️ $err",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            result?.let { res ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "📊 Результати розрахунку компенсації",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        HorizontalDivider()

                        ResultRow(
                            label = "Початкова реактивна потужність Q₁:",
                            value = String.format(Locale.US, "%.2f квар", res.initialReactiveKvar)
                        )
                        ResultRow(
                            label = "Необхідна потужність батареї Qк:",
                            value = String.format(Locale.US, "%.2f квар", res.requiredPowerKvar),
                            highlight = true
                        )
                        ResultRow(
                            label = "Ступінь компенсації реактивної потужності:",
                            value = String.format(Locale.US, "%.1f %%", res.compensationDegree)
                        )
                        ResultRow(
                            label = "Кількість секцій конденсаторів (по 25 квар):",
                            value = "$stepsCount шт."
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1.4f),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}