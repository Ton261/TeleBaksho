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

data class LocalFsEntry(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val childCount: Int = 0
)

interface DeviceFileBrowser {
    val rootPath: String
    suspend fun list(dirPath: String, showHidden: Boolean): List<LocalFsEntry>?
    suspend fun createFolder(parentPath: String, name: String): Boolean
    suspend fun rename(path: String, newName: String): Boolean
    suspend fun delete(paths: List<String>): Int
    fun openExternally(path: String, mimeType: String): Boolean
}

data class PersonCluster(
    val id: String,
    val name: String,
    val coverFacePath: String,
    val photoPaths: List<String>
)

interface PeopleFaceScanner {
    val isSupported: Boolean
    suspend fun loadSaved(): List<PersonCluster>
    suspend fun scan(onProgress: (scanned: Int, total: Int) -> Unit): List<PersonCluster>
    suspend fun renamePerson(clusterId: String, newName: String): List<PersonCluster>
    suspend fun clearIndex()
}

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

val LocalDeviceFileBrowser = staticCompositionLocalOf<DeviceFileBrowser> {
    object : DeviceFileBrowser {
        override val rootPath: String = ""
        override suspend fun list(dirPath: String, showHidden: Boolean): List<LocalFsEntry>? = emptyList()
        override suspend fun createFolder(parentPath: String, name: String): Boolean = false
        override suspend fun rename(path: String, newName: String): Boolean = false
        override suspend fun delete(paths: List<String>): Int = 0
        override fun openExternally(path: String, mimeType: String): Boolean = false
    }
}

val LocalPeopleFaceScanner = staticCompositionLocalOf<PeopleFaceScanner> {
    object : PeopleFaceScanner {
        override val isSupported: Boolean = false
        override suspend fun loadSaved(): List<PersonCluster> = emptyList()
        override suspend fun scan(onProgress: (Int, Int) -> Unit): List<PersonCluster> = emptyList()
        override suspend fun renamePerson(clusterId: String, newName: String): List<PersonCluster> = emptyList()
        override suspend fun clearIndex() = Unit
    }
}
