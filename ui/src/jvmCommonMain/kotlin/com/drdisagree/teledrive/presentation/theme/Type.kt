package com.drdisagree.teledrive.presentation.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp

private const val SCALE = 0.92f

private fun TextUnit.scaled(): TextUnit = if (isSpecified) this * SCALE else this

private fun TextStyle.scaled(weight: FontWeight? = null): TextStyle = copy(
    fontSize = fontSize.scaled(),
    lineHeight = lineHeight.scaled(),
    fontWeight = weight ?: fontWeight
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val TeleDriveTypography: Typography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.scaled(FontWeight.ExtraBold),
        displayLargeEmphasized = base.displayLargeEmphasized.scaled(FontWeight.ExtraBold),
        displayMedium = base.displayMedium.scaled(FontWeight.ExtraBold),
        displayMediumEmphasized = base.displayMediumEmphasized.scaled(FontWeight.ExtraBold),
        displaySmall = base.displaySmall.scaled(FontWeight.ExtraBold).copy(letterSpacing = (-0.5).sp),
        displaySmallEmphasized = base.displaySmallEmphasized.scaled(FontWeight.ExtraBold).copy(letterSpacing = (-0.5).sp),
        headlineLarge = base.headlineLarge.scaled(FontWeight.ExtraBold).copy(letterSpacing = (-0.4).sp),
        headlineLargeEmphasized = base.headlineLargeEmphasized.scaled(FontWeight.ExtraBold).copy(letterSpacing = (-0.4).sp),
        headlineMedium = base.headlineMedium.scaled(FontWeight.Bold).copy(letterSpacing = (-0.3).sp),
        headlineMediumEmphasized = base.headlineMediumEmphasized.scaled(FontWeight.Bold),
        headlineSmall = base.headlineSmall.scaled(FontWeight.Bold),
        headlineSmallEmphasized = base.headlineSmallEmphasized.scaled(FontWeight.Bold),
        titleLarge = base.titleLarge.scaled(FontWeight.Bold),
        titleLargeEmphasized = base.titleLargeEmphasized.scaled(FontWeight.Bold),
        titleMedium = base.titleMedium.scaled(FontWeight.SemiBold),
        titleMediumEmphasized = base.titleMediumEmphasized.scaled(FontWeight.SemiBold),
        titleSmall = base.titleSmall.scaled(FontWeight.SemiBold),
        titleSmallEmphasized = base.titleSmallEmphasized.scaled(FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.scaled(),
        bodyLargeEmphasized = base.bodyLargeEmphasized.scaled(),
        bodyMedium = base.bodyMedium.scaled(),
        bodyMediumEmphasized = base.bodyMediumEmphasized.scaled(),
        bodySmall = base.bodySmall.scaled(),
        bodySmallEmphasized = base.bodySmallEmphasized.scaled(),
        labelLarge = base.labelLarge.scaled(FontWeight.SemiBold),
        labelLargeEmphasized = base.labelLargeEmphasized.scaled(FontWeight.SemiBold),
        labelMedium = base.labelMedium.scaled(FontWeight.Medium),
        labelMediumEmphasized = base.labelMediumEmphasized.scaled(FontWeight.Medium),
        labelSmall = base.labelSmall.scaled(),
        labelSmallEmphasized = base.labelSmallEmphasized.scaled()
    )
}
