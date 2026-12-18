package com.notecollege.app.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.notecollege.app.ui.theme.Accent
import com.notecollege.app.ui.theme.Danger
import java.text.SimpleDateFormat
import java.util.*

/**
 * Baris deadline di editor catatan.
 * Tap → buka DatePicker lalu TimePicker secara berantai.
 * Tap X → hapus deadline.
 */
@Composable
fun DeadlinePicker(
    deadlineMs: Long?,
    onSet:      (Long) -> Unit,
    onClear:    () -> Unit,
    modifier:   Modifier = Modifier,
) {
    val context = LocalContext.current
    val fmt     = SimpleDateFormat("EEE, dd MMM yyyy · HH:mm", Locale("id"))

    val isOverdue = deadlineMs != null && deadlineMs < System.currentTimeMillis()
    val tint      = when {
        isOverdue             -> Danger
        deadlineMs != null    -> Accent
        else                  -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier  = modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(8.dp),
        color     = if (deadlineMs != null) tint.copy(alpha = .08f)
                    else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier          = Modifier
                .clickable { openDateTimePicker(context, deadlineMs, onSet) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector        = Icons.Outlined.Alarm,
                contentDescription = "Deadline",
                tint               = tint,
                modifier           = Modifier.size(20.dp),
            )

            Text(
                text     = if (deadlineMs != null) fmt.format(Date(deadlineMs))
                           else "Tambahkan deadline...",
                style    = MaterialTheme.typography.bodyMedium,
                color    = tint,
                modifier = Modifier.weight(1f),
            )

            if (isOverdue) {
                Text("Terlambat!", style = MaterialTheme.typography.labelSmall, color = Danger)
            }

            if (deadlineMs != null) {
                IconButton(
                    onClick  = onClear,
                    modifier = Modifier.size(24.dp),
                ) {
                    Icon(Icons.Outlined.Close, "Hapus deadline", tint = tint, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// ── Helper: buka DatePicker → TimePicker berantai ─────────────────────────────

private fun openDateTimePicker(
    context:    android.content.Context,
    currentMs:  Long?,
    onSet:      (Long) -> Unit,
) {
    val cal = Calendar.getInstance().apply {
        if (currentMs != null) timeInMillis = currentMs
    }

    DatePickerDialog(
        context,
        { _, year, month, day ->
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    val result = Calendar.getInstance().apply {
                        set(year, month, day, hour, minute, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    onSet(result.timeInMillis)
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true,  // 24 jam format
            ).show()
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH),
    ).also {
        // Minimal hari ini
        it.datePicker.minDate = System.currentTimeMillis()
    }.show()
}
