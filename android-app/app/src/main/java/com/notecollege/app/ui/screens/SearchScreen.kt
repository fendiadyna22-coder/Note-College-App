package com.notecollege.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.notecollege.app.ui.Routes
import com.notecollege.app.ui.components.BottomNavBar
import com.notecollege.app.ui.components.NoteCard
import com.notecollege.app.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    vm:            NoteViewModel = hiltViewModel(),
) {
    val uiState     by vm.uiState.collectAsState()
    val focusRequest = remember { FocusRequester() }

    LaunchedEffect(Unit) { focusRequest.requestFocus() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value         = uiState.searchQuery,
                        onValueChange = { vm.setSearchQuery(it) },
                        placeholder   = { Text("Cari catatan...") },
                        singleLine    = true,
                        leadingIcon   = { Icon(Icons.Filled.Search, null) },
                        trailingIcon  = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { vm.setSearchQuery("") }) {
                                    Icon(Icons.Filled.Clear, "Hapus")
                                }
                            }
                        },
                        colors   = TextFieldDefaults.colors(
                            focusedContainerColor   = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedIndicatorColor   = androidx.compose.ui.graphics.Color.Transparent,
                            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                        ),
                        shape    = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequest),
                    )
                },
            )
        },
        bottomBar = { BottomNavBar(navController) },
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {

            if (uiState.searchQuery.isEmpty()) {
                // ── Hint kosong ───────────────────────────────────────────────
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Ketik untuk mencari catatan...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                // ── Jumlah hasil ──────────────────────────────────────────────
                Text(
                    "${uiState.notes.size} hasil untuk \"${uiState.searchQuery}\"",
                    style    = MaterialTheme.typography.bodySmall,
                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )

                if (uiState.notes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Tidak ada catatan yang cocok.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(uiState.notes, key = { it.id }) { note ->
                            val folderName = uiState.folders.find { it.id == note.folderId }?.name
                            NoteCard(
                                note        = note,
                                folderName  = folderName,
                                onClick     = { navController.navigate(Routes.noteEdit(note.id)) },
                                onMoreClick = {},
                            )
                        }
                    }
                }
            }
        }
    }
}
