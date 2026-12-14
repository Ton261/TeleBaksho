package com.drdisagree.teledrive.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.nav_cloud
import com.drdisagree.teledrive.resources.nav_home
import com.drdisagree.teledrive.resources.nav_local_files
import com.drdisagree.teledrive.resources.nav_search
import com.drdisagree.teledrive.resources.nav_tools
import org.jetbrains.compose.resources.StringResource

/**
 * 5-tab Telefy-grade floating pill navigation:
 * Home · Files (Internal Storage) · [Center Telegram Cloud] · Search · Tools
 */
enum class TopLevelDestination(
    val route: Route,
    val labelRes: StringResource,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val isCenterAction: Boolean = false
) {
    HOME(Route.Home, Res.string.nav_home, Icons.Outlined.Home, Icons.Filled.Home),
    LOCAL_FILES(Route.LocalFiles, Res.string.nav_local_files, Icons.Outlined.Folder, Icons.Filled.Folder),
    CLOUD(
        Route.Files(),
        Res.string.nav_cloud,
        Icons.AutoMirrored.Filled.Send,
        Icons.AutoMirrored.Filled.Send,
        isCenterAction = true
    ),
    SEARCH(Route.Search, Res.string.nav_search, Icons.Outlined.Search, Icons.Filled.Search),
    TOOLS(Route.Tools, Res.string.nav_tools, Icons.Outlined.GridView, Icons.Filled.GridView)
}
