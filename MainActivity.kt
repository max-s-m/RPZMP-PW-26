package com.example.pw26

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw26.ui.LevelSelector
import com.example.pw26.ui.MonitorLevel1
import com.example.pw26.ui.MonitorLevel2
import com.example.pw26.ui.MonitorLevel3
import com.example.pw26.viewmodel.ResourceMonitorViewModel

private val LightMonitorColors = lightColorScheme(primary = Color(0xFF00695C), secondary = Color(0xFF1565C0))
private val DarkMonitorColors = darkColorScheme(primary = Color(0xFF4DB6AC), secondary = Color(0xFF64B5F6))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: ResourceMonitorViewModel = viewModel()
            val isDark by vm.isDarkTheme.collectAsState()
            MaterialTheme(colorScheme = if (isDark) DarkMonitorColors else LightMonitorColors) {
                var selectedLevel by remember { mutableStateOf(ComplexityLevel.BASIC) }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column {
                        LevelSelector(selected = selectedLevel, onSelect = { selectedLevel = it })
                        when (selectedLevel) {
                            ComplexityLevel.BASIC -> MonitorLevel1(vm)
                            ComplexityLevel.MEDIUM -> MonitorLevel2(vm)
                            ComplexityLevel.ADVANCED -> MonitorLevel3(vm)
                        }
                    }
                }
            }
        }
    }
}