package com.example.quinielaworldcup2026.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.quinielaworldcup2026.domain.model.Group
import com.example.quinielaworldcup2026.domain.model.Match
import com.example.quinielaworldcup2026.ui.components.EmptyStateCard
import com.example.quinielaworldcup2026.ui.components.ErrorStateCard
import com.example.quinielaworldcup2026.ui.components.HeroPanel
import com.example.quinielaworldcup2026.ui.components.MetricTile
import com.example.quinielaworldcup2026.ui.components.PremiumCard
import com.example.quinielaworldcup2026.ui.components.ProductionTopBar
import com.example.quinielaworldcup2026.ui.components.SafetyNoticeCard
import com.example.quinielaworldcup2026.ui.components.SectionTitle
import com.example.quinielaworldcup2026.ui.components.StatusChip
import com.example.quinielaworldcup2026.ui.components.StatusTone
import com.example.quinielaworldcup2026.ui.components.WorldCupBackground
import com.example.quinielaworldcup2026.ui.components.WorldCupCopy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToGroups: () -> Unit,
    onNavigateToMatches: () -> Unit,
    onNavigateToStadiums: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.refresh()
        }
    }

    LaunchedEffect(state.logoutSuccess) {
        if (state.logoutSuccess) onLogout()
    }

    WorldCupBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                ProductionTopBar(
                    title = "Hola, ${state.userName.ifBlank { "fan" }}",
                    actions = {
                        TextButton(onClick = onNavigateToProfile) { Text("Perfil") }
                        IconButton(onClick = viewModel::logout) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                        }
                    }
                )
            }
        ) { padding ->
            if (state.isLoading && state.groups.isEmpty() && state.nextMatches.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    HeroPanel(
                        eyebrow = "EXPERIENCIA FAN",
                        title = WorldCupCopy.APP_NAME,
                        subtitle = "Sigue partidos, grupos y pronósticos recreativos con una interfaz lista para lanzamiento."
                    )
                }

                state.error?.let { error ->
                    item { ErrorStateCard(message = error) }
                }

                item {
                    StatsCard(
                        points = state.points,
                        totalPredictions = state.totalPredictions,
                        correctPredictions = state.correctPredictions
                    )
                }

                item {
                    QuickActions(
                        onGroups = onNavigateToGroups,
                        onMatches = onNavigateToMatches,
                        onStadiums = onNavigateToStadiums,
                        onProfile = onNavigateToProfile
                    )
                }

                item { SafetyNoticeCard() }

                item { SectionTitle("Mis grupos", actionLabel = "Ver todos", onAction = onNavigateToGroups) }
                if (state.groups.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Aún no tienes grupos",
                            message = "Crea o únete a un grupo privado para comparar puntos recreativos con tus amigos.",
                            actionLabel = "Ir a grupos",
                            onAction = onNavigateToGroups
                        )
                    }
                } else {
                    items(state.groups.take(3), key = { it.id }) { group -> GroupCard(group) }
                }

                item { SectionTitle("Próximos partidos", actionLabel = "Ver calendario", onAction = onNavigateToMatches) }
                if (state.nextMatches.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No hay partidos próximos",
                            message = "Cuando el calendario esté actualizado, verás aquí los siguientes encuentros."
                        )
                    }
                } else {
                    items(state.nextMatches.take(5), key = { it.id }) { match -> MatchCard(match) }
                }

                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}

@Composable
private fun StatsCard(points: Int, totalPredictions: Int, correctPredictions: Int) {
    val accuracy = if (totalPredictions > 0) (correctPredictions * 100) / totalPredictions else 0
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Resumen del torneo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("Puntos recreativos y progreso personal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(value = "$points", label = "Puntos", icon = Icons.Default.EmojiEvents, modifier = Modifier.weight(1f))
            MetricTile(value = "$totalPredictions", label = "Pronósticos", icon = Icons.Default.SportsSoccer, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(value = "$correctPredictions", label = "Acertadas", modifier = Modifier.weight(1f))
            MetricTile(value = "$accuracy%", label = "Aciertos", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickActions(
    onGroups: () -> Unit,
    onMatches: () -> Unit,
    onStadiums: () -> Unit,
    onProfile: () -> Unit
) {
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Text("Accesos rápidos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickActionButton("Grupos", Icons.Default.Groups, onGroups, Modifier.weight(1f))
            QuickActionButton("Partidos", Icons.Default.SportsSoccer, onMatches, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickActionButton("Estadios", Icons.Default.LocationOn, onStadiums, Modifier.weight(1f))
            QuickActionButton("Perfil", Icons.Default.Person, onProfile, Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickActionButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(onClick = onClick, modifier = modifier.height(54.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

@Composable
private fun GroupCard(group: Group) {
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(group.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${group.membersCount} miembros · Código ${group.code}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
            if (group.userScore > 0) StatusChip("${group.userScore} pts", StatusTone.Warning)
        }
    }
}

@Composable
private fun MatchCard(match: Match) {
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(match.stage, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            StatusChip(match.status.replaceFirstChar { it.uppercase() }, StatusTone.Scheduled)
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(match.homeTeam, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
            Text("VS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 12.dp))
            Text(match.awayTeam, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
        Text(match.date.take(10) + if (match.date.length > 10) " · ${match.date.substring(11, 16)}" else "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        if (match.stadiumName.isNotEmpty()) {
            Text("${match.stadiumName}, ${match.stadiumCity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        }
    }
}
