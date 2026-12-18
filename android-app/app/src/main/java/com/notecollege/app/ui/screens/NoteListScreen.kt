package com.notecollege.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.notecollege.app.data.model.Note
import com.notecollege.app.ui.Routes
import com.notecollege.app.ui.components.*
import com.notecollege.app.ui.theme.Primary
import com.notecollege.app.ui.theme.White
import com.notecollege.app.viewmodel.NoteViewModel
import com.notecollege.app.viewmodel.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    navController: NavController,
    vm:            NoteViewModel = hiltViewModel(),
) {
    val uiState   by vm.uiState.collectAsState()
    var sheetNote by remember { mutableStateOf<Note?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Semua Catatan") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Outlined.ArrowBack, "Kembali")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick        = { navController.navigate(Routes.NOTE_NEW) },
                containerColor = Primary,
                contentColor   = White,
                shape          = RoundedCornerShape(16.dp),
            ) { Icon(Icons.Filled.Add, "Buat catatan") }
        },
        bottomBar = { BottomNavBar(navController) },
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // ── Filter chips ──────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = uiState.selectedFolder == null,
                    onClick  = { vm.setSelectedFolder(null) },
                    label    = { Text("Semua") },
                )
                uiState.folders.forEach { folder ->
                    FilterChip(
                        selected = uiState.selectedFolder == folder.id,
                        onClick  = { vm.setSelectedFolder(folder.id) },
                        label    = { Text(folder.name) },
                    )
                }
            }

            // ── Sort dropdown ─────────────────────────────────────────────────
            var sortExpanded by remember { mutableStateOf(false) }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier          = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Text("Urutkan:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(8.dp))
                Box {
                    TextButton(onClick = { sortExpanded = true }) {
                        Text(
                            when (uiState.sortOrder) {
                                SortOrder.NEWEST       -> "Terbaru"
                                SortOrder.OLDEST       -> "Terlama"
                                SortOrder.ALPHABETICAL -> "A–Z"
                            }
                        )
                    }
                    DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                        DropdownMenuItem(text = { Text("Terbaru") }, onClick = { vm.setSortOrder(SortOrder.NEWEST);       sortExpanded = false })
                        DropdownMenuItem(text = { Text("Terlama") }, onClick = { vm.setSortOrder(SortOrder.OLDEST);       sortExpanded = false })
                        DropdownMenuItem(text = { Text("A–Z")     }, onClick = { vm.setSortOrder(SortOrder.ALPHABETICAL); sortExpanded = false })
                    }
                }
            }

            // ── Notes list ────────────────────────────────────────────────────
            if (uiState.notes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada catatan.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding        = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement   = Arrangement.spacedBy(10.dp),
                ) {
                    items(uiState.notes, key = { it.id }) { note ->
                        val folderName = uiState.folders.find { it.id == note.folderId }?.name
                        NoteCard(
                            note        = note,
                            folderName  = folderName,
                            onClick     = { navController.navigate(Routes.noteEdit(note.id)) },
                            onMoreClick = { sheetNote = note },
                        )
                    }
                }
            }
        }
    }

    sheetNote?.let { note ->
        NoteOptionsSheet(
            note        = note,
            onDismiss   = { sheetNote = null },
            onEdit      = { navController.navigate(Routes.noteEdit(note.id)) },
            onTogglePin = { vm.togglePin(note) },
            onDelete    = { vm.deleteNote(note) },
        )
    }
}
