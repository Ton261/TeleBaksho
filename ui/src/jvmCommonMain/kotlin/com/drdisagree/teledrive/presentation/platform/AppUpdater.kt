package com.drdisagree.teledrive.presentation.platform

import androidx.compose.runtime.staticCompositionLocalOf
import com.drdisagree.teledrive.core.update.AppRelease
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface UpdateInstallState {
    data object Idle : UpdateInstallState
    data class Downloading(
        val progress: Float?,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateInstallState
    data object Installing : UpdateInstallState
    data class PermissionRequired(val apkPath: String) : UpdateInstallState
    data class Error(val message: String) : UpdateInstallState
}

interface AppUpdater {
    val state: StateFlow<UpdateInstallState>
    val supportsInAppInstall: Boolean
    fun startUpdate(release: AppRelease)
    fun retryInstall()
    fun reset()
    fun preferredAssetSizeBytes(release: AppRelease): Long?
}

val LocalAppUpdater = staticCompositionLocalOf<AppUpdater> {
    object : AppUpdater {
        override val state: StateFlow<UpdateInstallState> =
            MutableStateFlow(UpdateInstallState.Idle)
        override val supportsInAppInstall: Boolean = false
        override fun startUpdate(release: AppRelease) = Unit
        override fun retryInstall() = Unit
        override fun reset() = Unit
        override fun preferredAssetSizeBytes(release: AppRelease): Long? = null
    }
}
