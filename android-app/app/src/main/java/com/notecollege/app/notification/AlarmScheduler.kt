package com.notecollege.app.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.notecollege.app.data.model.Note
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Menjadwalkan dan membatalkan alarm menggunakan AlarmManager.
 *
 * Strategi alarm per catatan ber-deadline:
 *   - H-1  (24 jam sebelum deadline)
 *   - H-0 jam 08:00 (pagi hari deadline)
 *   - Tepat saat deadline
 */
@Singleton
class AlarmScheduler @Inject constructor(
    private val context: Context,
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    // ── Request code per slot agar tidak bentrok ──────────────────────────────
    private fun rcH1(noteId: Long)   = (noteId * 10 + 1).toInt()
    private fun rcAm(noteId: Long)   = (noteId * 10 + 2).toInt()
    private fun rcExact(noteId: Long) = (noteId * 10 + 3).toInt()

    /**
     * Jadwalkan semua alarm untuk satu catatan.
     * Alarm yang sudah lewat diabaikan secara otomatis.
     */
    fun schedule(note: Note) {
        val deadline = note.deadline ?: return
        val now      = System.currentTimeMillis()

        // H-1
        val oneDayBefore = deadline - 24 * 60 * 60 * 1000L
        if (oneDayBefore > now) {
            setAlarm(
                triggerAt  = oneDayBefore,
                noteId     = note.id,
                noteTitle  = note.title,
                message    = "Deadline besok: ${note.title}",
                requestCode = rcH1(note.id),
            )
        }

        // Pagi hari deadline (08:00)
        val deadlineDateAt8 = midnightOf(deadline) + 8 * 60 * 60 * 1000L
        if (deadlineDateAt8 > now && deadlineDateAt8 < deadline) {
            setAlarm(
                triggerAt  = deadlineDateAt8,
                noteId     = note.id,
                noteTitle  = note.title,
                message    = "Deadline hari ini: ${note.title}",
                requestCode = rcAm(note.id),
            )
        }

        // Tepat deadline
        if (deadline > now) {
            setAlarm(
                triggerAt  = deadline,
                noteId     = note.id,
                noteTitle  = note.title,
                message    = "⚠️ Deadline sekarang! ${note.title}",
                requestCode = rcExact(note.id),
            )
        }
    }

    /**
     * Batalkan semua alarm untuk catatan ini (saat dihapus / deadline diubah).
     */
    fun cancel(noteId: Long) {
        listOf(rcH1(noteId), rcAm(noteId), rcExact(noteId)).forEach { rc ->
            val pi = buildPendingIntent(noteId, "", "", rc, PendingIntent.FLAG_NO_CREATE)
            pi?.let { alarmManager.cancel(it); it.cancel() }
        }
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    private fun setAlarm(
        triggerAt:   Long,
        noteId:      Long,
        noteTitle:   String,
        message:     String,
        requestCode: Int,
    ) {
        val pi = buildPendingIntent(noteId, noteTitle, message, requestCode, PendingIntent.FLAG_IMMUTABLE)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            // Fallback ke inexact alarm kalau izin belum diberikan
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun buildPendingIntent(
        noteId:      Long,
        noteTitle:   String,
        message:     String,
        requestCode: Int,
        flags:       Int,
    ): PendingIntent? {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(NotificationHelper.EXTRA_NOTE_ID,    noteId)
            putExtra(NotificationHelper.EXTRA_NOTE_TITLE, noteTitle)
            putExtra(NotificationHelper.EXTRA_NOTE_MSG,   message)
        }
        return PendingIntent.getBroadcast(context, requestCode, intent, flags)
    }

    /** Ambil epoch midnight dari sebuah timestamp */
    private fun midnightOf(epochMs: Long): Long {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = epochMs
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
