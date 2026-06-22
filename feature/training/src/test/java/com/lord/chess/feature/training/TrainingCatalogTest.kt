package com.lord.chess.feature.training

import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.GameStatus
import com.lord.chess.core.chess.model.Move
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class TrainingCatalogTest {
    private val engine = GameEngine()
    private val verifier = SolutionVerifier(engine)

    @Test
    fun allCatalogExercisesCanBeSolvedByConfiguredMoves() {
        TrainingCatalog.exercises.forEach { exercise ->
            var attemptedMoves = emptyList<Move>()

            exercise.solution.forEachIndexed { index, move ->
                attemptedMoves = attemptedMoves + move
                val result = verifier.verify(exercise, attemptedMoves)

                if (index == exercise.solution.lastIndex) {
                    assertTrue(
                        "${exercise.id} should be solved after its configured solution.",
                        result is VerificationResult.Solved,
                    )
                } else {
                    assertTrue(
                        "${exercise.id} should accept step ${index + 1} as partial progress.",
                        result is VerificationResult.Partial,
                    )
                }
            }
        }
    }

    @Test
    fun configuredStepsAreSelectableFromTrainingPositions() {
        TrainingCatalog.exercises.forEach { exercise ->
            var snapshot: GameSnapshot = engine.fromFen(exercise.fen).copy(status = GameStatus.ongoing)

            exercise.solution.forEachIndexed { index, expectedMove ->
                val legalMoves = engine.legalMovesFrom(snapshot, expectedMove.from)
                assertTrue(
                    "${exercise.id} step ${index + 1} should expose $expectedMove as a legal move.",
                    legalMoves.any { it.sameAs(expectedMove) },
                )

                val result = verifier.verify(exercise, exercise.solution.take(index + 1))
                snapshot = when (result) {
                    is VerificationResult.Partial -> result.snapshot
                    is VerificationResult.Solved -> result.finalSnapshot
                    VerificationResult.Incorrect -> {
                        fail("${exercise.id} step ${index + 1} was marked incorrect.")
                        snapshot
                    }
                    is VerificationResult.Error -> {
                        fail("${exercise.id} step ${index + 1} failed: ${result.message}")
                        snapshot
                    }
                }
            }
        }
    }

    private fun Move.sameAs(other: Move): Boolean =
        from == other.from && to == other.to && promotion == other.promotion
}
