package com.lord.chess.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.userSettingsStore by preferencesDataStore("user_settings")

class UserSettingsDataSource(
    private val context: Context,
) {
    val settings: Flow<UserSettings> = context.userSettingsStore.data.map { prefs ->
        UserSettings(
            profile = readProfile(prefs),
            ui = UiSettings(
                themeMode = prefs[Keys.themeMode]?.enumOrDefault(ThemeMode.SYSTEM) ?: ThemeMode.SYSTEM,
                boardTheme = prefs[Keys.boardTheme]?.enumOrDefault(BoardTheme.CLASSIC) ?: BoardTheme.CLASSIC,
                pieceSet = prefs[Keys.pieceSet]?.enumOrDefault(PieceSet.MODERN) ?: PieceSet.MODERN,
                showCoordinates = prefs[Keys.showCoordinates] ?: true,
                highlightLegalMoves = prefs[Keys.highlightLegalMoves] ?: true,
                animationSpeed = prefs[Keys.animationSpeed]?.enumOrDefault(AnimationSpeed.NORMAL)
                    ?: AnimationSpeed.NORMAL,
            ),
            gameplay = GameplaySettings(
                defaultTimeMinutes = prefs[Keys.defaultTimeMinutes] ?: 10,
                incrementSeconds = prefs[Keys.incrementSeconds] ?: 0,
                allowUndo = prefs[Keys.allowUndo] ?: false,
                autoPromoteToQueen = prefs[Keys.autoPromoteToQueen] ?: false,
                autoRotateBoard = prefs[Keys.autoRotateBoard] ?: false,
            ),
            ai = AiSettings(
                enabled = prefs[Keys.aiEnabled] ?: true,
                botDifficulty = prefs[Keys.botDifficulty]
                    ?: prefs[Keys.aiDifficultyLegacy]
                    ?: "INTERMEDIATE",
                customElo = prefs[Keys.aiElo] ?: 1200,
                searchDepth = prefs[Keys.searchDepth] ?: 8,
                thinkTimeMs = prefs[Keys.thinkTimeMs] ?: 1000L,
            ),
            audio = AudioSettings(
                soundEnabled = prefs[Keys.soundEnabled] ?: true,
                moveSound = prefs[Keys.moveSound] ?: true,
                captureSound = prefs[Keys.captureSound] ?: true,
                checkSound = prefs[Keys.checkSound] ?: true,
                volume = (prefs[Keys.volume] ?: 80) / 100f,
            ),
            accessibility = AccessibilitySettings(
                vibrationEnabled = prefs[Keys.vibrationEnabled] ?: true,
                highContrastMode = prefs[Keys.highContrastMode] ?: false,
                largeBoardMode = prefs[Keys.largeBoardMode] ?: false,
                showLegalMoveHints = prefs[Keys.showLegalMoveHints] ?: true,
                blindMode = prefs[Keys.blindMode] ?: false,
            ),
            training = TrainingProgressSettings(
                completedExerciseIds = prefs[Keys.completedExerciseIds] ?: emptySet(),
                xp = prefs[Keys.trainingXp] ?: 0,
            ),
            dailyTasks = DailyTasksSettings(
                dayEpoch = prefs[Keys.dailyTasksDayEpoch] ?: 0L,
                progress = decodeProgress(prefs[Keys.dailyTasksProgress]),
                completedTaskIds = prefs[Keys.completedDailyTaskIds] ?: emptySet(),
            ),
            app = AppSettings(
                apkDownloadUrl = prefs[Keys.apkDownloadUrl] ?: AppSettings.DEFAULT_APK_DOWNLOAD_URL,
            ),
        )
    }

    suspend fun updateProfile(transform: (ProfileSettings) -> ProfileSettings) {
        withContext(Dispatchers.IO) {
            context.userSettingsStore.edit { prefs ->
                val updated = transform(readProfile(prefs))
                prefs[Keys.username] = updated.username
                prefs[Keys.avatarUri] = updated.avatarUri.orEmpty()
                prefs[Keys.eloRating] = updated.eloRating
                prefs[Keys.rankTitle] = updated.rankTitle
                prefs[Keys.gamesPlayed] = updated.gamesPlayed
                prefs[Keys.wins] = updated.wins
                prefs[Keys.highestWinStreak] = updated.highestWinStreak
                prefs[Keys.registrationEpochMillis] = updated.registrationEpochMillis
                prefs[Keys.puzzlesSolved] = updated.puzzlesSolved
                prefs[Keys.trainingsCompleted] = updated.trainingsCompleted
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) = edit { it[Keys.themeMode] = mode.name }

    suspend fun setBoardTheme(theme: BoardTheme) = edit { it[Keys.boardTheme] = theme.name }

    suspend fun setPieceSet(pieceSet: PieceSet) = edit { it[Keys.pieceSet] = pieceSet.name }

    suspend fun setAnimationSpeed(speed: AnimationSpeed) = edit { it[Keys.animationSpeed] = speed.name }

    suspend fun setHighlightLegalMoves(enabled: Boolean) = edit { it[Keys.highlightLegalMoves] = enabled }

    suspend fun setShowCoordinates(enabled: Boolean) = edit { it[Keys.showCoordinates] = enabled }

    suspend fun setAutoRotateBoard(enabled: Boolean) = edit { it[Keys.autoRotateBoard] = enabled }

    suspend fun setSoundEnabled(enabled: Boolean) = edit { it[Keys.soundEnabled] = enabled }

    suspend fun setMoveSound(enabled: Boolean) = edit { it[Keys.moveSound] = enabled }

    suspend fun setCaptureSound(enabled: Boolean) = edit { it[Keys.captureSound] = enabled }

    suspend fun setCheckSound(enabled: Boolean) = edit { it[Keys.checkSound] = enabled }

    suspend fun setVibrationEnabled(enabled: Boolean) = edit { it[Keys.vibrationEnabled] = enabled }

    suspend fun setTimeControl(defaultTimeMinutes: Int, incrementSeconds: Int) {
        edit {
            it[Keys.defaultTimeMinutes] = defaultTimeMinutes.coerceIn(1, 180)
            it[Keys.incrementSeconds] = incrementSeconds.coerceIn(0, 60)
        }
    }

    suspend fun markExerciseCompleted(exerciseId: String, xpReward: Int) {
        withContext(Dispatchers.IO) {
            context.userSettingsStore.edit { prefs ->
                val completed = prefs[Keys.completedExerciseIds]?.toMutableSet() ?: mutableSetOf()
                if (completed.add(exerciseId)) {
                    prefs[Keys.completedExerciseIds] = completed
                    prefs[Keys.trainingXp] = (prefs[Keys.trainingXp] ?: 0) + xpReward
                    prefs[Keys.puzzlesSolved] = (prefs[Keys.puzzlesSolved] ?: 0) + 1
                    prefs[Keys.trainingsCompleted] = (prefs[Keys.trainingsCompleted] ?: 0) + 1
                }
            }
        }
    }

    suspend fun updateDailyTasks(dayEpoch: Long, progress: Map<String, Int>, completedIds: Set<String>) {
        edit {
            it[Keys.dailyTasksDayEpoch] = dayEpoch
            it[Keys.dailyTasksProgress] = encodeProgress(progress)
            it[Keys.completedDailyTaskIds] = completedIds
        }
    }

    suspend fun incrementDailyProgress(taskId: String, amount: Int = 1) {
        withContext(Dispatchers.IO) {
            context.userSettingsStore.edit { prefs ->
                val dayEpoch = currentDayEpoch()
                val storedDay = prefs[Keys.dailyTasksDayEpoch] ?: 0L
                val progress = if (storedDay == dayEpoch) {
                    decodeProgress(prefs[Keys.dailyTasksProgress]).toMutableMap()
                } else {
                    mutableMapOf()
                }
                if (storedDay != dayEpoch) {
                    prefs[Keys.dailyTasksDayEpoch] = dayEpoch
                    prefs[Keys.completedDailyTaskIds] = emptySet()
                }
                progress[taskId] = (progress[taskId] ?: 0) + amount
                prefs[Keys.dailyTasksProgress] = encodeProgress(progress)
            }
        }
    }

    suspend fun completeDailyTask(taskId: String) {
        withContext(Dispatchers.IO) {
            context.userSettingsStore.edit { prefs ->
                val completed = prefs[Keys.completedDailyTaskIds]?.toMutableSet() ?: mutableSetOf()
                completed.add(taskId)
                prefs[Keys.completedDailyTaskIds] = completed
            }
        }
    }

    suspend fun setApkDownloadUrl(url: String) = edit { it[Keys.apkDownloadUrl] = url }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        withContext(Dispatchers.IO) {
            context.userSettingsStore.edit(block)
        }
    }

    private fun readProfile(prefs: Preferences) = ProfileSettings(
        username = prefs[Keys.username] ?: "Игрок",
        avatarUri = prefs[Keys.avatarUri]?.takeIf { it.isNotBlank() },
        eloRating = prefs[Keys.eloRating] ?: 1200,
        rankTitle = prefs[Keys.rankTitle] ?: "Любитель",
        gamesPlayed = prefs[Keys.gamesPlayed] ?: 0,
        wins = prefs[Keys.wins] ?: 0,
        highestWinStreak = prefs[Keys.highestWinStreak] ?: 0,
        registrationEpochMillis = prefs[Keys.registrationEpochMillis] ?: System.currentTimeMillis(),
        puzzlesSolved = prefs[Keys.puzzlesSolved] ?: 0,
        trainingsCompleted = prefs[Keys.trainingsCompleted] ?: 0,
    )

    private fun currentDayEpoch(): Long =
        LocalDate.now(ZoneId.systemDefault()).toEpochDay()

    private fun encodeProgress(progress: Map<String, Int>): String =
        progress.entries.joinToString(";") { "${it.key}=${it.value}" }

    private fun decodeProgress(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(";").mapNotNull { part ->
            val pieces = part.split("=")
            if (pieces.size != 2) return@mapNotNull null
            val value = pieces[1].toIntOrNull() ?: return@mapNotNull null
            pieces[0] to value
        }.toMap()
    }

    private object Keys {
        val username = stringPreferencesKey("profile_username")
        val avatarUri = stringPreferencesKey("profile_avatar_uri")
        val eloRating = intPreferencesKey("profile_elo_rating")
        val rankTitle = stringPreferencesKey("profile_rank_title")
        val gamesPlayed = intPreferencesKey("profile_games_played")
        val wins = intPreferencesKey("profile_wins")
        val highestWinStreak = intPreferencesKey("profile_highest_win_streak")
        val registrationEpochMillis = longPreferencesKey("profile_registration_epoch")
        val puzzlesSolved = intPreferencesKey("profile_puzzles_solved")
        val trainingsCompleted = intPreferencesKey("profile_trainings_completed")

        val themeMode = stringPreferencesKey("theme_mode")
        val boardTheme = stringPreferencesKey("board_theme")
        val pieceSet = stringPreferencesKey("piece_set")
        val animationSpeed = stringPreferencesKey("animation_speed")
        val showCoordinates = booleanPreferencesKey("show_coordinates")
        val highlightLegalMoves = booleanPreferencesKey("highlight_legal_moves")

        val defaultTimeMinutes = intPreferencesKey("default_time_minutes")
        val incrementSeconds = intPreferencesKey("increment_seconds")
        val allowUndo = booleanPreferencesKey("allow_undo")
        val autoPromoteToQueen = booleanPreferencesKey("auto_promote_to_queen")
        val autoRotateBoard = booleanPreferencesKey("auto_rotate_board")

        val aiEnabled = booleanPreferencesKey("ai_enabled")
        val botDifficulty = stringPreferencesKey("bot_difficulty")
        val aiDifficultyLegacy = stringPreferencesKey("ai_difficulty")
        val aiElo = intPreferencesKey("ai_elo")
        val searchDepth = intPreferencesKey("search_depth")
        val thinkTimeMs = longPreferencesKey("think_time_ms")

        val soundEnabled = booleanPreferencesKey("sound_enabled")
        val moveSound = booleanPreferencesKey("move_sound")
        val captureSound = booleanPreferencesKey("capture_sound")
        val checkSound = booleanPreferencesKey("check_sound")
        val volume = intPreferencesKey("volume")

        val vibrationEnabled = booleanPreferencesKey("vibration_enabled")
        val highContrastMode = booleanPreferencesKey("high_contrast_mode")
        val largeBoardMode = booleanPreferencesKey("large_board_mode")
        val showLegalMoveHints = booleanPreferencesKey("show_legal_move_hints")
        val blindMode = booleanPreferencesKey("blind_mode")

        val completedExerciseIds = stringSetPreferencesKey("training_completed_ids")
        val trainingXp = intPreferencesKey("training_xp")

        val dailyTasksDayEpoch = longPreferencesKey("daily_tasks_day_epoch")
        val dailyTasksProgress = stringPreferencesKey("daily_tasks_progress")
        val completedDailyTaskIds = stringSetPreferencesKey("daily_tasks_completed_ids")

        val apkDownloadUrl = stringPreferencesKey("apk_download_url")
    }
}

private inline fun <reified T : Enum<T>> String.enumOrDefault(default: T): T =
    enumValues<T>().firstOrNull { it.name == this } ?: default
