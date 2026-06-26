package com.example.quinielaworldcup2026.ui.screens.matches

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.quinielaworldcup2026.data.remote.dto.PredictionDto
import com.example.quinielaworldcup2026.domain.model.Match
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
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Partidos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // Filtros de estado
            FilterRow(
                options = listOf(
                    null to "Todos",
                    Constants.STATUS_SCHEDULED to "Programados",
                    Constants.STATUS_LIVE      to "En vivo",
                    Constants.STATUS_FINISHED  to "Finalizados"
                ),
                selected = state.selectedStatus,
                onSelect = { viewModel.filterByStatus(it) }
            )

            // Filtros de fase
            FilterRow(
                options = listOf(
                    null to "Todas las fases",
                    Constants.PHASE_GROUP       to "Grupos",
                    Constants.PHASE_ROUND_OF_16 to "Octavos",
                    Constants.PHASE_QUARTER     to "Cuartos",
                    Constants.PHASE_SEMI        to "Semis",
                    Constants.PHASE_FINAL       to "Final"
                ),
                selected = state.selectedPhase,
                onSelect = { viewModel.filterByPhase(it) }
            )

            // Filtro de fecha
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = state.selectedDate != null,
                    onClick  = { showDatePicker = true },
                    label    = {
                        Text(
                            text  = state.selectedDate ?: "Fecha",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    trailingIcon = if (state.selectedDate != null) {
                        { Icon(Icons.Default.Close, contentDescription = "Quitar fecha",
                            modifier = Modifier.size(16.dp).clickable(onClick = { viewModel.filterByDate(null) })) }
                    } else null
                )
            }

            HorizontalDivider()

            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.error != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.error!!, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { viewModel.load() }) { Text("Reintentar") }
                        }
                    }
                }
                state.matches.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay partidos con este filtro", color = MaterialTheme.colorScheme.outline)
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.matches, key = { it.id }) { match ->
                            MatchCard(
                                match      = match,
                                prediction = state.predictions[match.id],
                                onClick    = { onNavigateToDetail(match.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    options: List<Pair<String?, String>>,
    selected: String?,
    onSelect: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            FilterChip(
                selected = selected == value,
                onClick  = { onSelect(value) },
                label    = { Text(label, style = MaterialTheme.typography.labelMedium) }
            )
        }
    }
}

@Composable
private fun MatchCard(match: Match, prediction: PredictionDto?, onClick: () -> Unit) {
    val statusColor = when (match.status) {
        Constants.STATUS_LIVE     -> MaterialTheme.colorScheme.error
        Constants.STATUS_FINISHED -> MaterialTheme.colorScheme.outline
        else                      -> MaterialTheme.colorScheme.primary
    }
    val statusLabel = when (match.status) {
        Constants.STATUS_LIVE      -> "EN VIVO"
        Constants.STATUS_FINISHED  -> "Finalizado"
        Constants.STATUS_SCHEDULED -> "Programado"
        else                       -> match.status
    }

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Fase + estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text  = match.stage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    text  = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))

            // Equipos y marcador
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text      = match.homeTeam,
                    style     = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier  = Modifier.weight(1f)
                )
                if (match.homeScore != null && match.awayScore != null) {
                    Text(
                        text      = "${match.homeScore} - ${match.awayScore}",
                        style     = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier  = Modifier.padding(horizontal = 8.dp)
                    )
                } else {
                    Text(
                        text     = "VS",
                        style    = MaterialTheme.typography.labelMedium,
                        color    = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
                Text(
                    text      = match.awayTeam,
                    style     = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier  = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(6.dp))
            HorizontalDivider()
            Spacer(Modifier.height(6.dp))

            // Fecha y estadio
            Text(
                text  = match.date.take(10) + if (match.date.length > 10) "  ${match.date.substring(11, 16)}" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
            if (match.stadiumName.isNotEmpty()) {
                Text(
                    text  = "${match.stadiumName}, ${match.stadiumCity}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // Pronóstico del usuario
            if (prediction != null) {
                Spacer(Modifier.height(4.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text  = "Tu pronóstico: ${prediction.homeScore} - ${prediction.awayScore}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        if ((prediction.pointsEarned ?: 0) > 0) {
                            Text(
                                text  = "+${prediction.pointsEarned} pts",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}