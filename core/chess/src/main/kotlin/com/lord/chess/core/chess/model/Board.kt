package com.lord.chess.core.chess.model

data class Board(
    val pieces: Map<Square, Piece> = emptyMap(),
) {
    fun pieceAt(square: Square): Piece? = pieces[square]

    fun put(square: Square, piece: Piece): Board = copy(pieces = pieces + (square to piece))

    fun remove(square: Square): Board = copy(pieces = pieces - square)

    fun move(from: Square, to: Square, piece: Piece): Board = remove(from).put(to, piece)

    companion object {
        val empty = Board()
    }
}

