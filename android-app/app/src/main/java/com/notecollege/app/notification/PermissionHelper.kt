package com.notecollege.app.notification

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

/**
 * Composable helper untuk meminta izin POST_NOTIFICATIONS (Android 13+)
 * dan izin SCHEDULE_EXACT_ALARM (Android 12+).
 *
 * Panggil di MainActivity atau screen awal.
 */
@Composable
fun RequestNotificationPermissions() {
    val context = LocalContext.current

    // ── POST_NOTIFICATIONS (Android 13+) ──────────────────────────────────────
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        var showRationale by remember { mutableStateOf(false) }

        val launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (!granted) showRationale = true
        }

        LaunchedEffect(Unit) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (showRationale) {
            AlertDialog(
                onDismissRequest = { showRationale = false },
                title   = { Text("Izin Notifikasi") },
                text    = { Text("Aktifkan izin notifikasi agar pengingat deadline bisa tampil.") },
                confirmButton = {
                    TextButton(onClick = {
                        showRationale = false
                        openAppSettings(context)
                    }) { Text("Buka Pengaturan") }
                },
                dismissButton = {
                    TextButton(onClick = { showRationale = false }) { Text("Nanti") }
                },
            )
        }
    }

    // ── SCHEDULE_EXACT_ALARM (Android 12+) ───────────────────────────────────
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        var showExactAlarmDialog by remember { mutableStateOf(!alarmManager.canScheduleExactAlarms()) }

        if (showExactAlarmDialog) {
            AlertDialog(
                onDismissRequest = { showExactAlarmDialog = false },
                title   = { Text("Izin Alarm Tepat Waktu") },
                text    = { Text("Untuk alarm deadline yang tepat waktu, aktifkan izin 'Alarm & Reminder' di Pengaturan.") },
                confirmButton = {
                    TextButton(onClick = {
                        showExactAlarmDialog = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                            )
                        }
                    }) { Text("Buka Pengaturan") }
                },
                dismissButton = {
                    TextButton(onClick = { showExactAlarmDialog = false }) { Text("Nanti") }
                },
            )
        }
    }
}

private fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
    )
}
