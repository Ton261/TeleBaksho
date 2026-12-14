package com.drdisagree.teledrive.core.security

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicInteger

/**
 * Tracks the active in-memory Private Vault unlock state and whether any sensitive
 * vault screen is visible (so Android enforces FLAG_SECURE automatically).
 */
class VaultSession {

    private val _unlocked = MutableStateFlow(false)
    val unlocked: StateFlow<Boolean> = _unlocked.asStateFlow()

    private val secureDepth = AtomicInteger(0)
    private val _secureScreenActive = MutableStateFlow(false)
    val secureScreenActive: StateFlow<Boolean> = _secureScreenActive.asStateFlow()

    @Volatile
    private var onLockCallback: (() -> Unit)? = null

    fun setOnLockListener(listener: () -> Unit) {
        onLockCallback = listener
    }

    fun unlock() {
        _unlocked.value = true
    }

    fun lock() {
        val wasUnlocked = _unlocked.value
        _unlocked.value = false
        if (wasUnlocked) {
            runCatching { onLockCallback?.invoke() }
        }
    }

    fun enterSecureScreen() {
        if (secureDepth.incrementAndGet() > 0) {
            _secureScreenActive.value = true
        }
    }

    fun exitSecureScreen() {
        val remaining = secureDepth.updateAndGet { current -> (current - 1).coerceAtLeast(0) }
        _secureScreenActive.value = remaining > 0
    }
}
