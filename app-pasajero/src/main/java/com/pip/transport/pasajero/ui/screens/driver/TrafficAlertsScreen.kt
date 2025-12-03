package com.pip.transport.pasajero.ui.screens.driver

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrafficAlertsScreen(
    onBack: () -> Unit,
    viewModel: TrafficAlertsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.loadTrafficAlerts()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alertas de Tráfico") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Estado de la Ruta Actual
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Estado de la Ruta",
                            style = MaterialTheme.typography.titleMedium
                        )
                        TrafficStatusChip(status = uiState.currentRouteStatus)
                    }
                    Text(
                        text = uiState.currentRouteName ?: "No hay ruta activa",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Lista de Alertas
            if (uiState.alerts.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "No hay alertas de tráfico",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tu ruta está libre de tráfico",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.alerts) { alert ->
                        TrafficAlertCard(alert = alert)
                    }
                }
            }
        }
    }
}

enum class TrafficStatus {
    CLEAR, MODERATE, HEAVY, BLOCKED
}

data class TrafficAlert(
    val id: String,
    val type: AlertType,
    val title: String,
    val description: String,
    val location: String,
    val severity: TrafficStatus,
    val timestamp: String
)

enum class AlertType {
    CONGESTION, ACCIDENT, CONSTRUCTION, OTHER
}

@Composable
private fun TrafficStatusChip(status: TrafficStatus) {
    val (text, color) = when (status) {
        TrafficStatus.CLEAR -> "Libre" to MaterialTheme.colorScheme.primary
        TrafficStatus.MODERATE -> "Moderado" to MaterialTheme.colorScheme.secondary
        TrafficStatus.HEAVY -> "Pesado" to MaterialTheme.colorScheme.error
        TrafficStatus.BLOCKED -> "Bloqueado" to MaterialTheme.colorScheme.error
    }
    
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}

@Composable
private fun TrafficAlertCard(alert: TrafficAlert) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        when (alert.type) {
                            AlertType.CONGESTION -> Icons.Default.Traffic
                            AlertType.ACCIDENT -> Icons.Default.Warning
                            AlertType.CONSTRUCTION -> Icons.Default.Build
                            AlertType.OTHER -> Icons.Default.Info
                        },
                        contentDescription = null,
                        tint = when (alert.severity) {
                            TrafficStatus.HEAVY, TrafficStatus.BLOCKED -> MaterialTheme.colorScheme.error
                            TrafficStatus.MODERATE -> MaterialTheme.colorScheme.secondary
                            TrafficStatus.CLEAR -> MaterialTheme.colorScheme.primary
                        }
                    )
                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                TrafficStatusChip(status = alert.severity)
            }
            
            Text(
                text = alert.description,
                style = MaterialTheme.typography.bodyMedium
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = alert.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = alert.timestamp,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

