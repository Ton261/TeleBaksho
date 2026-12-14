package com.drdisagree.teledrive.desktop.media.player

import com.drdisagree.teledrive.core.common.SafeLog
import com.sun.jna.NativeLibrary
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uk.co.caprica.vlcj.binding.support.runtime.RuntimeUtil
import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery

enum class VlcStatus { LOADING, AVAILABLE, UNAVAILABLE }

/**
 * Prefers the bundled libVLC (Windows, macOS, Linux AppImage), then the distro or system VLC;
 * without either, previews keep the external player.
 */
object VlcPlayback {

    private val initialized = AtomicBoolean(false)
    private val _status = MutableStateFlow(VlcStatus.LOADING)
    val status: StateFlow<VlcStatus> = _status.asStateFlow()

    val factory: MediaPlayerFactory? by lazy {
        val created = runCatching { createFactory() }
            .onFailure { SafeLog.w(TAG, "Inline playback unavailable: ${it.message}") }
            .getOrNull()
        _status.value = if (created != null) VlcStatus.AVAILABLE else VlcStatus.UNAVAILABLE
        initialized.set(true)
        created
    }

    val available: Boolean get() = factory != null

    /** Call on an IO dispatcher so Windows plugin discovery never stalls the Compose UI thread. */
    fun warmUp() {
        if (initialized.get()) return
        factory
    }

    private fun createFactory(): MediaPlayerFactory {
        val bundle = bundled()
        return if (bundle != null) {
            bundle.plugins?.let { setPluginPath(it) }
            NativeLibrary.addSearchPath(
                RuntimeUtil.getLibVlcCoreLibraryName(),
                bundle.libraries.absolutePath
            )
            NativeLibrary.addSearchPath(
                RuntimeUtil.getLibVlcLibraryName(),
                bundle.libraries.absolutePath
            )
            // Preload libvlccore so OS DLL lookup finds it even when resources dir isn't on PATH.
            runCatching { NativeLibrary.getInstance(RuntimeUtil.getLibVlcCoreLibraryName()) }
            MediaPlayerFactory(null as NativeDiscovery?, LIBVLC_ARGS)
        } else {
            MediaPlayerFactory(NativeDiscovery(), LIBVLC_ARGS)
        }
    }

    private fun bundled(): VlcBundle? {
        appImageBundle()?.let { return it }
        val root = System.getProperty("compose.application.resources.dir")
            ?.let { File(it, "vlc") }
            ?: return null
        if (File(root, "libvlc.dll").exists()) {
            return VlcBundle(root, File(root, "plugins").takeIf { it.isDirectory })
        }

        val libraries = File(root, "lib")
        if (!File(libraries, "libvlc.dylib").exists()) return null
        return VlcBundle(libraries, File(root, "plugins").takeIf { it.isDirectory })
    }

    private fun appImageBundle(): VlcBundle? {
        val libraries = System.getenv("APPDIR")?.let { File(it, "usr/lib") } ?: return null
        if (!File(libraries, "libvlc.so.5").exists()) return null
        return VlcBundle(libraries, File(libraries, "vlc/plugins").takeIf { it.isDirectory })
    }

    private fun setPluginPath(plugins: File) {
        val os = System.getProperty("os.name").orEmpty().lowercase()
        if ("win" in os) return
        runCatching { PosixLibC.INSTANCE.setenv(PLUGIN_ENV_NAME, plugins.absolutePath, 1) }
            .onFailure { SafeLog.w(TAG, "Could not point libVLC at the bundled plugins") }
    }

    private val LIBVLC_ARGS = listOf(
        "--no-video-title-show",
        "--quiet",
        "--http-reconnect",
        "--network-caching=2500"
    )
    private const val PLUGIN_ENV_NAME = "VLC_PLUGIN_PATH"
    private const val TAG = "VlcPlayback"
}
