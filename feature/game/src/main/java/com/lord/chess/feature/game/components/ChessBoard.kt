package com.lord.chess.feature.game.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.lord.chess.core.chess.model.Board
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.Piece
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.PieceType
import com.lord.chess.core.chess.model.Square
import com.lord.chess.core.datastore.AnimationSpeed
import com.lord.chess.core.datastore.PieceSet
import com.lord.chess.feature.game.theme.ChessThemeTokens
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun ChessBoard(
    snapshot: GameSnapshot,
    theme: ChessThemeTokens,
    selectedSquare: Square?,
    legalMoves: List<Move>,
    boardFlipped: Boolean,
    isCheck: Boolean,
    isMate: Boolean,
    checkKingSquare: Square?,
    pieceSet: PieceSet,
    animationSpeed: AnimationSpeed,
    highlightLegalMoves: Boolean,
    showCoordinates: Boolean,
    onSquareClick: (Square) -> Unit,
    onMoveDrag: (from: Square, to: Square) -> Unit,
    modifier: Modifier = Modifier,
) {
    val legalTargets = if (highlightLegalMoves) {
        legalMoves.map { it.to }.toSet()
    } else {
        emptySet()
    }
    val lastMoveSquares = snapshot.lastMove?.let { setOf(it.from, it.to) }.orEmpty()

    var animatingMove by remember { mutableStateOf<Move?>(null) }
    var draggedPiece by remember { mutableStateOf<DraggedPiece?>(null) }
    val slideOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val animationDuration = animationSpeed.moveDurationMillis()

    LaunchedEffect(snapshot.lastMove, boardFlipped, animationDuration) {
        val move = snapshot.lastMove ?: return@LaunchedEffect
        if (animationDuration == 0) {
            animatingMove = null
            slideOffset.snapTo(Offset.Zero)
            return@LaunchedEffect
        }
        animatingMove = move
        val delta = squareDelta(move.from, move.to, boardFlipped)
        slideOffset.snapTo(delta)
        slideOffset.animateTo(Offset.Zero, tween(animationDuration))
        animatingMove = null
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(theme.boardCornerRadiusDp.dp))
            .pointerInput(snapshot.board, boardFlipped) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val from = offset.toSquare(size.width, size.height, boardFlipped)
                        val piece = snapshot.board.pieceAt(from) ?: return@detectDragGestures
                        draggedPiece = DraggedPiece(from = from, piece = piece, position = offset)
                    },
                    onDrag = { change, dragAmount ->
                        val current = draggedPiece ?: return@detectDragGestures
                        draggedPiece = current.copy(position = current.position + dragAmount)
                        change.consume()
                    },
                    onDragCancel = { draggedPiece = null },
                    onDragEnd = {
                        val current = draggedPiece ?: return@detectDragGestures
                        val to = current.position.toSquare(size.width, size.height, boardFlipped)
                        draggedPiece = null
                        onMoveDrag(current.from, to)
                    },
                )
            },
    ) {
        val draggedSquare = draggedPiece?.from

        BoardGrid(
            snapshot = snapshot,
            theme = theme,
            boardFlipped = boardFlipped,
            selectedSquare = selectedSquare,
            legalTargets = legalTargets,
            lastMoveSquares = lastMoveSquares,
            checkKingSquare = if (isCheck || isMate) checkKingSquare else null,
            isMate = isMate,
            hiddenSquare = draggedSquare ?: animatingMove?.to,
            pieceSet = pieceSet,
            showCoordinates = showCoordinates,
            onSquareClick = onSquareClick,
        )

        animatingMove?.let { move ->
            val piece = snapshot.board.pieceAt(move.to) ?: return@let
            AnimatedPieceOverlay(
                piece = piece,
                theme = theme,
                pieceSet = pieceSet,
                atSquare = move.to,
                offsetCells = slideOffset.value,
                boardFlipped = boardFlipped,
            )
        }

        draggedPiece?.let { drag ->
            DraggedPieceOverlay(
                drag = drag,
                theme = theme,
                pieceSet = pieceSet,
                cellSize = maxWidth / 8,
            )
        }
    }
}

@Composable
private fun BoardGrid(
    snapshot: GameSnapshot,
    theme: ChessThemeTokens,
    boardFlipped: Boolean,
    selectedSquare: Square?,
    legalTargets: Set<Square>,
    lastMoveSquares: Set<Square>,
    checkKingSquare: Square?,
    isMate: Boolean,
    hiddenSquare: Square?,
    pieceSet: PieceSet,
    showCoordinates: Boolean,
    onSquareClick: (Square) -> Unit,
) {
    val ranks = if (boardFlipped) 0..7 else 7 downTo 0
    val files = if (boardFlipped) 7 downTo 0 else 0..7
    val rankLabelFile = files.first()
    val fileLabelRank = ranks.last()

    Column(Modifier.fillMaxSize()) {
        ranks.forEach { rank ->
            Row(Modifier.weight(1f)) {
                files.forEach { file ->
                    val square = Square(file, rank)
                    val piece = snapshot.board.pieceAt(square)
                    val showPiece = piece != null && square != hiddenSquare

                    BoardSquare(
                        square = square,
                        piece = if (showPiece) piece else null,
                        theme = theme,
                        pieceSet = pieceSet,
                        selected = square == selectedSquare,
                        legalTarget = square in legalTargets,
                        isLastMoveSquare = square in lastMoveSquares,
                        isCheckSquare = square == checkKingSquare,
                        isMate = isMate && square == checkKingSquare,
                        showRankLabel = showCoordinates && file == rankLabelFile,
                        showFileLabel = showCoordinates && rank == fileLabelRank,
                        onClick = { onSquareClick(square) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardSquare(
    square: Square,
    piece: Piece?,
    theme: ChessThemeTokens,
    pieceSet: PieceSet,
    selected: Boolean,
    legalTarget: Boolean,
    isLastMoveSquare: Boolean,
    isCheckSquare: Boolean,
    isMate: Boolean,
    showRankLabel: Boolean,
    showFileLabel: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val baseColor = if ((square.file + square.rank) % 2 == 0) theme.lightSquare else theme.darkSquare
    val background = when {
        isMate -> theme.mateSquare
        isCheckSquare -> theme.checkSquare
        selected -> theme.selectedSquare
        isLastMoveSquare -> theme.lastMoveSquare
        else -> baseColor
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .then(if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (legalTarget) {
            if (isCheckSquare) {
                CheckRippleIndicator(
                    modifier = Modifier
                        .size(46.dp)
                        .zIndex(1f),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(if (piece == null) 14.dp else 46.dp)
                        .clip(CircleShape)
                        .background(if (piece == null) theme.moveHint else theme.captureHint),
                )
            }
        }

        if (showRankLabel) {
            Text(
                text = (square.rank + 1).toString(),
                color = theme.coordinateColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 4.dp, y = 2.dp),
            )
        }

        if (showFileLabel) {
            Text(
                text = square.name.first().toString(),
                color = theme.coordinateColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-4).dp, y = (-2).dp),
            )
        }

        if (piece != null) {
            ChessPieceLabel(
                piece = piece,
                theme = theme,
                pieceSet = pieceSet,
            )
        }
    }
}

@Composable
private fun AnimatedPieceOverlay(
    piece: Piece,
    theme: ChessThemeTokens,
    pieceSet: PieceSet,
    atSquare: Square,
    offsetCells: Offset,
    boardFlipped: Boolean,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cellW = maxWidth / 8
        val cellH = maxHeight / 8
        val (x, y) = squareToDpOffset(atSquare, boardFlipped, cellW, cellH)

        ChessPieceLabel(
            piece = piece,
            theme = theme,
            pieceSet = pieceSet,
            modifier = Modifier
                .size(cellW * 0.82f)
                .offset(x + cellW * offsetCells.x, y + cellH * offsetCells.y)
        )
    }
}

@Composable
private fun DraggedPieceOverlay(
    drag: DraggedPiece,
    theme: ChessThemeTokens,
    pieceSet: PieceSet,
    cellSize: Dp,
) {
    ChessPieceLabel(
        piece = drag.piece,
        theme = theme,
        pieceSet = pieceSet,
        modifier = Modifier
            .size(cellSize * 0.86f)
            .offset {
                val cellPx = cellSize.roundToPx()
                IntOffset(
                    x = (drag.position.x - cellPx / 2f).roundToInt(),
                    y = (drag.position.y - cellPx / 2f).roundToInt(),
                )
            }
            .zIndex(4f)
            .graphicsLayer {
                scaleX = 1.08f
                scaleY = 1.08f
            },
    )
}

@Composable
private fun ChessPieceLabel(
    piece: Piece,
    theme: ChessThemeTokens,
    pieceSet: PieceSet,
    modifier: Modifier = Modifier,
) {
    val fontSize = if (pieceSet == PieceSet.MINIMAL) 30.sp else 36.sp
    val pieceColor = piece.tint(pieceSet).copy(alpha = 1f - theme.pieceShadowAlpha * 0.08f)
    Text(
        text = piece.symbol(pieceSet),
        color = pieceColor,
        fontSize = fontSize,
        lineHeight = fontSize,
        fontWeight = if (pieceSet == PieceSet.MINIMAL) FontWeight.Black else FontWeight.SemiBold,
        style = TextStyle(
            shadow = Shadow(
                color = Color.Black.copy(alpha = theme.pieceShadowAlpha),
                offset = Offset(x = 0f, y = 2f),
                blurRadius = 4f,
            ),
        ),
        modifier = modifier,
    )
}

private data class DraggedPiece(
    val from: Square,
    val piece: Piece,
    val position: Offset,
)

private fun Offset.toSquare(widthPx: Int, heightPx: Int, boardFlipped: Boolean): Square {
    val cellW = widthPx / 8f
    val cellH = heightPx / 8f
    val displayFile = floor((x / cellW).coerceIn(0f, 7.999f)).toInt()
    val displayRank = floor((y / cellH).coerceIn(0f, 7.999f)).toInt()
    val file = if (boardFlipped) 7 - displayFile else displayFile
    val rank = if (boardFlipped) displayRank else 7 - displayRank
    return Square(file, rank)
}

private fun squareDelta(from: Square, to: Square, boardFlipped: Boolean): Offset {
    val deltaX = if (boardFlipped) from.file - to.file else to.file - from.file
    val deltaY = if (boardFlipped) to.rank - from.rank else from.rank - to.rank
    return Offset(-deltaX.toFloat(), -deltaY.toFloat())
}

private fun squareToDpOffset(
    square: Square,
    boardFlipped: Boolean,
    cellW: Dp,
    cellH: Dp,
): Pair<Dp, Dp> {
    val displayFile = if (boardFlipped) 7 - square.file else square.file
    val displayRank = if (boardFlipped) square.rank else 7 - square.rank
    val x = cellW * displayFile + cellW * 0.09f
    val y = cellH * displayRank + cellH * 0.09f
    return x to y
}

fun findKingSquare(board: Board, color: PieceColor): Square? =
    Square.all.firstOrNull { square ->
        board.pieceAt(square)?.let { it.type == PieceType.KING && it.color == color } == true
    }

private fun AnimationSpeed.moveDurationMillis(): Int = when (this) {
    AnimationSpeed.OFF -> 0
    AnimationSpeed.SLOW -> 420
    AnimationSpeed.NORMAL -> 260
    AnimationSpeed.FAST -> 140
}

private fun Piece.symbol(pieceSet: PieceSet): String {
    if (pieceSet == PieceSet.MINIMAL) {
        return when (type) {
            PieceType.KING -> "K"
            PieceType.QUEEN -> "Q"
            PieceType.ROOK -> "R"
            PieceType.BISHOP -> "B"
            PieceType.KNIGHT -> "N"
            PieceType.PAWN -> "●"
        }
    }

    return when (color) {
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
}

private fun Piece.tint(pieceSet: PieceSet): Color = when (pieceSet) {
    PieceSet.UNICODE -> if (color == PieceColor.WHITE) Color(0xFFF8FAFC) else Color(0xFF111827)
    PieceSet.MODERN -> if (color == PieceColor.WHITE) Color(0xFFFFFFFF) else Color(0xFF0F172A)
    PieceSet.WOOD -> if (color == PieceColor.WHITE) Color(0xFFFFF7ED) else Color(0xFF3F2A16)
    PieceSet.MINIMAL -> if (color == PieceColor.WHITE) Color(0xFFFFFFFF) else Color(0xFF0B1120)
    PieceSet.SHADOW -> if (color == PieceColor.WHITE) Color(0xFFE0F2FE) else Color(0xFF111827)
}
