package com.drdisagree.teledrive.presentation.components

import androidx.compose.runtime.staticCompositionLocalOf

/** Maps folderId -> color index (0..9) in FolderColorPalette.swatches. */
val LocalFolderColors = staticCompositionLocalOf<Map<String, Int>> { emptyMap() }
