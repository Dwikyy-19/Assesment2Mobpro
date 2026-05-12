package com.dwikyandhika0030.saham

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.rememberNavController
import com.dwikyandhika0030.saham.database.StockDatabase
import com.dwikyandhika0030.saham.navigation.NavGraph
import com.dwikyandhika0030.saham.util.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dao     = StockDatabase.getDatabase(applicationContext).stockDao()
        val factory = ViewModelFactory(dao)

        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF090D1A)) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        factory       = factory
                    )
                }
            }
        }
    }
}