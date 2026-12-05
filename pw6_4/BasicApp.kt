package com.example.pw6_4.composables

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.itextpdf.kernel.font.PdfFont
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.UnitValue
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt
data class NetworkRecord(
    val time: String,
    val activeP: Int,
    val reactiveQ: Int,
    val compQ: Int,
    val cosPhi: Double
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var records by remember { mutableStateOf(generateSampleRecords()) }
    var savedFilePath by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Моніторинг мережі",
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
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Параметри звітності КРП",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Формування аналітичного PDF-звіту з показниками активної (P), реактивної (Q) потужності та коефіцієнта cos φ.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Поточні показники мережі",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = { records = generateSampleRecords() },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Оновити дані",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Оновити")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(vertical = 8.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Час", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text("P (кВт)", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                        Text("Q (квар)", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                        Text("Qк (квар)", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                        Text("cos φ", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    records.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.time, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text("${item.activeP}", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
                            Text("${item.reactiveQ}", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
                            Text("${item.compQ}", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
                            Text(
                                text = String.format(Locale.US, "%.2f", item.cosPhi),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.End
                            )
                        }
                        if (index < records.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
            Button(
                onClick = {
                    val file = generateBasicPDF(context, records)
                    if (file != null) {
                        savedFilePath = file.absolutePath
                        Toast.makeText(context, "PDF-звіт успішно збережено!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Помилка створення PDF", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Згенерувати PDF-звіт",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            savedFilePath?.let { path ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Файл збережено у внутрішньому сховищі:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = path,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
private fun generateSampleRecords(): List<NetworkRecord> {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    val baseTime = sdf.format(Date())

    return List(6) {
        val activeP = (140..260).random()
        val reactiveQ = (60..135).random()
        val compQ = (reactiveQ * 0.78).toInt()
        val residualQ = reactiveQ - compQ
        val cosPhi = activeP / sqrt((activeP * activeP + residualQ * residualQ).toDouble())

        NetworkRecord(
            time = baseTime,
            activeP = activeP,
            reactiveQ = reactiveQ,
            compQ = compQ,
            cosPhi = cosPhi
        )
    }
}
fun generateBasicPDF(context: Context, records: List<NetworkRecord>): File? {
    return try {
        val file = File(context.filesDir, "ReactivePower_Report_Var23.pdf")
        val writer = PdfWriter(file.absolutePath)
        val pdf = PdfDocument(writer)
        val document = Document(pdf)

        val font: PdfFont = PdfFontFactory.createFont(
            "/system/fonts/Roboto-Regular.ttf",
            "Identity-H"
        )
        document.setFont(font)

        document.add(
            Paragraph("Звіт: Електричні мережі з компенсацією реактивної потужності")
                .setBold()
                .setFontSize(14f)
        )
        document.add(
            Paragraph(
                "Аналітичний звіт показників роботи конденсаторних установок (КРП) " +
                        "та балансу реактивної потужності на ділянці розподільчої мережі."
            )
        )
        document.add(Paragraph("\n"))

        val table = Table(UnitValue.createPercentArray(floatArrayOf(1.5f, 2f, 2f, 2f, 1.5f)))
            .useAllAvailableWidth()

        table.addHeaderCell("Час")
        table.addHeaderCell("Активна P (кВт)")
        table.addHeaderCell("Реактивна Q (квар)")
        table.addHeaderCell("Компенсація Qк (квар)")
        table.addHeaderCell("cos φ")

        for (rec in records) {
            table.addCell(rec.time)
            table.addCell(rec.activeP.toString())
            table.addCell(rec.reactiveQ.toString())
            table.addCell(rec.compQ.toString())
            table.addCell(String.format(Locale.US, "%.2f", rec.cosPhi))
        }

        document.add(table)
        document.add(Paragraph("\n"))
        document.add(
            Paragraph("Примітка: цільове значення коефіцієнта потужності cos φ ≥ 0.95 забезпечено.")
                .setFontSize(10f)
        )

        document.close()
        file
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}