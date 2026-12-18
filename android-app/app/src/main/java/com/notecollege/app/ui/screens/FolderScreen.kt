package com.notecollege.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.notecollege.app.data.model.Folder
import com.notecollege.app.ui.components.BottomNavBar
import com.notecollege.app.ui.theme.Divider
import com.notecollege.app.ui.theme.Primary
import com.notecollege.app.ui.theme.White
import com.notecollege.app.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderScreen(
    navController: NavController,
    vm:            NoteViewModel = hiltViewModel(),
) {
    val uiState    by vm.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var newName    by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title   = { Text("Folder") },
                actions = {
                    IconButton(onClick = { showDialog = true }) {
                        Icon(Icons.Filled.Add, "Tambah folder")
                    }
                },
            )
        },
        bottomBar = { BottomNavBar(navController) },
    ) { padding ->

        LazyVerticalGrid(
            columns             = GridCells.Fixed(2),
            contentPadding      = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier            = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            items(uiState.folders, key = { it.id }) { folder ->
                val noteCount = uiState.notes.count { it.folderId == folder.id }
                FolderCard(
                    folder    = folder,
                    noteCount = noteCount,
                    onClick   = { vm.setSelectedFolder(folder.id) },
                )
            }

            // Kartu "Folder Baru"
            item {
                NewFolderCard(onClick = { showDialog = true })
            }
        }
    }

    // ── Dialog buat folder baru ───────────────────────────────────────────────
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false; newName = "" },
            title   = { Text("Folder Baru") },
            text    = {
                OutlinedTextField(
                    value         = newName,
                    onValueChange = { newName = it },
                    label         = { Text("Nama folder") },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick  = {
                        if (newName.isNotBlank()) {
                            vm.saveFolder(Folder(name = newName.trim()))
                            showDialog = false
                            newName    = ""
                        }
                    },
                ) { Text("Buat") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false; newName = "" }) { Text("Batal") }
            },
        )
    }
}

// ─── FolderCard ───────────────────────────────────────────────────────────────

@Composable
private fun FolderCard(folder: Folder, noteCount: Int, onClick: () -> Unit) {
    val accentColor = try { Color(android.graphics.Color.parseColor(folder.color)) } catch (e: Exception) { Primary }

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Accent strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .background(accentColor)
            )
            Spacer(Modifier.height(10.dp))
            Text(folder.icon, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(folder.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text("$noteCount catatan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NewFolderCard(onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier         = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, Divider, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("➕", style = MaterialTheme.typography.headlineMedium)
            Text("Folder Baru", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
