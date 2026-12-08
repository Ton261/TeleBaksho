package com.drdisagree.teledrive.presentation.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.drdisagree.teledrive.domain.model.AppStyle

val LocalAppStyle = staticCompositionLocalOf { AppStyle.SILVER_GLASS }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TeleDriveTheme(
    darkTheme: Boolean = systemDarkTheme(),
    dynamicColor: Boolean = false,
    appStyle: AppStyle = AppStyle.SILVER_GLASS,
    content: @Composable () -> Unit
) {
    val colorScheme = when (appStyle) {
        AppStyle.SILVER_GLASS ->
            if (darkTheme) SilverGlassDarkColorScheme else SilverGlassLightColorScheme

        AppStyle.PAPER ->
            if (darkTheme) PaperDarkColorScheme else PaperLightColorScheme

        AppStyle.MATERIAL_YOU ->
            platformColorScheme(darkTheme, dynamicColor)
                ?: if (darkTheme) BlueDarkColorScheme else BlueLightColorScheme
    }

    PlatformThemeSideEffects(darkTheme)

    CompositionLocalProvider(LocalAppStyle provides appStyle) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = TeleDriveTypography,
            shapes = TeleDriveShapes,
            content = content
        )
    }
}
