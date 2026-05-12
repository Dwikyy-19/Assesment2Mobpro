package com.dwikyandhika0030.saham

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.dwikyandhika0030.saham.database.StockDatabase
import com.dwikyandhika0030.saham.navigation.NavGraph
import com.dwikyandhika0030.saham.ui.screen.ThemeViewModel
import com.dwikyandhika0030.saham.util.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dao     = StockDatabase.getDatabase(applicationContext).stockDao()
        val factory = ViewModelFactory(dao)

        setContent {
            val themeVm: ThemeViewModel = viewModel()
            val isDark by themeVm.isDarkMode.collectAsState()

            val colorScheme = if (isDark) {
                darkColorScheme(
                    background = Color(0xFF090D1A),
                    surface    = Color(0xFF111827),
                    primary    = Color(0xFF00E5FF)
                )
            } else {
                lightColorScheme(
                    background = Color(0xFFF0F4F8),
                    surface    = Color(0xFFFFFFFF),
                    primary    = Color(0xFF0077B6)
                )
            }

            MaterialTheme(colorScheme = colorScheme) {
                Surface(Modifier.fillMaxSize(),
                    color = colorScheme.background) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        factory       = factory,
                        themeVm       = themeVm
                    )
                }
            }
        }
    }
}