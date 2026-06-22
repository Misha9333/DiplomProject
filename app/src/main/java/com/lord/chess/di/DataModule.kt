package com.lord.chess.di

import android.content.Context
import androidx.room.Room
import com.lord.chess.core.chess.repository.MatchHistoryRepository
import com.lord.chess.core.chess.repository.SavedGameRepository
import com.lord.chess.core.database.ChessDatabase
import com.lord.chess.core.database.dao.MatchHistoryDao
import com.lord.chess.core.database.dao.SavedGameDao
import com.lord.chess.core.database.repository.RoomMatchHistoryRepository
import com.lord.chess.core.database.repository.RoomSavedGameRepository
import com.lord.chess.core.datastore.UserSettingsDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideChessDatabase(
        @ApplicationContext context: Context,
    ): ChessDatabase {
        return Room.databaseBuilder(
            context,
            ChessDatabase::class.java,
            "chess.db",
        )
            .addMigrations(ChessDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideSavedGameDao(database: ChessDatabase): SavedGameDao = database.savedGameDao()

    @Provides
    fun provideMatchHistoryDao(database: ChessDatabase): MatchHistoryDao = database.matchHistoryDao()

    @Provides
    @Singleton
    fun provideSavedGameRepository(dao: SavedGameDao): SavedGameRepository {
        return RoomSavedGameRepository(dao)
    }

    @Provides
    @Singleton
    fun provideMatchHistoryRepository(dao: MatchHistoryDao): MatchHistoryRepository {
        return RoomMatchHistoryRepository(dao)
    }

    @Provides
    @Singleton
    fun provideUserSettingsDataSource(
        @ApplicationContext context: Context,
    ): UserSettingsDataSource = UserSettingsDataSource(context)
}
