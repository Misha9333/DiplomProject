package com.lord.chess.feature.game.components

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.lord.chess.core.chess.model.GameOutcome
import com.lord.chess.core.chess.model.MoveTag
import com.lord.chess.feature.game.GameUiState

@Composable
fun GameFeedbackEffects(state: GameUiState) {
    val haptics = LocalHapticFeedback.current
    val toneGenerator = remember(state.audioSettings.volume) {
        ToneGenerator(
            AudioManager.STREAM_MUSIC,
            (state.audioSettings.volume.coerceIn(0f, 1f) * 100).toInt().coerceIn(1, 100),
        )
    }

    DisposableEffect(toneGenerator) {
        onDispose { toneGenerator.release() }
    }

    LaunchedEffect(state.snapshot.history.size, state.snapshot.status.outcome, state.snapshot.status.checkedKing) {
        val lastMove = state.snapshot.history.lastOrNull() ?: return@LaunchedEffect

        if (state.vibrationEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }

        if (!state.audioSettings.soundEnabled) return@LaunchedEffect

        val tone = when {
            state.snapshot.status.outcome == GameOutcome.CHECKMATE && state.audioSettings.checkSound ->
                ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
            state.snapshot.status.checkedKing != null && state.audioSettings.checkSound ->
                ToneGenerator.TONE_PROP_ACK
            lastMove.tag in setOf(MoveTag.CAPTURE, MoveTag.EN_PASSANT) && state.audioSettings.captureSound ->
                ToneGenerator.TONE_PROP_BEEP2
            state.audioSettings.moveSound ->
                ToneGenerator.TONE_PROP_BEEP
            else -> null
        }
        tone?.let { toneGenerator.startTone(it, 90) }
    }
}
