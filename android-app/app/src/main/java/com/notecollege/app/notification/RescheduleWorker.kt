package com.notecollege.app.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.notecollege.app.data.db.NoteDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * Worker yang berjalan setelah reboot untuk mendaftar ulang semua alarm
 * dari catatan yang masih punya deadline di masa depan.
 */
@HiltWorker
class RescheduleWorker @AssistedInject constructor(
    @Assisted context:       Context,
    @Assisted workerParams:  WorkerParameters,
    private val noteDao:     NoteDao,
    private val scheduler:   AlarmScheduler,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val now   = System.currentTimeMillis()
            val notes = noteDao.getAllNotes().first()

            // Jadwalkan ulang hanya catatan yang deadlinenya masih di depan
            notes
                .filter { it.deadline != null && it.deadline > now }
                .forEach { scheduler.schedule(it) }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
