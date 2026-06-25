package com.example.quinielaworldcup2026.ui.screens.matches

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quinielaworldcup2026.domain.model.Match
import com.example.quinielaworldcup2026.util.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: MatchDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }
    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del partido") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.match == null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error ?: "Error al cargar", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { viewModel.load() }) { Text("Reintentar") }
                    }
                }
            }
            else -> {
                val match = state.match!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MatchInfoCard(match)
                    PredictionCard(
                        match      = match,
                        state      = state,
                        onHomeChange    = viewModel::onHomeScoreChange,
                        onAwayChange    = viewModel::onAwayScoreChange,
                        onIncrHome      = viewModel::incrementHome,
                        onDecrHome      = viewModel::decrementHome,
                        onIncrAway      = viewModel::incrementAway,
                        onDecrAway      = viewModel::decrementAway,
                        onSave          = viewModel::savePrediction
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchInfoCard(match: Match) {
    val statusLabel = when (match.status) {
        Constants.STATUS_LIVE      -> "EN VIVO"
        Constants.STATUS_FINISHED  -> "Finalizado"
        Constants.STATUS_SCHEDULED -> "Programado"
        else                       -> match.status
    }
    val statusColor = when (match.status) {
        Constants.STATUS_LIVE     -> MaterialTheme.colorScheme.error
        Constants.STATUS_FINISHED -> MaterialTheme.colorScheme.outline
        else                      -> MaterialTheme.colorScheme.primary
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                    text       = statusLabel,
                    style      = MaterialTheme.typography.labelSmall,
                    color      = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            // Equipos y marcador
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text       = match.homeTeam,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign  = TextAlign.Center,
                    modifier   = Modifier.weight(1f)
                )

                if (match.homeScore != null && match.awayScore != null) {
                    Text(
                        text       = "${match.homeScore}  –  ${match.awayScore}",
                        style      = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier   = Modifier.padding(horizontal = 8.dp)
                    )
                } else {
                    Text(
                        text     = "VS",
                        style    = MaterialTheme.typography.titleLarge,
                        color    = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                Text(
                    text       = match.awayTeam,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign  = TextAlign.Center,
                    modifier   = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            // Fecha
            val dateFormatted = match.date.take(10) +
                if (match.date.length > 10) "  ${match.date.substring(11, 16)}" else ""
            Text(
                text  = dateFormatted,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )

            // Estadio
            if (match.stadiumName.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text  = "${match.stadiumName}, ${match.stadiumCity}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun PredictionCard(
    match: Match,
    state: MatchDetailUiState,
    onHomeChange: (String) -> Unit,
    onAwayChange: (String) -> Unit,
    onIncrHome: () -> Unit,
    onDecrHome: () -> Unit,
    onIncrAway: () -> Unit,
    onDecrAway: () -> Unit,
    onSave: () -> Unit
) {
    val canPredict = match.status == Constants.STATUS_SCHEDULED
    val prediction = state.prediction

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text       = "Tu pronóstico",
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(16.dp))

            when {
                // Partido terminado → mostrar resultado del pronóstico
                match.status == "finished" && prediction != null -> {
                    PredictionResult(prediction.homeScore, prediction.awayScore, prediction.pointsEarned)
                }

                // Sin pronóstico y ya empezó → bloquear
                match.status != "scheduled" && prediction == null -> {
                    Text(
                        text  = "No registraste un pronóstico para este partido",
                        color = MaterialTheme.colorScheme.outline,
                        textAlign = TextAlign.Center
                    )
                }

                // Partido programado o con pronóstico editable → mostrar formulario
                else -> {
                    if (!canPredict && prediction != null) {
                        // partido en vivo con pronóstico guardado
                        PredictionResult(prediction.homeScore, prediction.awayScore, prediction.pointsEarned)
                    } else {
                        // formulario editable
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ScoreCounter(
                                label   = match.homeTeam,
                                value   = state.homeScoreInput,
                                onValueChange = onHomeChange,
                                onIncrement   = onIncrHome,
                                onDecrement   = onDecrHome
                            )

                            Text(
                                text  = "–",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.outline
                            )

                            ScoreCounter(
                                label   = match.awayTeam,
                                value   = state.awayScoreInput,
                                onValueChange = onAwayChange,
                                onIncrement   = onIncrAway,
                                onDecrement   = onDecrAway
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        val isValid = state.homeScoreInput.isNotBlank() && state.awayScoreInput.isNotBlank()
                        val buttonLabel = if (prediction != null) "Actualizar pronóstico" else "Guardar pronóstico"

                        Button(
                            onClick  = onSave,
                            enabled  = isValid && !state.isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(
                                    modifier  = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color     = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text(buttonLabel)
                            }
                        }

                        if (prediction != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text  = "Pronóstico actual: ${prediction.homeScore} – ${prediction.awayScore}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreCounter(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text  = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 90.dp)
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrement, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Remove, contentDescription = "Menos")
            }
            OutlinedTextField(
                value         = value,
                onValueChange = onValueChange,
                modifier      = Modifier.width(56.dp),
                textStyle     = LocalTextStyle.current.copy(
                    textAlign  = TextAlign.Center,
                    fontSize   = 22.sp,
                    fontWeight = FontWeight.Bold
                ),
                singleLine    = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder   = { Text("0", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
            )
            IconButton(onClick = onIncrement, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Más")
            }
        }
    }
}

@Composable
private fun PredictionResult(homeScore: Int, awayScore: Int, pointsEarned: Int?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text       = "$homeScore  –  $awayScore",
            style      = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        if ((pointsEarned ?: 0) > 0) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text      = "+$pointsEarned puntos",
                    style     = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color     = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier  = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        } else {
            Text(
                text  = "Sin puntos en este partido",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}