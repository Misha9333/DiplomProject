package com.lord.chess.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lord.chess.core.stockfish.BotDifficulty
import com.lord.chess.feature.dailytasks.DailyTasksRoute
import com.lord.chess.feature.download.DownloadRoute
import com.lord.chess.feature.game.GameMode
import com.lord.chess.feature.game.GameRoute
import com.lord.chess.feature.game.GameSelectionScreen
import com.lord.chess.feature.home.HomeRoute
import com.lord.chess.feature.profile.ProfileEditRoute
import com.lord.chess.feature.profile.ProfileRoute
import com.lord.chess.feature.settings.SettingsRoute
import com.lord.chess.feature.training.TrainingListRoute
import com.lord.chess.feature.training.TrainingPlayRoute

@Composable
fun ChessNavHost() {
    val navController = rememberNavController()

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = ChessDestination.Home.route,
    ) {
        composable(ChessDestination.Home.route) {
            HomeRoute(
                onPlayVsBot = { navController.navigate(ChessDestination.GameSelection.route) },
                onLocalPlay = {
                    navController.navigate(
                        ChessDestination.Game.createRoute(mode = GameMode.PLAYER_VS_PLAYER.name),
                    )
                },
                onTraining = { navController.navigate(ChessDestination.TrainingList.route) },
                onProfile = { navigateTopLevel(ChessDestination.Profile.route) },
                onSettings = { navigateTopLevel(ChessDestination.Settings.route) },
                onDailyTasks = { navigateTopLevel(ChessDestination.DailyTasks.route) },
                onDownload = { navigateTopLevel(ChessDestination.Download.route) },
            )
        }

        composable(ChessDestination.GameSelection.route) {
            GameSelectionScreen(
                onPlayVsBot = { difficulty ->
                    navController.navigate(
                        ChessDestination.Game.createRoute(
                            mode = GameMode.PLAYER_VS_AI.name,
                            difficulty = difficulty.name,
                        ),
                    )
                },
                onLocalPlay = {
                    navController.navigate(
                        ChessDestination.Game.createRoute(mode = GameMode.PLAYER_VS_PLAYER.name),
                    )
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = ChessDestination.Game.route,
            arguments = listOf(
                navArgument(ChessDestination.MODE_ARG) {
                    type = NavType.StringType
                    defaultValue = GameMode.PLAYER_VS_PLAYER.name
                },
                navArgument(ChessDestination.DIFFICULTY_ARG) {
                    type = NavType.StringType
                    defaultValue = BotDifficulty.INTERMEDIATE.name
                },
            ),
        ) { entry ->
            val modeName = entry.arguments?.getString(ChessDestination.MODE_ARG)
                ?: GameMode.PLAYER_VS_PLAYER.name
            val difficultyName = entry.arguments?.getString(ChessDestination.DIFFICULTY_ARG)
                ?: BotDifficulty.INTERMEDIATE.name

            GameRoute(
                mode = GameMode.valueOf(modeName),
                botDifficulty = BotDifficulty.fromName(difficultyName),
                onBack = { navController.popBackStack() },
            )
        }

        composable(ChessDestination.Profile.route) {
            ProfileRoute(
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(ChessDestination.ProfileEdit.route) },
            )
        }

        composable(ChessDestination.ProfileEdit.route) {
            ProfileEditRoute(onBack = { navController.popBackStack() })
        }

        composable(ChessDestination.Settings.route) {
            SettingsRoute(onBack = { navController.popBackStack() })
        }

        composable(ChessDestination.TrainingList.route) {
            TrainingListRoute(
                onBack = { navController.popBackStack() },
                onOpenExercise = { id ->
                    navController.navigate(ChessDestination.TrainingPlay.createRoute(id))
                },
            )
        }

        composable(
            route = ChessDestination.TrainingPlay.route,
            arguments = listOf(
                navArgument(ChessDestination.EXERCISE_ID_ARG) { type = NavType.StringType },
            ),
        ) {
            TrainingPlayRoute(onBack = { navController.popBackStack() })
        }

        composable(ChessDestination.DailyTasks.route) {
            DailyTasksRoute(onBack = { navController.popBackStack() })
        }

        composable(ChessDestination.Download.route) {
            DownloadRoute(onBack = { navController.popBackStack() })
        }
    }
}
