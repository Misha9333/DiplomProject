package com.lord.chess.feature.game.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lord.chess.core.chess.model.Piece
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.PieceType

@Composable
fun CapturedPiecesRow(
    title: String,
    pieces: List<Piece>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (pieces.isEmpty()) {
                Text(
                    text = "-",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                pieces.sortedByDescending { it.type.value }.forEach { piece ->
                    Text(
                        text = piece.symbol,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
        }
    }
}

private val PieceType.value: Int
    get() = when (this) {
        PieceType.QUEEN -> 9
        PieceType.ROOK -> 5
        PieceType.BISHOP -> 3
        PieceType.KNIGHT -> 3
        PieceType.PAWN -> 1
        PieceType.KING -> 0
    }

private val Piece.symbol: String
    get() = when (color) {
        PieceColor.WHITE -> when (type) {
            PieceType.KING -> "\u2654"
            PieceType.QUEEN -> "\u2655"
            PieceType.ROOK -> "\u2656"
            PieceType.BISHOP -> "\u2657"
            PieceType.KNIGHT -> "\u2658"
            PieceType.PAWN -> "\u2659"
        }
        PieceColor.BLACK -> when (type) {
            PieceType.KING -> "\u265A"
            PieceType.QUEEN -> "\u265B"
            PieceType.ROOK -> "\u265C"
            PieceType.BISHOP -> "\u265D"
            PieceType.KNIGHT -> "\u265E"
            PieceType.PAWN -> "\u265F"
        }
    }
