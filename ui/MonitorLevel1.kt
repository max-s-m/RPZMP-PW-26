package com.example.pw26.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pw26.viewmodel.ResourceMonitorViewModel

@Composable
fun MonitorLevel1(vm: ResourceMonitorViewModel) {
    val snap by vm.snapshot.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Базовий моніторинг: CPU, RAM, батарея", style = MaterialTheme.typography.titleMedium)

        Text("CPU процесу: ${String.format("%.1f", snap.cpuLoadPercent)}%")
        LinearProgressIndicator(progress = { (snap.cpuLoadPercent / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())

        Text("Пам'ять RAM: ${String.format("%.1f", snap.ramUsedPercent)}% (${snap.ramSummary})")
        LinearProgressIndicator(progress = { (snap.ramUsedPercent / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())

        Text("Батарея: ${snap.batteryPercent}% (${snap.batteryTempC}°C)")
        LinearProgressIndicator(progress = { (snap.batteryPercent / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())

        Button(onClick = { vm.triggerCpuStressBurst() }, modifier = Modifier.fillMaxWidth()) {
            Text("Тест навантаження CPU")
        }
    }
}