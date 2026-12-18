package com.notecollege.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.notecollege.app.ui.Routes

// ─── Nav Item Definition ──────────────────────────────────────────────────────

private data class NavItem(
    val label:       String,
    val route:       String,
    val iconActive:  ImageVector,
    val iconInactive: ImageVector,
)

private val navItems = listOf(
    NavItem("Beranda", Routes.HOME,      Icons.Filled.Home,     Icons.Outlined.Home),
    NavItem("Folder",  Routes.FOLDER,    Icons.Filled.Folder,   Icons.Outlined.Folder),
    NavItem("Cari",    Routes.SEARCH,    Icons.Filled.Search,   Icons.Outlined.Search),
    NavItem("Setelan", Routes.SETTINGS,  Icons.Filled.Settings, Icons.Outlined.Settings),
)

// ─── Component ────────────────────────────────────────────────────────────────

@Composable
fun BottomNavBar(navController: NavController) {
    val backStack by navController.currentBackStackEntryAsState()
    val current   = backStack?.destination?.route

    NavigationBar {
        navItems.forEach { item ->
            val selected = current == item.route
            NavigationBarItem(
                selected = selected,
                onClick  = {
                    if (!selected) {
                        navController.navigate(item.route) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState    = true
                        }
                    }
                },
                icon  = {
                    Icon(
                        imageVector  = if (selected) item.iconActive else item.iconInactive,
                        contentDescription = item.label,
                    )
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
            )
        }
    }
}
