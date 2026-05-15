package com.example.janaushadhi

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import com.example.janaushadhi.util.LanguageManager
import com.example.janaushadhi.util.LocaleHelper
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class JanAushadhiApp : Application() {
    
    companion object {
        private const val TAG = "JanAushadhiApp"
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(base))
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: START")
        
        try {
            // Firebase setup - Minimal & Safe
            // Most initialization is handled by the google-services auto-initializer
            try {
                if (FirebaseApp.getApps(this).isEmpty()) {
                    FirebaseApp.initializeApp(this)
                    Log.d(TAG, "Firebase initialized manually")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Firebase init error", e)
            }
            
            // Notification channel
            createNotificationChannel()
            
            // Initial Locale - Apply saved language
            val savedLang = LanguageManager.getSavedLanguage(this)
            LanguageManager.setLocale(savedLang)
            Log.d(TAG, "Saved language applied: $savedLang")
            
            Log.d(TAG, "onCreate: END (SUCCESS)")
        } catch (e: Exception) {
            Log.e(TAG, "FATAL during JanAushadhiApp.onCreate", e)
        }
    }

    private fun createNotificationChannel() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Use localized context for strings
                val localizedContext = LocaleHelper.onAttach(this)
                val name = localizedContext.getString(R.string.reminders)
                val descriptionText = localizedContext.getString(R.string.notification_channel_description)
                val importance = NotificationManager.IMPORTANCE_HIGH
                val channel = NotificationChannel("medicine_reminder_channel", name, importance).apply {
                    description = descriptionText
                }
                val notificationManager: NotificationManager =
                    getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(channel)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Notification channel error", e)
        }
    }
}
