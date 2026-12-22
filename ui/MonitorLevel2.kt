package com.example.pw26.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.pw26.viewmodel.ResourceMonitorViewModel

@Composable
fun MonitorLevel2(vm: ResourceMonitorViewModel) {
    val snap by vm.snapshot.collectAsState()
    val history by vm.cpuHistory.collectAsState()
    val isDark by vm.isDarkTheme.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Середній: графік + темна тема", style = MaterialTheme.typography.titleMedium)
            Switch(checked = isDark, onCheckedChange = { vm.toggleDarkTheme() })
        }

        AnimatedResourceMeterCard("Завантаження CPU", snap.cpuLoadPercent, "${String.format("%.1f", snap.cpuLoadPercent)}%")
        AnimatedResourceMeterCard("Оперативна пам'ять", snap.ramUsedPercent, snap.ramSummary)

        Text("Графік історії CPU (%):", style = MaterialTheme.typography.titleSmall)
        CpuHistoryCanvasChart(values = history)
    }
}

@Composable
fun AnimatedResourceMeterCard(title: String, percent: Float, detail: String) {
    val animPct by animateFloatAsState(targetValue = (percent / 100f).coerceIn(0f, 1f), label = "resPct")
    val barColor by animateColorAsState(
        targetValue = when {
            percent > 75f -> Color(0xFFD32F2F)
            percent > 45f -> Color(0xFFF57C00)
            else -> Color(0xFF2E7D32)
        },
        label = "resCol"
    )
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(detail, style = MaterialTheme.typography.bodySmall)
            }
            LinearProgressIndicator(progress = { animPct }, color = barColor, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun CpuHistoryCanvasChart(values: List<Float>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        if (values.size < 2) return@Canvas
        val stepX = size.width / (values.size - 1).coerceAtLeast(1)
        val path = Path()
        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - (v.coerceIn(0f, 100f) / 100f) * size.height
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(Color(0xFF00897B), radius = 3.dp.toPx(), center = Offset(x, y))
        }
        drawPath(path, color = Color(0xFF00897B), style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
    }
}