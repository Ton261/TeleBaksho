package com.drdisagree.teledrive.presentation

import com.drdisagree.teledrive.domain.model.AppLanguage
import com.drdisagree.teledrive.domain.model.AppStyle
import com.drdisagree.teledrive.domain.model.AppTheme

data class AppUiState(
    val loading: Boolean = true,
    val onboardingComplete: Boolean = false,
    val theme: AppTheme = AppTheme.SYSTEM,
    val appStyle: AppStyle = AppStyle.SILVER_GLASS,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val dynamicColor: Boolean = false,
    val compactLayout: Boolean = false,
    val locked: Boolean = false,
    val folderColors: Map<String, Int> = emptyMap()
)
