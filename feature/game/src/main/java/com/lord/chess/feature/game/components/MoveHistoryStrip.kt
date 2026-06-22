package com.lord.chess.feature.game.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lord.chess.core.chess.model.MoveRecord

@Composable
fun MoveHistoryStrip(
    history: List<MoveRecord>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (history.isEmpty()) {
            Text(
                text = "История ходов",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            history.chunked(2).forEachIndexed { index, pair ->
                Text(
                    text = buildString {
                        append(index + 1)
                        append(". ")
                        append(pair[0].move.coordinateNotation)
                        pair.getOrNull(1)?.let {
                            append(" ")
                            append(it.move.coordinateNotation)
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
