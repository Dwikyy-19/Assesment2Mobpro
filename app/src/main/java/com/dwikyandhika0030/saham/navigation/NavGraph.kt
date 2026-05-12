package com.dwikyandhika0030.saham.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dwikyandhika0030.saham.ui.screen.AddScreen
import com.dwikyandhika0030.saham.ui.screen.DetailScreen
import com.dwikyandhika0030.saham.ui.screen.MainScreen
import com.dwikyandhika0030.saham.util.ViewModelFactory

@Composable
fun NavGraph(
    navController: NavHostController,
    factory: ViewModelFactory
) {
    NavHost(
        navController  = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            MainScreen(navController = navController, factory = factory)
        }
        composable(Screen.Add.route) {
            AddScreen(navController = navController, factory = factory)
        }
        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("stockId") { type = NavType.IntType })
        ) { backStackEntry ->
            val stockId = backStackEntry.arguments?.getInt("stockId") ?: return@composable
            DetailScreen(stockId = stockId, navController = navController, factory = factory)
        }
    }
}