package com.example.estiamapp.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters


class MovieStatusConverter {
    @TypeConverter
    fun fromStatus(status: MovieStatus): String = status.name

    @TypeConverter
    fun toStatus(name: String): MovieStatus = MovieStatus.valueOf(name)
}

@Database(entities = [Movie::class], version = 1, exportSchema = false)
@TypeConverters(MovieStatusConverter::class)
abstract class MovieDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao

    companion object {
        @Volatile
        private var INSTANCE: MovieDatabase? = null

        fun getDatabase(context: Context): MovieDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MovieDatabase::class.java,
                    "movie_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}