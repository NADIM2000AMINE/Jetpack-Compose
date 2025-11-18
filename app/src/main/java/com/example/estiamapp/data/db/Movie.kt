package com.example.estiamapp.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey


enum class MovieStatus {
    WATCHED,
    WATCHING,
    TO_WATCH
}

@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val status: MovieStatus,
    val rating: Int? = null
)