package com.example.pw6_6.composables
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pw6_6.DeviceResourceState
import com.example.pw6_6.DeviceUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var resourceState by remember {
        mutableStateOf(DeviceUtil.getDeviceResourceState(context))
    }
    var isMonitoringActive by remember { mutableStateOf(true) }
    var lastUpdateTime by remember { mutableStateOf(getCurrentTime()) }
    LaunchedEffect(isMonitoringActive) {
        while (isMonitoringActive) {
            val updated = withContext(Dispatchers.IO) {
                DeviceUtil.getDeviceResourceState(context)
            }
            resourceState = updated
            lastUpdateTime = getCurrentTime()
            delay(1000L)
        }
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Моніторинг термінала (Варіант 23)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Мережі з компенсацією реактивної потужності",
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isMonitoringActive) "🟢 Моніторинг активний" else "⏸ Моніторинг призупинено",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Останнє оновлення: $lastUpdateTime",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = { isMonitoringActive = !isMonitoringActive },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isMonitoringActive) "Пауза" else "Старт")
                    }
                }
            }
            ResourceMetricCard(
                title = "⚙️ Процесор (CPU)",
                subtitle = "Обчислення балансу реактивної потужності",
                percent = resourceState.cpuUsagePercent,
                detailText = "Поточне завантаження: ${resourceState.cpuUsagePercent}%",
                accentColor = MaterialTheme.colorScheme.primary
            )
            ResourceMetricCard(
                title = "🧠 Оперативна пам'ять (RAM)",
                subtitle = "Буферизація телеметрії конденсаторних установок",
                percent = resourceState.memoryUsagePercent,
                detailText = "Зайнято: ${resourceState.usedMemoryMb} МБ із ${resourceState.totalMemoryMb} МБ (${resourceState.memoryUsagePercent}%)",
                accentColor = MaterialTheme.colorScheme.secondary
            )
            ResourceMetricCard(
                title = "🔋 Акумулятор пристрою (Battery)",
                subtitle = "Автономність мобільного пульта диспетчера",
                percent = resourceState.batteryLevelPercent,
                detailText = "Заряд батареї: ${resourceState.batteryLevelPercent}%",
                accentColor = if (resourceState.batteryLevelPercent > 20) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
            )
        }
    }
}
@Composable
private fun ResourceMetricCard(
    title: String,
    subtitle: String,
    percent: Int,
    detailText: String,
    accentColor: Color
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f),
        label = "progressAnimation"
    )

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Text(
                text = detailText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
private fun getCurrentTime(): String {
    return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
}