package com.lord.chess.feature.training

import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.Square

object StarterTrainingCatalog {
    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "basics-board",
            title = "Доска и координаты",
            level = TrainingLevel.BASICS,
            rewardXp = 25,
            steps = listOf(
                LessonStep(
                    id = "board-files-ranks",
                    title = "Вертикали и горизонтали",
                    description = "Узнайте, как обозначаются поля от a1 до h8.",
                    fen = "8/8/8/8/8/8/8/4K2k w - - 0 1",
                ),
            ),
        ),
        Lesson(
            id = "basics-checkmate",
            title = "Матовая комбинация",
            level = TrainingLevel.BEGINNER,
            rewardXp = 50,
            steps = listOf(
                LessonStep(
                    id = "queen-support",
                    title = "Ферзь с поддержкой короля",
                    description = "Используйте ферзя, чтобы поставить мат загнанному королю.",
                    fen = "7k/8/5KQ1/8/8/8/8/8 w - - 0 1",
                    expectedMoves = listOf(Move(Square.fromName("g6"), Square.fromName("g7"))),
                ),
            ),
        ),
    )

    val puzzles: List<Puzzle> = listOf(
        Puzzle(
            id = "mate-001",
            title = "Мат в один ход",
            level = TrainingLevel.BEGINNER,
            fen = "7k/8/5KQ1/8/8/8/8/8 w - - 0 1",
            solution = listOf(Move(Square.fromName("g6"), Square.fromName("g7"))),
            tags = setOf(PuzzleTag.CHECKMATE_IN_ONE),
        ),
    )
}
