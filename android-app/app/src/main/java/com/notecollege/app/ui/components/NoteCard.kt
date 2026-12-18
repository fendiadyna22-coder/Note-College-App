package com.notecollege.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notecollege.app.data.model.Note
import com.notecollege.app.data.model.NoteColor
import com.notecollege.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// ─── Helper ───────────────────────────────────────────────────────────────────

fun NoteColor.toComposeColor(): Color = when (this) {
    NoteColor.DEFAULT -> NoteColorGray
    NoteColor.PURPLE  -> NoteColorPurple
    NoteColor.GREEN   -> NoteColorGreen
    NoteColor.BLUE    -> NoteColorBlue
    NoteColor.ORANGE  -> NoteColorOrange
    NoteColor.RED     -> NoteColorRed
}

fun relativeTime(epochMs: Long): String {
    val diff    = System.currentTimeMillis() - epochMs
    val minutes = diff / 60_000
    val hours   = diff / 3_600_000
    val days    = diff / 86_400_000
    return when {
        minutes < 1  -> "baru saja"
        minutes < 60 -> "$minutes mnt lalu"
        hours   < 24 -> "$hours j lalu"
        days    == 1L -> "kemarin"
        days    <  7  -> "$days hari lalu"
        else          -> SimpleDateFormat("dd MMM yyyy", Locale("id")).format(Date(epochMs))
    }
}

// ─── Component ────────────────────────────────────────────────────────────────

@Composable
fun NoteCard(
    note:        Note,
    folderName:  String? = null,
    onClick:     () -> Unit,
    onMoreClick: () -> Unit,
    modifier:    Modifier = Modifier,
) {
    Card(
        modifier  = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(14.dp, 12.dp)) {

            // ── Header ───────────────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Warna dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(note.color.toComposeColor())
                )
                Spacer(Modifier.width(8.dp))

                // Judul
                Text(
                    text     = note.title,
                    style    = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                // Pin indicator
                if (note.isPinned) {
                    Icon(
                        imageVector        = Icons.Filled.PushPin,
                        contentDescription = "Pinned",
                        tint               = Primary,
                        modifier           = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }

                // More button
                IconButton(onClick = onMoreClick, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector        = Icons.Filled.MoreVert,
                        contentDescription = "Opsi",
                        tint               = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // ── Preview ───────────────────────────────────────────────────────
            val preview = note.preview()
            if (preview.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text     = preview,
                    style    = MaterialTheme.typography.bodySmall,
                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // ── Footer ────────────────────────────────────────────────────────
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (!folderName.isNullOrEmpty()) {
                    Text("📁 $folderName", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("·", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(relativeTime(note.updatedAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("·", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${note.readTimeMinutes()} mnt baca", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
