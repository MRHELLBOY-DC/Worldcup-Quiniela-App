package com.example.quinielaworldcup2026.ui.screens.login

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quinielaworldcup2026.data.datastore.UserPreferences
import kotlinx.coroutines.flow.firstOrNull

@Composable
fun SplashScreen(
    userPreferences: UserPreferences,
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    LaunchedEffect(Unit) {
        val token = userPreferences.token.firstOrNull()
        if (!token.isNullOrBlank()) onNavigateToHome() else onNavigateToLogin()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⚽", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(16.dp))
            Text("Quiniela Mundial 2026", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
        }
    }
}