package com.notecollege.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.notecollege.app.data.model.Note
import com.notecollege.app.ui.theme.Danger

// ─── Sheet actions ────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteOptionsSheet(
    note:        Note,
    onDismiss:   () -> Unit,
    onEdit:      () -> Unit,
    onTogglePin: () -> Unit,
    onDelete:    () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(bottom = 32.dp)) {

            // Sheet title
            Text(
                text     = note.title,
                style    = MaterialTheme.typography.titleMedium,
                color    = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            HorizontalDivider()

            SheetAction(icon = Icons.Outlined.Edit,   label = "Edit",             onClick = { onEdit();      onDismiss() })
            SheetAction(icon = Icons.Outlined.PushPin, label = if (note.isPinned) "Lepas pin" else "Pin ke atas", onClick = { onTogglePin(); onDismiss() })
            SheetAction(icon = Icons.Outlined.FileCopy, label = "Duplikat",        onClick = onDismiss)
            SheetAction(icon = Icons.Outlined.Share,  label = "Bagikan",          onClick = onDismiss)
            SheetAction(icon = Icons.Outlined.Folder, label = "Pindah ke Folder", onClick = onDismiss)
            SheetAction(icon = Icons.Outlined.Delete, label = "Hapus", isDanger = true, onClick = { onDelete(); onDismiss() })
        }
    }
}

// ─── Helper composable ────────────────────────────────────────────────────────

@Composable
private fun SheetAction(
    icon:      ImageVector,
    label:     String,
    isDanger:  Boolean = false,
    onClick:   () -> Unit,
) {
    val tint = if (isDanger) Danger else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = tint)
    }
}
