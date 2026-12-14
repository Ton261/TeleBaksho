package com.drdisagree.teledrive.presentation.platform

import androidx.compose.runtime.staticCompositionLocalOf

data class DeviceStorageSummary(
    val totalBytes: Long,
    val usedBytes: Long,
    val freeBytes: Long,
    val imageCount: Int = 0,
    val videoCount: Int = 0,
    val audioCount: Int = 0
) {
    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val usedPercent: Int
        get() = (usedFraction * 100f).toInt().coerceIn(0, 100)
}

data class InstalledAppInfo(
    val packageName: String,
    val name: String,
    val versionName: String,
    val apkPath: String,
    val sizeBytes: Long
)

fun interface DeviceStorageReader {
    suspend fun read(): DeviceStorageSummary?
}

fun interface InstalledAppsReader {
    suspend fun listApps(): List<InstalledAppInfo>
}

val LocalDeviceStorageReader = staticCompositionLocalOf<DeviceStorageReader> {
    DeviceStorageReader { null }
}

val LocalInstalledAppsReader = staticCompositionLocalOf<InstalledAppsReader> {
    InstalledAppsReader { emptyList() }
}
