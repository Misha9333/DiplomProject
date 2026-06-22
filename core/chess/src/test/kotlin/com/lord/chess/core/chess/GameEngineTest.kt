package com.lord.chess.core.chess

import com.lord.chess.core.chess.engine.Fen
import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.model.GameOutcome
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.MoveTag
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.PieceType
import com.lord.chess.core.chess.model.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {
    private val engine = GameEngine()

    @Test
    fun initialPositionHasTwentyLegalMoves() {
        val game = engine.newGame()

        assertEquals(20, engine.legalMoves(game).size)
    }

    @Test
    fun foolsMateEndsInCheckmate() {
        var game = engine.newGame()

        game = game.play("f2", "f3")
        game = game.play("e7", "e5")
        game = game.play("g2", "g4")
        game = game.play("d8", "h4")

        assertEquals(GameOutcome.CHECKMATE, game.status.outcome)
        assertEquals(PieceColor.BLACK, game.status.winner)
        assertEquals(PieceColor.WHITE, game.status.checkedKing)
    }

    @Test
    fun enPassantIsGeneratedAndApplied() {
        var game = engine.fromFen("8/8/8/3pP3/8/8/8/4K2k w - d6 0 1")

        val enPassant = engine.legalMovesFrom(game, Square.fromName("e5"))
            .single { it.to == Square.fromName("d6") }
        game = engine.play(game, enPassant)

        assertEquals(MoveTag.EN_PASSANT, game.history.last().tag)
        assertEquals(null, game.board.pieceAt(Square.fromName("d5")))
        assertEquals(PieceColor.WHITE, game.board.pieceAt(Square.fromName("d6"))?.color)
    }

    @Test
    fun castlingMovesAreAvailableWhenPathIsClearAndSafe() {
        val game = engine.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")

        val kingMoves = engine.legalMovesFrom(game, Square.fromName("e1")).map { it.to.name }

        assertTrue("Expected white king-side castle.", "g1" in kingMoves)
        assertTrue("Expected white queen-side castle.", "c1" in kingMoves)
    }

    @Test
    fun pawnPromotionGeneratesFourChoices() {
        val game = engine.fromFen("8/P7/8/8/8/8/8/4K2k w - - 0 1")

        val promotions = engine.legalMovesFrom(game, Square.fromName("a7"))
            .filter { it.to == Square.fromName("a8") }
            .mapNotNull { it.promotion }
            .toSet()

        assertEquals(setOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT), promotions)
    }

    @Test
    fun fenRoundTripKeepsPositionFields() {
        val fen = "r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 17 42"
        val snapshot = Fen.decode(fen)

        assertEquals(fen, Fen.encode(snapshot))
    }

    private fun com.lord.chess.core.chess.model.GameSnapshot.play(from: String, to: String) =
        engine.play(this, Move(Square.fromName(from), Square.fromName(to)))
}
