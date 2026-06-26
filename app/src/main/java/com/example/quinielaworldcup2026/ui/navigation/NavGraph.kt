package com.example.quinielaworldcup2026.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.quinielaworldcup2026.data.datastore.UserPreferences
import com.example.quinielaworldcup2026.ui.screens.groups.GroupDetailScreen
import com.example.quinielaworldcup2026.ui.screens.groups.GroupsScreen
import com.example.quinielaworldcup2026.ui.screens.matches.MatchDetailScreen
import com.example.quinielaworldcup2026.ui.screens.matches.MatchesScreen
import com.example.quinielaworldcup2026.ui.screens.home.HomeScreen
import com.example.quinielaworldcup2026.ui.screens.login.LoginScreen
import com.example.quinielaworldcup2026.ui.screens.login.SplashScreen
import com.example.quinielaworldcup2026.ui.screens.profile.ProfileScreen
import com.example.quinielaworldcup2026.ui.screens.register.RegisterScreen
import com.example.quinielaworldcup2026.ui.screens.stadiums.StadiumDetailScreen
import com.example.quinielaworldcup2026.ui.screens.stadiums.StadiumsMapScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph(
    navController: NavHostController,
    userPreferences: UserPreferences
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                userPreferences = userPreferences,
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToGroups   = { navController.navigate(Routes.GROUPS) },
                onNavigateToMatches  = { navController.navigate(Routes.MATCHES) },
                onNavigateToStadiums = { navController.navigate(Routes.STADIUMS) },
                onNavigateToProfile  = { navController.navigate(Routes.PROFILE) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.GROUPS) {
            GroupsScreen(
                onNavigateBack     = { navController.popBackStack() },
                onNavigateToDetail = { groupId -> navController.navigate(Routes.groupDetail(groupId)) }
            )
        }

        composable(
            route = Routes.GROUP_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            GroupDetailScreen(
                onNavigateBack    = { navController.popBackStack() },
                onNavigateToMatch = { matchId -> navController.navigate(Routes.matchDetail(matchId)) }
            )
        }


        composable(Routes.MATCHES) {
            MatchesScreen(
                onNavigateBack     = { navController.popBackStack() },
                onNavigateToDetail = { matchId -> navController.navigate(Routes.matchDetail(matchId)) }
            )
        }

        composable(
            route = Routes.MATCH_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            MatchDetailScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Routes.STADIUMS) {
            StadiumsMapScreen(
                onNavigateBack     = { navController.popBackStack() },
                onNavigateToDetail = { stadiumId -> navController.navigate(Routes.stadiumDetail(stadiumId)) }
            )
        }

        composable(
            route = Routes.STADIUM_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            StadiumDetailScreen(
                onNavigateBack    = { navController.popBackStack() },
                onNavigateToMatch = { matchId -> navController.navigate(Routes.matchDetail(matchId)) }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaceholderScreen(title: String, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Próximamente", style = MaterialTheme.typography.titleMedium)
        }
    }
}