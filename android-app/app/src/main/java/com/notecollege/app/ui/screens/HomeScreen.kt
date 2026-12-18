package com.notecollege.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.notecollege.app.data.model.Note
import com.notecollege.app.ui.Routes
import com.notecollege.app.ui.components.*
import com.notecollege.app.ui.theme.*
import com.notecollege.app.viewmodel.NoteViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    vm:            NoteViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsState()
    var sheetNote by remember { mutableStateOf<Note?>(null) }

    val today = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id")).format(Date())

    // Catatan hari ini dengan deadline
    val deadlinesToday = uiState.notes.filter { note ->
        note.deadline?.let { dl ->
            val today0 = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0) }.timeInMillis
            val today1 = today0 + 86_400_000L
            dl in today0..today1
        } ?: false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Note College", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, "Notifikasi") }
                    IconButton(onClick = {}) { Icon(Icons.Outlined.Person, "Profil") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick            = { navController.navigate(Routes.NOTE_NEW) },
                containerColor     = Primary,
                contentColor       = White,
                shape              = RoundedCornerShape(16.dp),
            ) { Icon(Icons.Filled.Add, "Buat catatan") }
        },
        bottomBar = { BottomNavBar(navController) },
    ) { padding ->

        LazyColumn(
            contentPadding  = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            modifier        = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {

            // ── Greeting ─────────────────────────────────────────────────────
            item {
                Column(modifier = Modifier.padding(bottom = 16.dp)) {
                    Text("Selamat datang 👋", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(2.dp))
                    Text(today, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // ── Stat Cards ───────────────────────────────────────────────────
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier              = Modifier.padding(bottom = 16.dp),
                ) {
                    StatCard(value = uiState.notes.size.toString(),   label = "📝 Catatan", modifier = Modifier.weight(1f))
                    StatCard(value = uiState.folders.size.toString(), label = "📁 Folder",  modifier = Modifier.weight(1f))
                }
            }

            // ── Deadline alerts ───────────────────────────────────────────────
            if (deadlinesToday.isNotEmpty()) {
                items(deadlinesToday) { note ->
                    DeadlineAlert(note = note, modifier = Modifier.padding(bottom = 8.dp))
                }
            }

            // ── Section header ────────────────────────────────────────────────
            item {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    Text("Catatan Terbaru", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { navController.navigate(Routes.NOTE_LIST) }) {
                        Text("Lihat semua →", style = MaterialTheme.typography.labelMedium, color = Primary)
                    }
                }
            }

            // ── Recent notes ──────────────────────────────────────────────────
            val recentNotes = uiState.notes.take(5)

            if (recentNotes.isEmpty()) {
                item {
                    EmptyNotesPlaceholder(onCreateClick = { navController.navigate(Routes.NOTE_NEW) })
                }
            } else {
                items(recentNotes, key = { it.id }) { note ->
                    val folderName = uiState.folders.find { it.id == note.folderId }?.name
                    NoteCard(
                        note        = note,
                        folderName  = folderName,
                        onClick     = { navController.navigate(Routes.noteEdit(note.id)) },
                        onMoreClick = { sheetNote = note },
                        modifier    = Modifier.padding(bottom = 10.dp),
                    )
                }
            }
        }
    }

    // ── Bottom Sheet ──────────────────────────────────────────────────────────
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

// ─── Sub-composables ──────────────────────────────────────────────────────────

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier            = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(value, style = MaterialTheme.typography.displayLarge.copy(color = Primary))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DeadlineAlert(note: Note, modifier: Modifier = Modifier) {
    val deadline = note.deadline?.let {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it))
    } ?: ""

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Accent.copy(alpha = .1f), RoundedCornerShape(12.dp))
            .padding(12.dp, 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        Text("⚠️")
        Text(
            text  = "Deadline hari ini: ",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text       = note.title,
            style      = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
        )
        if (deadline.isNotEmpty()) {
            Text("· $deadline", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun EmptyNotesPlaceholder(onCreateClick: () -> Unit) {
    Column(
        horizontalAlignment  = Alignment.CenterHorizontally,
        verticalArrangement  = Arrangement.spacedBy(12.dp),
        modifier             = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
    ) {
        Text("📝", style = MaterialTheme.typography.displayLarge)
        Text("Belum ada catatan", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(
            onClick        = onCreateClick,
            shape          = RoundedCornerShape(10.dp),
            colors         = ButtonDefaults.buttonColors(containerColor = Primary),
        ) {
            Text("Buat Catatan Pertama")
        }
    }
}
