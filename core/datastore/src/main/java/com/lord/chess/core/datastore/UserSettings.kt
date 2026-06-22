package com.lord.chess.core.datastore

data class UserSettings(
    val profile: ProfileSettings = ProfileSettings(),
    val ui: UiSettings = UiSettings(),
    val gameplay: GameplaySettings = GameplaySettings(),
    val ai: AiSettings = AiSettings(),
    val audio: AudioSettings = AudioSettings(),
    val accessibility: AccessibilitySettings = AccessibilitySettings(),
    val training: TrainingProgressSettings = TrainingProgressSettings(),
    val dailyTasks: DailyTasksSettings = DailyTasksSettings(),
    val app: AppSettings = AppSettings(),
)

data class ProfileSettings(
    val username: String = "Игрок",
    val avatarUri: String? = null,
    val eloRating: Int = 1200,
    val rankTitle: String = "Любитель",
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val highestWinStreak: Int = 0,
    val registrationEpochMillis: Long = System.currentTimeMillis(),
    val puzzlesSolved: Int = 0,
    val trainingsCompleted: Int = 0,
)

data class UiSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val boardTheme: BoardTheme = BoardTheme.CLASSIC,
    val pieceSet: PieceSet = PieceSet.MODERN,
    val showCoordinates: Boolean = true,
    val highlightLegalMoves: Boolean = true,
    val animationSpeed: AnimationSpeed = AnimationSpeed.NORMAL,
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class BoardTheme {
    CLASSIC,
    OCEAN,
    GRAPHITE,
    WOOD,
    GLASS,
    NEON,
}

enum class PieceSet {
    UNICODE,
    MODERN,
    WOOD,
    MINIMAL,
    SHADOW,
}

enum class AnimationSpeed {
    OFF,
    SLOW,
    NORMAL,
    FAST,
}

data class GameplaySettings(
    val defaultTimeMinutes: Int = 10,
    val incrementSeconds: Int = 0,
    val allowUndo: Boolean = false,
    val autoPromoteToQueen: Boolean = false,
    val autoRotateBoard: Boolean = false,
)

data class AiSettings(
    val enabled: Boolean = true,
    val botDifficulty: String = "INTERMEDIATE",
    val customElo: Int = 1200,
    val searchDepth: Int = 8,
    val thinkTimeMs: Long = 1000L,
)

data class AudioSettings(
    val soundEnabled: Boolean = true,
    val moveSound: Boolean = true,
    val captureSound: Boolean = true,
    val checkSound: Boolean = true,
    val volume: Float = 0.8f,
)

data class AccessibilitySettings(
    val vibrationEnabled: Boolean = true,
    val highContrastMode: Boolean = false,
    val largeBoardMode: Boolean = false,
    val showLegalMoveHints: Boolean = true,
    val blindMode: Boolean = false,
)

data class TrainingProgressSettings(
    val completedExerciseIds: Set<String> = emptySet(),
    val xp: Int = 0,
)

data class DailyTasksSettings(
    val dayEpoch: Long = 0L,
    val progress: Map<String, Int> = emptyMap(),
    val completedTaskIds: Set<String> = emptySet(),
)

data class AppSettings(
    val apkDownloadUrl: String = DEFAULT_APK_DOWNLOAD_URL,
) {
    companion object {
        const val DEFAULT_APK_DOWNLOAD_URL =
            "https://github.com/example/diplom-chess/releases/download/v1.0.0/DiplomChess-v1.0.0-release.apk"
    }
}
