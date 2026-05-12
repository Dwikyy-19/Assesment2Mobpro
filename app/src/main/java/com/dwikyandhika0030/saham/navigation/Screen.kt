package com.dwikyandhika0030.saham.navigation

sealed class Screen(val route: String) {
    object Main     : Screen("main")
    object Add      : Screen("add")
    object Ranking  : Screen("ranking")
    object Recycle  : Screen("recycle")
    object Detail   : Screen("detail/{stockId}") {
        fun createRoute(stockId: Int) = "detail/$stockId"
    }
}