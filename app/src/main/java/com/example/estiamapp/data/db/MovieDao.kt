package com.example.estiamapp.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import androidx.room.Delete

@Dao
interface MovieDao {

    @Insert
    suspend fun insertMovie(movie: Movie): Long

    @Update
    suspend fun updateMovie(movie: Movie)

    @Delete
    suspend fun deleteMovie(movie: Movie)
    @Query("SELECT * FROM movies")
    fun getAllMovies(): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE id = :id")
    suspend fun getMovieById(id: Int): Movie?

    @Query("SELECT * FROM movies WHERE status = 'WATCHED'")
    fun getWatchedMovies(): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE status = 'WATCHING'")
    fun getWatchingMovies(): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE status = 'TO_WATCH'")
    fun getToWatchMovies(): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE status = 'WATCHING' LIMIT 1")
    suspend fun getAnyWatchingMovie(): Movie?

    @Query("SELECT * FROM movies WHERE status = 'TO_WATCH' LIMIT 1")
    suspend fun getAnyToWatchMovie(): Movie?
}