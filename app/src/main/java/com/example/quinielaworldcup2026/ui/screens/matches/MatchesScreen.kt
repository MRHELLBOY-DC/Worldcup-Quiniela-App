package com.example.quinielaworldcup2026.ui.screens.matches

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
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
import com.example.quinielaworldcup2026.data.remote.dto.PredictionDto
import com.example.quinielaworldcup2026.domain.model.Match
import com.example.quinielaworldcup2026.ui.components.EmptyStateCard
import com.example.quinielaworldcup2026.ui.components.ErrorStateCard
import com.example.quinielaworldcup2026.ui.components.HeroPanel
import com.example.quinielaworldcup2026.ui.components.PremiumCard
import com.example.quinielaworldcup2026.ui.components.ProductionTopBar
import com.example.quinielaworldcup2026.ui.components.SafetyNoticeCard
import com.example.quinielaworldcup2026.ui.components.StatusChip
import com.example.quinielaworldcup2026.ui.components.StatusTone
import com.example.quinielaworldcup2026.ui.components.WorldCupBackground
import com.example.quinielaworldcup2026.util.Constants
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    viewModel: MatchesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.load()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.of("UTC"))
                            .format(DateTimeFormatter.ISO_LOCAL_DATE)
                        viewModel.filterByDate(date)
                    }
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = datePickerState) }
    }

    WorldCupBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                ProductionTopBar(
                    title = "Partidos",
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        HeroPanel(
                            eyebrow = "CALENDARIO",
                            title = "Partidos del Mundial",
                            subtitle = "Filtra por estado, fase y fecha. Ingresa a cada partido para registrar tu pronóstico recreativo."
                        )
                    }

                    item {
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Filtros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            FilterRow(
                                options = listOf(
                                    null to "Todos",
                                    Constants.STATUS_SCHEDULED to "Programados",
                                    Constants.STATUS_LIVE to "En vivo",
                                    Constants.STATUS_FINISHED to "Finalizados"
                                ),
                                selected = state.selectedStatus,
                                onSelect = { viewModel.filterByStatus(it) }
                            )
                            FilterRow(
                                options = listOf(
                                    null to "Todas las fases",
                                    Constants.PHASE_GROUP to "Grupos",
                                    Constants.PHASE_ROUND_OF_32 to "32avos",
                                    Constants.PHASE_ROUND_OF_16 to "Octavos",
                                    Constants.PHASE_QUARTER to "Cuartos",
                                    Constants.PHASE_SEMI to "Semis",
                                    Constants.PHASE_THIRD_PLACE to "3er lugar",
                                    Constants.PHASE_FINAL to "Final"
                                ),
                                selected = state.selectedPhase,
                                onSelect = { viewModel.filterByPhase(it) }
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                FilterChip(
                                    selected = state.selectedDate != null,
                                    onClick = { showDatePicker = true },
                                    label = { Text(state.selectedDate ?: "Elegir fecha") },
                                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )
                                if (state.selectedDate != null) {
                                    AssistChip(
                                        onClick = { viewModel.filterByDate(null) },
                                        label = { Text("Limpiar") },
                                        leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    )
                                }
                            }
                        }
                    }

                    item { SafetyNoticeCard() }

                    when {
                        state.isLoading -> {
                            item {
                                Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                            }
                        }
                        state.error != null -> {
                            item { ErrorStateCard(message = state.error!!, onRetry = { viewModel.load() }) }
                        }
                        state.matches.isEmpty() -> {
                            item { EmptyStateCard("No hay partidos con este filtro", "Cambia los filtros o actualiza el calendario para ver nuevos encuentros.") }
                        }
                        else -> {
                            items(state.matches, key = { it.id }) { match ->
                                MatchCard(
                                    match = match,
                                    prediction = state.predictions[match.id],
                                    onClick = { onNavigateToDetail(match.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(options: List<Pair<String?, String>>, selected: String?, onSelect: (String?) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) }
            )
        }
    }
}

@Composable
private fun MatchCard(match: Match, prediction: PredictionDto?, onClick: () -> Unit) {
    val statusLabel = when (match.status) {
        Constants.STATUS_LIVE -> "EN VIVO"
        Constants.STATUS_FINISHED -> "Finalizado"
        Constants.STATUS_SCHEDULED -> "Programado"
        else -> match.status
    }
    val tone = when (match.status) {
        Constants.STATUS_LIVE -> StatusTone.Live
        Constants.STATUS_FINISHED -> StatusTone.Finished
        else -> StatusTone.Scheduled
    }

    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(match.stage, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                StatusChip(statusLabel, tone)
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TeamName(match.homeTeam, Modifier.weight(1f), TextAlign.Start)
                if (match.homeScore != null && match.awayScore != null) {
                    Text("${match.homeScore} - ${match.awayScore}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 12.dp))
                } else {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                        Text("VS", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                TeamName(match.awayTeam, Modifier.weight(1f), TextAlign.End)
            }

            HorizontalDivider()
            Text(match.date.take(10) + if (match.date.length > 10) " · ${match.date.substring(11, 16)}" else "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            if (match.stadiumName.isNotEmpty()) Text("${match.stadiumName}, ${match.stadiumCity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)

            if (prediction != null) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.SportsSoccer, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text("Tu pronóstico: ${prediction.homeScore} - ${prediction.awayScore}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        if ((prediction.pointsEarned ?: 0) > 0) {
                            Text("+${prediction.pointsEarned} pts", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamName(text: String, modifier: Modifier, textAlign: TextAlign) {
    Text(text = text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, textAlign = textAlign, modifier = modifier)
}