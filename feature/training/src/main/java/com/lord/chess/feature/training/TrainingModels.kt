package com.lord.chess.feature.training

import com.lord.chess.core.chess.model.Move

data class TrainingExercise(
    val id: String,
    val title: String,
    val description: String,
    val goal: String,
    val fen: String,
    val solution: List<Move>,
    val successMessage: String,
    val failureMessage: String,
    val explanation: String,
    val tag: PuzzleTag,
    val level: TrainingLevel = TrainingLevel.BEGINNER,
    val xpReward: Int = 25,
)

data class Lesson(
    val id: String,
    val title: String,
    val level: TrainingLevel,
    val steps: List<LessonStep>,
    val rewardXp: Int,
)

data class LessonStep(
    val id: String,
    val title: String,
    val description: String,
    val fen: String?,
    val expectedMoves: List<Move> = emptyList(),
)

data class Puzzle(
    val id: String,
    val title: String,
    val level: TrainingLevel,
    val fen: String,
    val solution: List<Move>,
    val tags: Set<PuzzleTag>,
)

enum class TrainingLevel {
    BASICS,
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
}

enum class PuzzleTag {
    CHECKMATE_IN_ONE,
    CHECKMATE_IN_TWO,
    CHECKMATE_IN_THREE,
    FORK,
    PIN,
    SKEWER,
    DISCOVERED_ATTACK,
    DEFLECTION,
    DECOY,
    OVERLOAD,
    X_RAY,
    QUEEN_WIN,
    ROOK_WIN,
    PAWN_BREAK,
    PROMOTION,
    KING_PAWN_ENDGAME,
    ROOK_ENDGAME,
    OPENING_TRAP,
    DEFENSIVE_RESOURCE,
}
