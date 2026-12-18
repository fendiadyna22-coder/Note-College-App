package com.notecollege.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.notecollege.app.notification.RequestNotificationPermissions
import com.notecollege.app.ui.NoteCollegeNavGraph
import com.notecollege.app.ui.theme.NoteCollegeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NoteCollegeTheme {
                // Minta izin notifikasi & alarm saat app pertama buka
                RequestNotificationPermissions()

                NoteCollegeNavGraph()
            }
        }
    }
}
