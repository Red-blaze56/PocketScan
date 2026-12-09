package com.example.pocketscan.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DocumentEntity::class, FolderEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class PocketScanDatabase : RoomDatabase() {

    abstract fun documentDao(): DocumentDao

    companion object {
        fun create(context: Context): PocketScanDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                PocketScanDatabase::class.java,
                "pocketscan.db",
            ).build()
    }
}