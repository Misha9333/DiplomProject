package com.lord.chess.feature.game.theme

import androidx.compose.ui.graphics.Color
import com.lord.chess.core.datastore.BoardTheme

enum class ChessThemeStyle {
    CLASSIC_WOOD,
    OCEAN,
    GRAPHITE,
    WOOD,
    GLASS,
    NEON,
}

data class ChessThemeTokens(
    val style: ChessThemeStyle,
    val lightSquare: Color,
    val darkSquare: Color,
    val selectedSquare: Color,
    val lastMoveSquare: Color,
    val checkSquare: Color,
    val mateSquare: Color,
    val moveHint: Color,
    val captureHint: Color,
    val coordinateColor: Color,
    val pieceShadowAlpha: Float,
    val boardCornerRadiusDp: Int,
)

object ChessThemes {
    val Classic = ChessThemeTokens(
        style = ChessThemeStyle.CLASSIC_WOOD,
        lightSquare = Color(0xFFE8DCCB),
        darkSquare = Color(0xFF557A5E),
        selectedSquare = Color(0x997DD3FC),
        lastMoveSquare = Color(0x78FACC15),
        checkSquare = Color(0x99EF4444),
        mateSquare = Color(0xCC7F1D1D),
        moveHint = Color(0x660F172A),
        captureHint = Color(0x55EF4444),
        coordinateColor = Color(0xCC111827),
        pieceShadowAlpha = 0.34f,
        boardCornerRadiusDp = 8,
    )

    val Ocean = ChessThemeTokens(
        style = ChessThemeStyle.OCEAN,
        lightSquare = Color(0xFFD7F4F1),
        darkSquare = Color(0xFF2A8C9E),
        selectedSquare = Color(0xAA38BDF8),
        lastMoveSquare = Color(0x8034D399),
        checkSquare = Color(0xAAFB7185),
        mateSquare = Color(0xCCBE123C),
        moveHint = Color(0x66334155),
        captureHint = Color(0x66FB7185),
        coordinateColor = Color(0xCC083344),
        pieceShadowAlpha = 0.3f,
        boardCornerRadiusDp = 8,
    )

    val Graphite = ChessThemeTokens(
        style = ChessThemeStyle.GRAPHITE,
        lightSquare = Color(0xFFCBD5E1),
        darkSquare = Color(0xFF334155),
        selectedSquare = Color(0xAA60A5FA),
        lastMoveSquare = Color(0x88FBBF24),
        checkSquare = Color(0xAAEF4444),
        mateSquare = Color(0xCC991B1B),
        moveHint = Color(0x660F172A),
        captureHint = Color(0x66F87171),
        coordinateColor = Color(0xDDF8FAFC),
        pieceShadowAlpha = 0.5f,
        boardCornerRadiusDp = 8,
    )

    val Wood = ChessThemeTokens(
        style = ChessThemeStyle.WOOD,
        lightSquare = Color(0xFFF0D9B5),
        darkSquare = Color(0xFFB58863),
        selectedSquare = Color(0x993B82F6),
        lastMoveSquare = Color(0x88FACC15),
        checkSquare = Color(0x99DC2626),
        mateSquare = Color(0xCC7F1D1D),
        moveHint = Color(0x55000000),
        captureHint = Color(0x44DC2626),
        coordinateColor = Color(0xCC3F2A16),
        pieceShadowAlpha = 0.26f,
        boardCornerRadiusDp = 8,
    )

    val Glass = ChessThemeTokens(
        style = ChessThemeStyle.GLASS,
        lightSquare = Color(0xFFE0F2FE),
        darkSquare = Color(0xFF64748B),
        selectedSquare = Color(0xAA22D3EE),
        lastMoveSquare = Color(0x886EE7B7),
        checkSquare = Color(0xAAFB7185),
        mateSquare = Color(0xCCBE123C),
        moveHint = Color(0x66334155),
        captureHint = Color(0x66FB7185),
        coordinateColor = Color(0xDD0F172A),
        pieceShadowAlpha = 0.42f,
        boardCornerRadiusDp = 8,
    )

    val Neon = ChessThemeTokens(
        style = ChessThemeStyle.NEON,
        lightSquare = Color(0xFF1E293B),
        darkSquare = Color(0xFF020617),
        selectedSquare = Color(0xAA00F5FF),
        lastMoveSquare = Color(0x8800F5FF),
        checkSquare = Color(0xAAFF006E),
        mateSquare = Color(0xCC9F1239),
        moveHint = Color(0x7700F5FF),
        captureHint = Color(0x77FF006E),
        coordinateColor = Color(0xDDF8FAFC),
        pieceShadowAlpha = 0.58f,
        boardCornerRadiusDp = 8,
    )

    fun fromBoardTheme(pref: BoardTheme): ChessThemeTokens = when (pref) {
        BoardTheme.CLASSIC -> Classic
        BoardTheme.OCEAN -> Ocean
        BoardTheme.GRAPHITE -> Graphite
        BoardTheme.WOOD -> Wood
        BoardTheme.GLASS -> Glass
        BoardTheme.NEON -> Neon
    }
}
