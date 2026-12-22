package com.example.pw26.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pw26.viewmodel.ResourceMonitorViewModel

@Composable
fun MonitorLevel3(vm: ResourceMonitorViewModel) {
    val snap by vm.snapshot.collectAsState()
    val history by vm.cpuHistory.collectAsState()
    val isDark by vm.isDarkTheme.collectAsState()
    val interval by vm.intervalMs.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Просунутий монітор ресурсів", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isDark) "Темна" else "Світла", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = isDark, onCheckedChange = { vm.toggleDarkTheme() })
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(500L to "0.5 с", 1000L to "1 с", 2000L to "2 с").forEach { (ms, label) ->
                    FilterChip(selected = interval == ms, onClick = { vm.setSamplingInterval(ms) }, label = { Text(label) })
                }
            }

            AnimatedResourceMeterCard("CPU процесу", snap.cpuLoadPercent, "${String.format("%.1f", snap.cpuLoadPercent)}%")
            AnimatedResourceMeterCard("Оперативна пам'ять", snap.ramUsedPercent, snap.ramSummary)
            AnimatedResourceMeterCard("Внутрішнє сховище", snap.storageUsedPercent, snap.storageSummary)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Батарея: ${snap.batteryPercent}% • ${snap.batteryTempC}°C • ${if (snap.isCharging) "Заряджається" else "Автономно"}")
                    Text("Мережа (RX): ${String.format("%.2f", snap.networkKbps)} КБ/с")
                }
            }

            CpuHistoryCanvasChart(values = history)

            Button(onClick = { vm.triggerCpuStressBurst() }, modifier = Modifier.fillMaxWidth()) {
                Text("Запустити коротке навантаження CPU")
            }
        }
    }
}