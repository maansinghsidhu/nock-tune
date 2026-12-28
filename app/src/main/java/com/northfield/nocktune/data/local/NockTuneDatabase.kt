package com.northfield.nocktune.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BowSetupEntity::class,
        ArrowBuildEntity::class,
        TargetSessionEntity::class,
        PaperTuneLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class NockTuneDatabase : RoomDatabase() {
    abstract fun dao(): NockTuneDao

    companion object {
        @Volatile
        private var instance: NockTuneDatabase? = null

        fun getInstance(context: Context): NockTuneDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NockTuneDatabase::class.java,
                    "nocktune.db",
                ).build().also { instance = it }
            }
        }
    }
}
