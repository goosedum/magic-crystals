package com.crystalgame.magical.di

import android.content.Context
import com.crystalgame.magical.data.local.database.*
import com.crystalgame.magical.data.local.preferences.GamePreferences
import com.crystalgame.magical.data.repository.*
import com.crystalgame.magical.utils.SoundManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun providePlayerDao(database: AppDatabase): PlayerDao = database.playerDao()

    @Provides
    @Singleton
    fun provideLevelDao(database: AppDatabase): LevelDao = database.levelDao()

    @Provides
    @Singleton
    fun provideAchievementDao(database: AppDatabase): AchievementDao = database.achievementDao()

    @Provides
    @Singleton
    fun provideBoosterDao(database: AppDatabase): BoosterDao = database.boosterDao()

    @Provides
    @Singleton
    fun provideLeaderboardDao(database: AppDatabase): LeaderboardDao = database.leaderboardDao()

    @Provides
    @Singleton
    fun provideGamePreferences(@ApplicationContext context: Context): GamePreferences {
        return GamePreferences(context)
    }

    @Provides
    @Singleton
    fun provideSoundManager(@ApplicationContext context: Context): SoundManager {
        return SoundManager(context)
    }

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context = context

    @Provides
    @Singleton
    fun providePlayerRepository(
        playerDao: PlayerDao,
        achievementDao: AchievementDao,
        boosterDao: BoosterDao
    ): PlayerRepository {
        return PlayerRepository(playerDao, achievementDao, boosterDao)
    }

    @Provides
    @Singleton
    fun provideLevelRepository(
        levelDao: LevelDao,
        @ApplicationContext context: Context
    ): LevelRepository {
        return LevelRepository(levelDao, context)
    }

    @Provides
    @Singleton
    fun provideShopRepository(
        playerDao: PlayerDao,
        boosterDao: BoosterDao
    ): ShopRepository {
        return ShopRepository(playerDao, boosterDao)
    }

    @Provides
    @Singleton
    fun provideLeaderboardRepository(
        leaderboardDao: LeaderboardDao
    ): LeaderboardRepository {
        return LeaderboardRepository(leaderboardDao)
    }
}
