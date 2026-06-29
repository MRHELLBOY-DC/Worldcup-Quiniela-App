package com.example.quinielaworldcup2026.ui.screens.matches

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SportsSoccer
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

    WorldCupBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                ProductionTopBar(
                    title = "Detalle del partido",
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
                state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.match == null -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    ErrorStateCard(message = state.error ?: "No se pudo cargar el partido", onRetry = { viewModel.load() }, modifier = Modifier.padding(18.dp))
                }
                else -> {
                    val match = state.match!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HeroPanel(
                            eyebrow = match.stage.uppercase(),
                            title = "${match.homeTeam} vs ${match.awayTeam}",
                            subtitle = "Registra tu pronóstico recreativo antes del inicio del partido."
                        )
                        MatchInfoCard(match)
                        SafetyNoticeCard()
                        PredictionCard(
                            match = match,
                            state = state,
                            onHomeChange = viewModel::onHomeScoreChange,
                            onAwayChange = viewModel::onAwayScoreChange,
                            onIncrHome = viewModel::incrementHome,
                            onDecrHome = viewModel::decrementHome,
                            onIncrAway = viewModel::incrementAway,
                            onDecrAway = viewModel::decrementAway,
                            onSave = viewModel::savePrediction
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchInfoCard(match: Match) {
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

    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(match.stage, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            StatusChip(statusLabel, tone)
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(match.homeTeam, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            if (match.homeScore != null && match.awayScore != null) {
                Text("${match.homeScore} – ${match.awayScore}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp))
            } else {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                    Text("VS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
            Text(match.awayTeam, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        }

        HorizontalDivider()
        val dateFormatted = match.date.take(10) + if (match.date.length > 10) " · ${match.date.substring(11, 16)}" else ""
        Text(dateFormatted, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
        if (match.stadiumName.isNotEmpty()) {
            Text("${match.stadiumName}, ${match.stadiumCity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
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

    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text("Tu pronóstico recreativo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("No involucra dinero, apuestas ni premios canjeables.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        }

        when {
            match.status == Constants.STATUS_FINISHED && prediction != null -> PredictionResult(prediction.homeScore, prediction.awayScore, prediction.pointsEarned)
            match.status != Constants.STATUS_SCHEDULED && prediction == null -> EmptyStateCard(
                title = "Pronóstico cerrado",
                message = "Este partido ya inició o finalizó. No registraste un pronóstico para este encuentro."
            )
            !canPredict && prediction != null -> PredictionResult(prediction.homeScore, prediction.awayScore, prediction.pointsEarned)
            else -> PredictionForm(
                match = match,
                state = state,
                predictionExists = prediction != null,
                onHomeChange = onHomeChange,
                onAwayChange = onAwayChange,
                onIncrHome = onIncrHome,
                onDecrHome = onDecrHome,
                onIncrAway = onIncrAway,
                onDecrAway = onDecrAway,
                onSave = onSave
            )
        }
    }
}

@Composable
private fun PredictionForm(
    match: Match,
    state: MatchDetailUiState,
    predictionExists: Boolean,
    onHomeChange: (String) -> Unit,
    onAwayChange: (String) -> Unit,
    onIncrHome: () -> Unit,
    onDecrHome: () -> Unit,
    onIncrAway: () -> Unit,
    onDecrAway: () -> Unit,
    onSave: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        ScoreCounter(match.homeTeam, state.homeScoreInput, onHomeChange, onIncrHome, onDecrHome)
        Text("–", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 8.dp))
        ScoreCounter(match.awayTeam, state.awayScoreInput, onAwayChange, onIncrAway, onDecrAway)
    }

    val isValid = state.homeScoreInput.isNotBlank() && state.awayScoreInput.isNotBlank()
    Button(
        onClick = onSave,
        enabled = isValid && !state.isSaving,
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        if (state.isSaving) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
        } else {
            Text(if (predictionExists) "Actualizar pronóstico" else "Guardar pronóstico")
        }
    }

    if (predictionExists) {
        Text("Puedes actualizarlo hasta antes del inicio del partido.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun ScoreCounter(label: String, value: String, onValueChange: (String) -> Unit, onIncrement: () -> Unit, onDecrement: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 112.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrement, modifier = Modifier.size(38.dp)) { Icon(Icons.Default.Remove, contentDescription = "Menos") }
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.width(64.dp),
                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 22.sp, fontWeight = FontWeight.Bold),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = { Text("0", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
            )
            IconButton(onClick = onIncrement, modifier = Modifier.size(38.dp)) { Icon(Icons.Default.Add, contentDescription = "Más") }
        }
    }
}

@Composable
private fun PredictionResult(homeScore: Int, awayScore: Int, pointsEarned: Int?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Text("$homeScore – $awayScore", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
        if ((pointsEarned ?: 0) > 0) {
            StatusChip("+$pointsEarned puntos recreativos", StatusTone.Success)
        } else {
            Text("Sin puntos en este partido", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
        }
    }
}
