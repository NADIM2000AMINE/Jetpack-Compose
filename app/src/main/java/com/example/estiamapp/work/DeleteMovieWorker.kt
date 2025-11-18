package com.example.estiamapp.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.tasks.await

@HiltWorker
class DeleteMovieWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        try {
            val movieId = inputData.getString(SyncMovieWorker.KEY_MOVIE_ID)
            val userId = auth.currentUser?.uid

            if (movieId == null || userId == null) {
                return Result.failure()
            }

            // 4. Supprimer le document sur Firebase
            firestore.collection("users").document(userId)
                .collection("movies").document(movieId)
                .delete()
                .await()

            return Result.success()
        } catch (e: Exception) {
            return Result.retry()
        }
    }
}