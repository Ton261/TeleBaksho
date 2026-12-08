package com.drdisagree.teledrive.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.nav_files
import com.drdisagree.teledrive.resources.nav_gallery
import com.drdisagree.teledrive.resources.nav_home
import com.drdisagree.teledrive.resources.nav_more
import com.drdisagree.teledrive.resources.nav_starred
import org.jetbrains.compose.resources.StringResource

enum class TopLevelDestination(
    val route: Route,
    val labelRes: StringResource,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val isCenterAction: Boolean = false
) {
    HOME(Route.Home, Res.string.nav_home, Icons.Outlined.Home, Icons.Filled.Home),
    STARRED(Route.Starred, Res.string.nav_starred, Icons.Outlined.StarOutline, Icons.Filled.Star),
    FILES(
        Route.Files(),
        Res.string.nav_files,
        Icons.AutoMirrored.Filled.Send,
        Icons.AutoMirrored.Filled.Send,
        isCenterAction = true
    ),
    GALLERY(Route.Gallery, Res.string.nav_gallery, Icons.Outlined.Photo, Icons.Filled.Photo),
    SETTINGS(Route.Settings, Res.string.nav_more, Icons.Outlined.Tune, Icons.Filled.Tune)
}
