package com.notecollege.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.notecollege.app.data.model.Note
import com.notecollege.app.ui.theme.PoppinsFamily
import com.notecollege.app.ui.theme.Primary
import com.notecollege.app.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    navController: NavController,
    noteId:        Long?,
    vm:            NoteViewModel = hiltViewModel(),
) {
    var title    by remember { mutableStateOf("") }
    var content  by remember { mutableStateOf("") }
    var isDirty  by remember { mutableStateOf(false) }
    var original by remember { mutableStateOf<Note?>(null) }

    val titleFocus   = remember { FocusRequester() }
    val contentFocus = remember { FocusRequester() }

    // Load note kalau edit mode
    LaunchedEffect(noteId) {
        if (noteId != null) {
            vm.getNoteById(noteId)?.let { note ->
                title    = note.title
                content  = note.content
                original = note
            }
        }
    }

    // Helper: sisipkan snippet ke konten
    fun insertSnippet(snippet: String) {
        content += snippet
        isDirty  = true
    }

    // Simpan ke DB
    fun save() {
        if (title.isBlank()) return
        val note = (original ?: Note(title = title)).copy(
            title   = title.trim(),
            content = content,
        )
        vm.saveNote(note)
        navController.navigateUp()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (noteId != null) "Edit Catatan" else "Catatan Baru")
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Outlined.ArrowBack, "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = ::save) {
                        Icon(Icons.Filled.Save, "Simpan", tint = Primary)
                    }
                },
            )
        },
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {

            // ── Input judul ───────────────────────────────────────────────────
            BasicTextField(
                value         = title,
                onValueChange = { title = it; isDirty = true },
                textStyle     = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush   = SolidColor(Primary),
                modifier      = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .focusRequester(titleFocus),
                decorationBox = { inner ->
                    if (title.isEmpty()) {
                        Text(
                            "Judul catatan...",
                            style = TextStyle(
                                fontFamily = PoppinsFamily,
                                fontSize   = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color      = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                    inner()
                },
            )

            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            // ── Toolbar format ────────────────────────────────────────────────
            EditorToolbar(onInsert = ::insertSnippet)

            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            // ── Area konten ───────────────────────────────────────────────────
            BasicTextField(
                value         = content,
                onValueChange = { content = it; isDirty = true },
                textStyle     = TextStyle(
                    fontSize   = 14.sp,
                    lineHeight = 22.sp,
                    color      = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush   = SolidColor(Primary),
                modifier      = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .focusRequester(contentFocus),
                decorationBox = { inner ->
                    if (content.isEmpty()) {
                        Text(
                            "Tulis catatan di sini... (Markdown didukung)",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                    inner()
                },
            )
        }
    }
}

// ─── Editor Toolbar ───────────────────────────────────────────────────────────

@Composable
private fun EditorToolbar(onInsert: (String) -> Unit) {
    val buttons = listOf(
        "B"  to "**teks**",
        "I"  to "*teks*",
        "H1" to "\n# Heading\n",
        "H2" to "\n## Heading\n",
        "•"  to "\n- Item\n",
        "{}" to "\n```kotlin\n// kode\n```\n",
        "🖼" to "![alt](url)",
    )

    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        buttons.forEach { (label, snippet) ->
            OutlinedButton(
                onClick         = { onInsert(snippet) },
                modifier        = Modifier.height(34.dp),
                contentPadding  = PaddingValues(horizontal = 10.dp),
            ) {
                Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
