package com.example.pw26.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw26.data.DeviceResourceSnapshot
import com.example.pw26.data.DeviceTelemetrySampler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

class ResourceMonitorViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("pw26_theme_prefs", Context.MODE_PRIVATE)
    private val sampler = DeviceTelemetrySampler(application)

    private val _snapshot = MutableStateFlow(DeviceResourceSnapshot())
    val snapshot: StateFlow<DeviceResourceSnapshot> = _snapshot.asStateFlow()

    private val _cpuHistory = MutableStateFlow<List<Float>>(emptyList())
    val cpuHistory: StateFlow<List<Float>> = _cpuHistory.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("dark_theme", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _intervalMs = MutableStateFlow(1000L)
    val intervalMs: StateFlow<Long> = _intervalMs.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                val snap = withContext(Dispatchers.Default) { sampler.sample() }
                _snapshot.value = snap
                _cpuHistory.value = (_cpuHistory.value + snap.cpuLoadPercent).takeLast(20)
                delay(_intervalMs.value)
            }
        }
    }

    fun toggleDarkTheme() {
        val next = !_isDarkTheme.value
        _isDarkTheme.value = next
        prefs.edit().putBoolean("dark_theme", next).apply()
    }

    fun setSamplingInterval(ms: Long) {
        _intervalMs.value = ms
    }

    /**
     * Коротке фонове обчислення для демонстрації росту навантаження CPU на графіку.
     */
    fun triggerCpuStressBurst() {
        viewModelScope.launch(Dispatchers.Default) {
            var acc = 0.0
            for (i in 1..2_500_000) {
                acc += sqrt(i.toDouble())
            }
            if (acc < 0) _intervalMs.value = 1000L
        }
    }
}