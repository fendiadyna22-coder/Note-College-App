package com.notecollege.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.*
import java.util.concurrent.TimeUnit

/**
 * Setelah device reboot, semua alarm AlarmManager hilang.
 * BootReceiver mendeteksi reboot dan meminta RescheduleWorker
 * untuk mendaftarkan ulang semua alarm dari database.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        // Jalankan RescheduleWorker sesegera mungkin (delay 10 detik agar DB siap)
        val request = OneTimeWorkRequestBuilder<RescheduleWorker>()
            .setInitialDelay(10, TimeUnit.SECONDS)
            .setConstraints(Constraints.Builder().build())
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }
}
