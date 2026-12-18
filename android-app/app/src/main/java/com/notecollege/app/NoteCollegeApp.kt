package com.notecollege.app

import android.app.Application
import androidx.work.Configuration
import com.notecollege.app.notification.DailySummaryWorker
import com.notecollege.app.notification.NotificationHelper
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application class — entry point Hilt + inisialisasi notifikasi.
 * Implementasikan Configuration.Provider agar WorkManager pakai HiltWorkerFactory.
 */
@HiltAndroidApp
class NoteCollegeApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workManagerConfig: Configuration

    override val workManagerConfiguration: Configuration
        get() = workManagerConfig

    override fun onCreate() {
        super.onCreate()

        // Buat semua notification channel (aman dipanggil berulang)
        NotificationHelper.createChannels(this)

        // Jadwalkan ringkasan harian jam 08:00
        DailySummaryWorker.schedule(this)
    }
}
