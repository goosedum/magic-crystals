package com.crystalgame.magical.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerEntity::class,
        LevelProgressEntity::class,
        AchievementEntity::class,
        BoosterEntity::class,
        LeaderboardEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun levelDao(): LevelDao
    abstract fun achievementDao(): AchievementDao
    abstract fun boosterDao(): BoosterDao
    abstract fun leaderboardDao(): LeaderboardDao

    companion object {
        private const val DB_NAME = "magical_crystals.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
