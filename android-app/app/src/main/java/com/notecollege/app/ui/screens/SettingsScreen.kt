package com.notecollege.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.notecollege.app.ui.components.BottomNavBar
import com.notecollege.app.ui.theme.Danger
import com.notecollege.app.ui.theme.Primary
import com.notecollege.app.ui.theme.PrimaryLight
import com.notecollege.app.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    var darkMode   by remember { mutableStateOf(false) }
    var autoSave   by remember { mutableStateOf(true)  }

    Scaffold(
        topBar    = { TopAppBar(title = { Text("Pengaturan") }) },
        bottomBar = { BottomNavBar(navController) },
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {

            // ── Profile card ──────────────────────────────────────────────────
            Card(
                shape     = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier  = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier          = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Primary, PrimaryLight))),
                    ) {
                        Text("F", style = MaterialTheme.typography.titleLarge, color = White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Farhan Maulana", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("farhan@email.com", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Tampilan ──────────────────────────────────────────────────────
            SectionLabel("TAMPILAN")
            SettingsGroup {
                SettingsToggle(icon = Icons.Outlined.DarkMode,    label = "Mode Gelap",  checked = darkMode,  onToggle = { darkMode = it })
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                SettingsNav(icon = Icons.Outlined.FormatSize,     label = "Ukuran Font")
            }

            // ── Catatan ───────────────────────────────────────────────────────
            SectionLabel("CATATAN")
            SettingsGroup {
                SettingsToggle(icon = Icons.Outlined.Save,        label = "Auto-simpan", checked = autoSave,  onToggle = { autoSave = it })
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                SettingsNav(icon = Icons.Outlined.Description,    label = "Format Default")
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                SettingsNav(icon = Icons.Outlined.Delete,         label = "Tempat Sampah")
            }

            // ── Backup ────────────────────────────────────────────────────────
            SectionLabel("BACKUP & SINKRONISASI")
            SettingsGroup {
                SettingsNav(icon = Icons.Outlined.Cloud,          label = "Backup ke Cloud")
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                SettingsNav(icon = Icons.Outlined.Upload,         label = "Ekspor Catatan")
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                SettingsNav(icon = Icons.Outlined.Download,       label = "Impor Catatan")
            }

            // ── Lainnya ───────────────────────────────────────────────────────
            SectionLabel("LAINNYA")
            SettingsGroup {
                SettingsNav(icon = Icons.Outlined.Notifications,  label = "Notifikasi")
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                SettingsNav(icon = Icons.Outlined.Info,           label = "Tentang Aplikasi")
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                SettingsNav(icon = Icons.Outlined.Logout,         label = "Keluar", isDanger = true)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

// ─── Helper composables ───────────────────────────────────────────────────────

@Composable
private fun SectionLabel(text: String) {
    Text(
        text     = text,
        style    = MaterialTheme.typography.labelSmall,
        color    = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier  = Modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsToggle(
    icon:     ImageVector,
    label:    String,
    checked:  Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, label, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
private fun SettingsNav(
    icon:      ImageVector,
    label:     String,
    isDanger:  Boolean = false,
    onClick:   () -> Unit = {},
) {
    val tint = if (isDanger) Danger else MaterialTheme.colorScheme.onSurface

    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, label, tint = if (isDanger) Danger else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = tint, modifier = Modifier.weight(1f))
        if (!isDanger) Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
