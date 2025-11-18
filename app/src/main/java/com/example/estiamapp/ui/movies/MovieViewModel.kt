package com.example.estiamapp.ui.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import com.example.estiamapp.data.db.Movie
import com.example.estiamapp.data.db.MovieDao
import com.example.estiamapp.data.db.MovieStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.work.*
import com.example.estiamapp.work.SyncMovieWorker
import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import com.example.estiamapp.work.DeleteMovieWorker

sealed class MovieUiEvent {
    data class ShowRateSnackbar(val movie: Movie) : MovieUiEvent()
}

@HiltViewModel
class MovieViewModel@Inject constructor(
    private val dao: MovieDao,
    private val workManager: WorkManager
) : ViewModel() {


    private val _eventChannel = Channel<MovieUiEvent>()
    val uiEvents = _eventChannel.receiveAsFlow()

    val watchedMovies = dao.getWatchedMovies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchingMovies = dao.getWatchingMovies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val toWatchMovies = dao.getToWatchMovies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())



    fun addMovie(title: String, status: MovieStatus, context: Context) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val movie = Movie(title = title, status = status)
            val newId = dao.insertMovie(movie)

            // AFFICHER LE TOAST
            Toast.makeText(context, "Movie added to your list !", Toast.LENGTH_SHORT).show()

            val addedMovie = dao.getMovieById(newId.toInt())
            if(addedMovie != null) {
                _eventChannel.send(MovieUiEvent.ShowRateSnackbar(addedMovie))
            }

            enqueueSyncWorker(newId.toInt())
        }
    }

    fun updateRating(movie: Movie, rating: Int) {
        viewModelScope.launch {
            val validRating = rating.coerceIn(1, 10)
            // 1. Met à jour le film dans Room
            dao.updateMovie(movie.copy(rating = validRating))
            // 2. Lance la synchronisation pour ce film
            enqueueSyncWorker(movie.id)
        }
    }

    fun deleteMovie(movie: Movie) {
        viewModelScope.launch {
            dao.deleteMovie(movie)
        }
    }

    fun undoDelete(movie: Movie) {
        viewModelScope.launch {
            dao.insertMovie(movie)
        }
    }

    fun confirmDelete(movie: Movie) {
        val workData = workDataOf(SyncMovieWorker.KEY_MOVIE_ID to movie.id.toString())

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()


        val deleteRequest = OneTimeWorkRequestBuilder<DeleteMovieWorker>()
            .setInputData(workData)
            .setConstraints(constraints)
            .build()

        workManager.enqueue(deleteRequest)
    }
    private fun enqueueSyncWorker(movieId: Int) {
        // 1. Prépare les données à envoyer (l'ID du film)
        val workData = workDataOf(SyncMovieWorker.KEY_MOVIE_ID to movieId)

        // 2. Définit les contraintes (besoin d'Internet)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // 3. Crée la requête
        val syncRequest = OneTimeWorkRequestBuilder<SyncMovieWorker>()
            .setInputData(workData)
            .setConstraints(constraints)
            .build()

        // 4. L'envoie à WorkManager
        workManager.enqueue(syncRequest)
    }
}

