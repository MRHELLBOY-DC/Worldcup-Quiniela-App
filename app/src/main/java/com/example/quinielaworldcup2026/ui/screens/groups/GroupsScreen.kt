package com.example.quinielaworldcup2026.ui.screens.groups

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quinielaworldcup2026.domain.model.Group
import com.example.quinielaworldcup2026.ui.components.EmptyStateCard
import com.example.quinielaworldcup2026.ui.components.ErrorStateCard
import com.example.quinielaworldcup2026.ui.components.HeroPanel
import com.example.quinielaworldcup2026.ui.components.PremiumCard
import com.example.quinielaworldcup2026.ui.components.ProductionTopBar
import com.example.quinielaworldcup2026.ui.components.SafetyNoticeCard
import com.example.quinielaworldcup2026.ui.components.StatusChip
import com.example.quinielaworldcup2026.ui.components.StatusTone
import com.example.quinielaworldcup2026.ui.components.WorldCupBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    viewModel: GroupsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.showCreateDialog) {
        CreateGroupDialog(onConfirm = { viewModel.createGroup(it) }, onDismiss = { viewModel.hideCreateDialog() })
    }
    if (state.showJoinDialog) {
        JoinGroupDialog(onConfirm = { viewModel.joinGroup(it) }, onDismiss = { viewModel.hideJoinDialog() })
    }

    WorldCupBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                ProductionTopBar(
                    title = "Mis grupos",
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                    },
                    actions = {
                        TextButton(onClick = { viewModel.showJoinDialog() }) { Text("Unirse") }
                        IconButton(onClick = { viewModel.showCreateDialog() }) { Icon(Icons.Default.Add, contentDescription = "Crear grupo") }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    HeroPanel(
                        eyebrow = "GRUPOS PRIVADOS",
                        title = "Compite con amigos",
                        subtitle = "Crea grupos, comparte códigos y compara puntos recreativos sin apuestas ni dinero."
                    )
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { viewModel.showCreateDialog() }, modifier = Modifier.weight(1f).height(52.dp)) {
                            Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Crear")
                        }
                        FilledTonalButton(onClick = { viewModel.showJoinDialog() }, modifier = Modifier.weight(1f).height(52.dp)) {
                            Text("Unirse")
                        }
                    }
                }

                item { SafetyNoticeCard() }

                state.error?.let { item { ErrorStateCard(message = it) } }
                state.successMessage?.let { item { SuccessBanner(it) { viewModel.clearMessages() } } }

                when {
                    state.isLoading && state.groups.isEmpty() -> {
                        item { Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                    }
                    state.groups.isEmpty() -> {
                        item {
                            EmptyStateCard(
                                title = "Todavía no estás en ningún grupo",
                                message = "Crea un grupo para tu curso, familia o amigos, o únete con un código de invitación."
                            )
                        }
                    }
                    else -> {
                        items(state.groups, key = { it.id }) { group ->
                            GroupCard(group = group, onClick = { onNavigateToDetail(group.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupCard(group: Group, onClick: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(10.dp))
                    }
                    Column {
                        Text(group.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${group.membersCount} miembros", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                    }
                }
                if (group.userScore > 0) StatusChip("${group.userScore} pts", StatusTone.Warning)
            }

            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Código", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                StatusChip(group.code, StatusTone.Scheduled)
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(group.code))
                        copied = true
                    },
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (copied) "Copiado" else "Copiar")
                }
            }
        }
    }
}

@Composable
private fun CreateGroupDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear grupo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Usa grupos privados para jugar entre amigos sin apuestas ni dinero.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre del grupo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onConfirm(name) }, enabled = name.isNotBlank()) { Text("Crear") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun JoinGroupDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Unirse a grupo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ingresa el código que te compartieron.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Código de invitación") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onConfirm(code) }, enabled = code.isNotBlank()) { Text("Unirse") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun SuccessBanner(message: String, onDismiss: () -> Unit) {
    PremiumCard(containerColor = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(message, color = MaterialTheme.colorScheme.onTertiaryContainer, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text("OK") }
        }
    }
}
