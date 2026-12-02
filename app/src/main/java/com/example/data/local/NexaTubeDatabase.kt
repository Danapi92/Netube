package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        HistoryEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NexaTubeDatabase : RoomDatabase() {
    abstract fun nexaTubeDao(): NexaTubeDao

    companion object {
        @Volatile
        private var INSTANCE: NexaTubeDatabase? = null

        fun getInstance(context: Context): NexaTubeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NexaTubeDatabase::class.java,
                    "nexatube_ai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
