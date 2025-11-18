package com.example.estiamapp.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.estiamapp.data.db.MovieDao
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.tasks.await

@HiltWorker
class SyncMovieWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,

    private val movieDao: MovieDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_MOVIE_ID = "KEY_MOVIE_ID"
    }

    override suspend fun doWork(): Result {
        try {
            val movieId = inputData.getInt(KEY_MOVIE_ID, -1)
            if (movieId == -1) {
                return Result.failure()
            }

            val userId = auth.currentUser?.uid
            if (userId == null) {
                return Result.failure()
            }

            val movie = movieDao.getMovieById(movieId)
            if (movie == null) {
                return Result.failure()
            }
            firestore.collection("users").document(userId)
                .collection("movies").document(movie.id.toString())
                .set(movie)
                .await()

            return Result.success()

        } catch (e: Exception) {

            return Result.retry()
        }
    }
}