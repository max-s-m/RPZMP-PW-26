package com.example.pw26.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.Process
import android.os.StatFs
import android.os.SystemClock

data class DeviceResourceSnapshot(
    val cpuLoadPercent: Float = 0f,
    val ramUsedPercent: Float = 0f,
    val ramSummary: String = "",
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val isCharging: Boolean = false,
    val networkKbps: Float = 0f,
    val storageUsedPercent: Float = 0f,
    val storageSummary: String = ""
)

/**
 * Семплер системних ресурсів Android (CPU процесу, RAM, батарея, мережевий трафік і сховище).
 * Використовує стандартні системні API без потреби root-доступу.
 */
class DeviceTelemetrySampler(private val context: Context) {

    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private var prevCpuMs = Process.getElapsedCpuTime()
    private var prevWallMs = SystemClock.elapsedRealtime()
    private var prevRxBytes = TrafficStats.getTotalRxBytes()
    private var prevNetMs = SystemClock.elapsedRealtime()

    fun sample(): DeviceResourceSnapshot {
        // 1. CPU власного процесу відносно часу та кількості ядер
        val nowWall = SystemClock.elapsedRealtime()
        val nowCpu = Process.getElapsedCpuTime()
        val wallDelta = (nowWall - prevWallMs).coerceAtLeast(1L)
        val cpuDelta = (nowCpu - prevCpuMs).coerceAtLeast(0L)
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val cpuPct = ((cpuDelta.toFloat() / (wallDelta * cores)) * 100f).coerceIn(0f, 100f)
        prevCpuMs = nowCpu
        prevWallMs = nowWall

        // 2. Оперативна пам'ять (ActivityManager)
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalMb = (memInfo.totalMem / (1024 * 1024)).coerceAtLeast(1L)
        val availMb = memInfo.availMem / (1024 * 1024)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPct = (usedMb.toFloat() / totalMb.toFloat()) * 100f

        // 3. Батарея (рівень заряду, температура, стан заряджання)
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 0
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 250) ?: 250
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        // 4. Мережева активність (TrafficStats)
        val nowRx = TrafficStats.getTotalRxBytes()
        val netDeltaMs = (nowWall - prevNetMs).coerceAtLeast(1L)
        val rxKbps = if (nowRx != TrafficStats.UNSUPPORTED.toLong() && prevRxBytes != TrafficStats.UNSUPPORTED.toLong()) {
            val deltaBytes = (nowRx - prevRxBytes).coerceAtLeast(0L)
            (deltaBytes / 1024f) / (netDeltaMs / 1000f)
        } else 0f
        prevRxBytes = nowRx
        prevNetMs = nowWall

        // 5. Внутрішнє сховище (StatFs)
        val statFs = StatFs(context.filesDir.absolutePath)
        val totalStorageGb = statFs.totalBytes / (1024f * 1024f * 1024f)
        val availStorageGb = statFs.availableBytes / (1024f * 1024f * 1024f)
        val usedStorageGb = (totalStorageGb - availStorageGb).coerceAtLeast(0f)
        val storagePct = if (totalStorageGb > 0f) (usedStorageGb / totalStorageGb) * 100f else 0f

        return DeviceResourceSnapshot(
            cpuLoadPercent = cpuPct,
            ramUsedPercent = ramPct.coerceIn(0f, 100f),
            ramSummary = "$usedMb / $totalMb МБ",
            batteryPercent = batteryPct,
            batteryTempC = tempTenths / 10f,
            isCharging = charging,
            networkKbps = rxKbps,
            storageUsedPercent = storagePct.coerceIn(0f, 100f),
            storageSummary = "${String.format("%.1f", usedStorageGb)} / ${String.format("%.1f", totalStorageGb)} ГБ"
        )
    }
}