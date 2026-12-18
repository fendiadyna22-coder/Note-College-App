package com.notecollege.app.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.notecollege.app.data.db.NoteDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * Worker untuk mengirim ringkasan harian setiap pagi pukul 08:00.
 * Dijadwalkan sebagai PeriodicWorkRequest berulang setiap 24 jam.
 */
@HiltWorker
class DailySummaryWorker @AssistedInject constructor(
    @Assisted context:      Context,
    @Assisted workerParams: WorkerParameters,
    private val noteDao:    NoteDao,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val now      = System.currentTimeMillis()
            val tomorrow = now + 86_400_000L
            val notes    = noteDao.getAllNotes().first()

            val deadlineCount = notes.count { note ->
                note.deadline?.let { it in now..tomorrow } ?: false
            }

            NotificationHelper.showDailySummary(
                context       = applicationContext,
                totalNotes    = notes.size,
                deadlineCount = deadlineCount,
            )

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "daily_summary"

        /**
         * Jadwalkan ringkasan harian jam 08:00 setiap hari.
         * Gunakan ExistingPeriodicWorkPolicy.KEEP agar tidak duplikat.
         */
        fun schedule(context: Context) {
            val delay = delayUntil8am()

            val request = PeriodicWorkRequestBuilder<DailySummaryWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(false)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        /** Hitung milisekond sampai pukul 08:00 hari ini atau besok */
        private fun delayUntil8am(): Long {
            val now    = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 8)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (target.before(now)) target.add(Calendar.DAY_OF_YEAR, 1)
            return target.timeInMillis - now.timeInMillis
        }
    }
}
