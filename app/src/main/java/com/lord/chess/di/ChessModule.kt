package com.lord.chess.di

import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.engine.LegalMoveGenerator
import com.lord.chess.core.chess.usecase.GetLegalMovesForSquareUseCase
import com.lord.chess.core.chess.usecase.NewGameUseCase
import com.lord.chess.core.chess.usecase.PlayMoveUseCase
import com.lord.chess.core.chess.usecase.UndoMoveUseCase
import com.lord.chess.core.stockfish.AdaptiveUciEngine
import com.lord.chess.core.stockfish.UciEngine
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ChessModule {
    @Provides
    @Singleton
    fun provideLegalMoveGenerator(): LegalMoveGenerator = LegalMoveGenerator()
    @Provides
    @Singleton
    fun provideGameEngine(moveGenerator: LegalMoveGenerator): GameEngine = GameEngine(moveGenerator)
    @Provides
    fun provideNewGameUseCase(engine: GameEngine): NewGameUseCase = NewGameUseCase(engine)
    @Provides
    fun providePlayMoveUseCase(engine: GameEngine): PlayMoveUseCase = PlayMoveUseCase(engine)
    @Provides
    fun provideGetLegalMovesForSquareUseCase(engine: GameEngine): GetLegalMovesForSquareUseCase {
        return GetLegalMovesForSquareUseCase(engine)
    }
    @Provides
    fun provideUndoMoveUseCase(engine: GameEngine): UndoMoveUseCase = UndoMoveUseCase(engine)
    @Provides
    @Singleton
    fun provideUciEngine(
        @ApplicationContext context: Context,
        gameEngine: GameEngine,
    ): UciEngine = AdaptiveUciEngine(context, gameEngine)
}

