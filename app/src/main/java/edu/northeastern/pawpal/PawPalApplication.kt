package edu.northeastern.pawpal
/*
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.BuildConfig
import com.google.firebase.FirebaseApp
import edu.northeastern.pawpal.di.appModule
import edu.northeastern.pawpal.di.repositoryModule
import edu.northeastern.pawpal.di.useCaseModule
import edu.northeastern.pawpal.di.viewModelModule
import edu.northeastern.pawpal.util.Constants
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class PawPalApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        Timber.d("PawPal Application starting...")

        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
            Timber.d("Firebase initialized successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Firebase")
        }

        // Initialize Koin for Dependency Injection
        try {
            startKoin {
                androidLogger(Level.ERROR)
                androidContext(this@PawPalApplication)
                modules(
                    listOf(
                        appModule,
                        repositoryModule,
                        useCaseModule,
                        viewModelModule
                    )
                )
            }
            Timber.d("Koin initialized successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Koin")
        }

        // Create Notification Channels (for Android 8.0+)
        createNotificationChannels()

        Timber.d("PawPal Application initialized successfully")
    }

    /**
     * Create notification channels for Android 8.0 and above
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)

            // Booking notifications channel
            val bookingChannel = NotificationChannel(
                Constants.CHANNEL_ID_BOOKING,
                Constants.CHANNEL_NAME_BOOKING,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = Constants.CHANNEL_DESCRIPTION_BOOKING
                enableLights(true)
                enableVibration(true)
            }

            // Reminder notifications channel
            val reminderChannel = NotificationChannel(
                Constants.CHANNEL_ID_REMINDER,
                Constants.CHANNEL_NAME_REMINDER,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = Constants.CHANNEL_DESCRIPTION_REMINDER
                enableLights(true)
            }

            // Messages notifications channel
            val messagesChannel = NotificationChannel(
                Constants.CHANNEL_ID_MESSAGES,
                Constants.CHANNEL_NAME_MESSAGES,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = Constants.CHANNEL_DESCRIPTION_MESSAGES
                enableLights(true)
                enableVibration(true)
            }

            // Register all channels
            notificationManager.createNotificationChannel(bookingChannel)
            notificationManager.createNotificationChannel(reminderChannel)
            notificationManager.createNotificationChannel(messagesChannel)

            Timber.d("✅ Notification channels created")
        }
    }
}

 */

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import edu.northeastern.pawpal.di.appModule
import edu.northeastern.pawpal.di.repositoryModule
import edu.northeastern.pawpal.di.useCaseModule
import edu.northeastern.pawpal.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class PawPalApplication : Application() {

    init {
        Log.wtf("PawPal", "═══════════════════════════════════")
        Log.wtf("PawPal", " CLASS INIT BLOCK CALLED")
        Log.wtf("PawPal", "═══════════════════════════════════")
    }

    override fun onCreate() {
        super.onCreate()

        Log.wtf("PawPal", "═══════════════════════════════════")
        Log.wtf("PawPal", " ONCREATE() CALLED")
        Log.wtf("PawPal", " Package: ${packageName}")
        Log.wtf("PawPal", "═══════════════════════════════════")

        // Firebase
        try {
            FirebaseApp.initializeApp(this)
            Log.wtf("PawPal", " Firebase OK")
        } catch (e: Exception) {
            Log.wtf("PawPal", " Firebase Error: ${e.message}", e)
        }

        // Koin
        try {
            Log.wtf("PawPal", " Starting Koin...")

            startKoin {
                androidLogger(Level.ERROR)
                androidContext(this@PawPalApplication)
                modules(
                    listOf(
                        appModule,
                        repositoryModule,
                        useCaseModule,
                        viewModelModule
                    )
                )
            }

            Log.wtf("PawPal", " KOIN STARTED SUCCESSFULLY")

        } catch (e: Exception) {
            Log.wtf("PawPal", " Koin Error: ${e.message}", e)
        }

        Log.wtf("PawPal", " Application Ready")
    }
}