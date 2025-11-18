package com.example.estiamapp

import android.app.Application
import androidx.work.Configuration
import androidx.work.WorkManager
import androidx.hilt.work.HiltWorkerFactory
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.*
import com.example.estiamapp.work.DailyMovieReminderWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit


@HiltAndroidApp
class EstiamApp : Application(), Configuration.Provider {


    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var workManager: WorkManager


    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        scheduleDailyMovieReminder()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Rappels de Films"
            val descriptionText = "Notifications pour vous rappeler de regarder des films"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel("MOVIE_CHANNEL_ID", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleDailyMovieReminder() {

        val targetTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }


        val now = Calendar.getInstance()
        if (targetTime.before(now)) {

            targetTime.add(Calendar.DAY_OF_YEAR, 1)
        }
        val initialDelay = targetTime.timeInMillis - now.timeInMillis


        val reminderRequest = PeriodicWorkRequestBuilder<DailyMovieReminderWorker>(
            24, TimeUnit.HOURS // Répéter toutes les 24h
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setConstraints(Constraints.Builder().build()) // (Vous pouvez ajouter des contraintes ex: batterie)
            .build()


        workManager.enqueueUniquePeriodicWork(
            "DailyMovieReminder",
            ExistingPeriodicWorkPolicy.KEEP,
            reminderRequest
        )
    }
}
