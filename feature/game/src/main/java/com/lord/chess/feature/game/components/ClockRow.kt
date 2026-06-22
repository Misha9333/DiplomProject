package com.lord.chess.feature.game.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.feature.game.ChessClockState

@Composable
fun ClockRow(
    clock: ChessClockState,
    activeColor: PieceColor,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ClockPill(
            label = "Белые",
            millis = clock.whiteRemainingMillis,
            active = activeColor == PieceColor.WHITE,
        )
        ClockPill(
            label = "Чёрные",
            millis = clock.blackRemainingMillis,
            active = activeColor == PieceColor.BLACK,
        )
    }
}

@Composable
private fun ClockPill(
    label: String,
    millis: Long,
    active: Boolean,
) {
    val background = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val foreground = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    Text(
        text = "$label ${millis.asClockText()}",
        color = foreground,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(background, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

private fun Long.asClockText(): String {
    val totalSeconds = this / 1_000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
