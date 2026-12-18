package com.notecollege.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.notecollege.app.MainActivity
import com.notecollege.app.R

/**
 * Semua konstanta dan fungsi pembuatan notifikasi terpusat di sini.
 */
object NotificationHelper {

    // ── Channel IDs ───────────────────────────────────────────────────────────
    const val CHANNEL_DEADLINE = "ch_deadline"
    const val CHANNEL_REMINDER = "ch_reminder"
    const val CHANNEL_DAILY    = "ch_daily"

    // ── Extra keys ────────────────────────────────────────────────────────────
    const val EXTRA_NOTE_ID    = "note_id"
    const val EXTRA_NOTE_TITLE = "note_title"
    const val EXTRA_NOTE_MSG   = "note_message"

    // ── Notification ID base (note_id dipakai agar tiap catatan unik) ────────
    fun notifId(noteId: Long) = noteId.toInt()

    /**
     * Buat semua notification channel — panggil sekali saat app start.
     */
    fun createChannels(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_DEADLINE,
                "Pengingat Deadline",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description       = "Notifikasi H-1 dan saat deadline tiba"
                enableVibration   = true
                enableLights      = true
            }
        )

        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_REMINDER,
                "Pengingat Catatan",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Pengingat manual yang diset pengguna"
            }
        )

        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_DAILY,
                "Ringkasan Harian",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Ringkasan catatan dan deadline hari ini"
            }
        )
    }

    /**
     * Tampilkan notifikasi deadline segera.
     * Dipanggil oleh AlarmReceiver.
     */
    fun showDeadlineNotification(
        context:   Context,
        noteId:    Long,
        noteTitle: String,
        message:   String,
    ) {
        // Intent: tap notif → buka editor catatan terkait
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NOTE_ID, noteId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            noteId.toInt(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_DEADLINE)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("⏰ $noteTitle")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.ic_notification,
                "Lihat Catatan",
                pendingIntent,
            )
            .build()

        NotificationManagerCompat.from(context).notify(notifId(noteId), notification)
    }

    /**
     * Tampilkan notifikasi ringkasan harian.
     */
    fun showDailySummary(context: Context, totalNotes: Int, deadlineCount: Int) {
        val message = buildString {
            append("Kamu punya $totalNotes catatan.")
            if (deadlineCount > 0) append(" $deadlineCount deadline hari ini!")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("📓 Note College")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(9999, notification)
    }
}
