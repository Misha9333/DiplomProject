package com.lord.chess.feature.training

import com.lord.chess.core.chess.engine.GameEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TrainingModule {
    @Provides
    @Singleton
    fun provideSolutionVerifier(gameEngine: GameEngine): SolutionVerifier = SolutionVerifier(gameEngine)
}
