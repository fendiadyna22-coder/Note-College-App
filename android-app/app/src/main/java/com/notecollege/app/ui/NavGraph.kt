package com.notecollege.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.notecollege.app.ui.screens.*

// ─── Route constants ──────────────────────────────────────────────────────────
object Routes {
    const val HOME        = "home"
    const val NOTE_LIST   = "notes"
    const val NOTE_NEW    = "notes/new"
    const val NOTE_EDIT   = "notes/{id}"
    const val FOLDER      = "folders"
    const val SEARCH      = "search"
    const val SETTINGS    = "settings"

    fun noteEdit(id: Long) = "notes/$id"
}

// ─── NavGraph ─────────────────────────────────────────────────────────────────

@Composable
fun NoteCollegeNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController    = navController,
        startDestination = Routes.HOME,
    ) {

        composable(Routes.HOME) {
            HomeScreen(navController = navController)
        }

        composable(Routes.NOTE_LIST) {
            NoteListScreen(navController = navController)
        }

        composable(Routes.NOTE_NEW) {
            NoteEditorScreen(navController = navController, noteId = null)
        }

        composable(
            route     = Routes.NOTE_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { back ->
            NoteEditorScreen(
                navController = navController,
                noteId        = back.arguments?.getLong("id"),
            )
        }

        composable(Routes.FOLDER) {
            FolderScreen(navController = navController)
        }

        composable(Routes.SEARCH) {
            SearchScreen(navController = navController)
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(navController = navController)
        }
    }
}
