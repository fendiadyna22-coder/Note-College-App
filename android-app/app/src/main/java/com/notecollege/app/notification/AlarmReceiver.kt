package com.notecollege.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver yang dipanggil AlarmManager saat alarm tiba.
 * Tugasnya sederhana: tampilkan notifikasi via NotificationHelper.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val noteId    = intent.getLongExtra(NotificationHelper.EXTRA_NOTE_ID, -1L)
        val noteTitle = intent.getStringExtra(NotificationHelper.EXTRA_NOTE_TITLE) ?: return
        val message   = intent.getStringExtra(NotificationHelper.EXTRA_NOTE_MSG)   ?: return

        if (noteId == -1L) return

        NotificationHelper.showDeadlineNotification(
            context   = context,
            noteId    = noteId,
            noteTitle = noteTitle,
            message   = message,
        )
    }
}
