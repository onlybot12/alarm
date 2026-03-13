package com.example.alarm.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.alarm.ui.screen.AlarmEditorScreen
import com.example.alarm.ui.screen.AlarmListScreen
import com.example.alarm.viewmodel.AlarmViewModel

@Composable
fun AlarmNavHost(viewModel: AlarmViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            AlarmListScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate("editor/-1") },
                onEditClick = { id -> navController.navigate("editor/$id") }
            )
        }

        composable(
            route = "editor/{alarmId}",
            arguments = listOf(navArgument("alarmId") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("alarmId") ?: -1L
            AlarmEditorScreen(
                viewModel = viewModel,
                alarmId = id,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
