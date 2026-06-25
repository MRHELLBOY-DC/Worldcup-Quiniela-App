package com.example.quinielaworldcup2026

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.quinielaworldcup2026.data.datastore.UserPreferences
import com.example.quinielaworldcup2026.ui.navigation.NavGraph
import com.example.quinielaworldcup2026.ui.theme.QuinelaWorldCup2026Theme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuinelaWorldCup2026Theme {
                val navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    userPreferences = userPreferences
                )
            }
        }
    }
}