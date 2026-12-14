package com.drdisagree.teledrive.core.security

import android.os.SystemClock
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val securityModule = module {
    single { AppLockManager(get(), elapsedRealtimeMs = { SystemClock.elapsedRealtime() }) }
    singleOf(::VaultSession)
}
