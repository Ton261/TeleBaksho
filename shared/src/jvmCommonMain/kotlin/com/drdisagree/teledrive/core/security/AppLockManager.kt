package com.drdisagree.teledrive.core.security

import com.drdisagree.teledrive.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

/** Owns only the locked state; biometric verification happens in the UI layer. */
class AppLockManager(
    private val settingsRepository: SettingsRepository,
    private val elapsedRealtimeMs: () -> Long = { System.nanoTime() / 1_000_000 }
) {

    private val _locked = MutableStateFlow(false)
    val locked: StateFlow<Boolean> = _locked.asStateFlow()

    private val _unlockedThisSession = MutableStateFlow(false)
    val unlockedThisSession: StateFlow<Boolean> = _unlockedThisSession.asStateFlow()

    private var backgroundedAt: Long? = null
    private var initialized = false

    suspend fun onAppStarted() {
        val prefs = settingsRepository.preferences.first()
        if (!prefs.appLockEnabled) {
            _locked.value = false
            _unlockedThisSession.value = true
            return
        }
        if (!initialized) {
            initialized = true
            _locked.value = true
            _unlockedThisSession.value = false
            return
        }
        val elapsedMinutes = backgroundedAt?.let {
            ((elapsedRealtimeMs() - it).coerceAtLeast(0L)) / 60_000L
        }
        if (elapsedMinutes != null && elapsedMinutes >= prefs.autoLockTimeoutMinutes) {
            _locked.value = true
            _unlockedThisSession.value = false
        }
    }

    fun onAppStopped() {
        backgroundedAt = elapsedRealtimeMs()
    }

    fun unlock() {
        _locked.value = false
        _unlockedThisSession.value = true
        backgroundedAt = null
    }

    fun lockNow() {
        _locked.value = true
        _unlockedThisSession.value = false
    }
}
