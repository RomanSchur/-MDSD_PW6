package com.example.pw6_2.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pw6_2.EnergyRecord
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.io.FileWriter

@Composable
fun BasicApp() {
    var date by remember { mutableStateOf("") }
    var compensation by remember { mutableStateOf("") }
    var records by remember { mutableStateOf(listOf<EnergyRecord>()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val file = File(context.filesDir, "reactive_compensation_23.csv")

    fun loadFromCsv() {
        if (!file.exists()) {
            records = emptyList()
            statusMessage = "CSV-файл ще не створено"
            return
        }

        val loaded = mutableListOf<EnergyRecord>()
        try {
            BufferedReader(FileReader(file)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val trimmed = line?.trim().orEmpty()
                    if (trimmed.isEmpty()) continue

                    val parts = trimmed.split(",")
                    if (parts.size == 2) {
                        val parsedDate = parts[0].trim()
                        val parsedValue = parts[1].trim().toDoubleOrNull()
                        if (parsedDate.isNotEmpty() && parsedValue != null) {
                            loaded.add(EnergyRecord(parsedDate, parsedValue))
                        }
                    }
                }
            }
            records = loaded
            statusMessage = "Завантажено записів: ${loaded.size}"
        } catch (e: Exception) {
            statusMessage = "Помилка читання CSV: ${e.localizedMessage ?: "невідома помилка"}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Дата (наприклад: 2026-12-03)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = compensation,
                    onValueChange = { compensation = it },
                    label = { Text("Компенсація (кВАр)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val cleanDate = date.trim()
                        val parsedValue = compensation.trim().replace(',', '.').toDoubleOrNull()

                        if (cleanDate.isEmpty() || parsedValue == null) {
                            statusMessage = "Введіть коректну дату та числове значення кВАр"
                            return@Button
                        }

                        try {
                            FileWriter(file, true).use { writer ->
                                writer.append("$cleanDate,$parsedValue\n")
                            }
                            date = ""
                            compensation = ""
                            statusMessage = "Запис збережено у CSV"
                            loadFromCsv()
                        } catch (e: Exception) {
                            statusMessage = "Помилка запису у CSV: ${e.localizedMessage ?: "невідома помилка"}"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Зберегти у CSV")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { loadFromCsv() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Завантажити CSV")
                    }

                    Button(
                        onClick = {
                            if (file.exists() && file.delete()) {
                                records = emptyList()
                                statusMessage = "CSV-файл видалено"
                            } else {
                                records = emptyList()
                                statusMessage = "Файл відсутній або не вдалося видалити"
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Видалити CSV")
                    }
                }
            }
        }

        statusMessage?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = "Дані з файлу:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(2.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(records) { record ->
                Text(
                    text = "Дата: ${record.date} • Компенсація: ${record.compensationKvar} кВАр",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                HorizontalDivider()
            }
        }
    }
}