package com.example.estiamapp.work

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.estiamapp.R
import com.example.estiamapp.data.db.MovieDao
import com.example.estiamapp.notifications.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class DailyMovieReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val movieDao: MovieDao
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

                return Result.success()
            }
        }
        val watchingMovie = movieDao.getAnyWatchingMovie()
        val message: String? = if (watchingMovie != null) {
            "Complete your movie : ${watchingMovie.title} !"
        } else {

            val toWatchMovie = movieDao.getAnyToWatchMovie()
            if (toWatchMovie != null) {
                "Let's watch this movie : ${toWatchMovie.title} !"
            } else {
                null
            }
        }


        if (message != null) {

            showNotification("Movie Reminder", message)
        }

        return Result.success()
    }

    private fun showNotification(title: String, message: String) {
        val notificationId = 123 // ID unique pour ce type de notification

        val builder = NotificationCompat.Builder(context, "MOVIE_CHANNEL_ID") // Assurez-vous que ce channel est créé
            .setSmallIcon(R.drawable.ic_launcher_foreground) // 👈 Mettez une vraie icône
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        with(NotificationManagerCompat.from(context)) {
            notify(notificationId, builder.build())
        }
    }
}