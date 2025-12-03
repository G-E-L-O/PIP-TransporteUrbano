package com.pip.transport.pasajero.ui.screens.collector

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun CollectorHomeScreen(
    onNavigateToValidation: () -> Unit,
    onNavigateToManualPayment: () -> Unit = {},
    onNavigateToPassengerList: () -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit,
    viewModel: CollectorHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cobrador") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Perfil")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToValidation,
                icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                text = { Text("Validar Boleto") }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Estado del Turno
            item {
                ShiftStatusCard(
                    shiftActive = uiState.shiftActive,
                    assignedDriver = uiState.assignedDriver,
                    assignedRoute = uiState.assignedRoute,
                    onStartShift = { viewModel.startShift() },
                    onEndShift = { viewModel.endShift() },
                    onSelectDriver = { viewModel.selectDriver() }
                )
            }
            
            // Estadísticas del Día
            item {
                Text(
                    text = "Estadísticas del Día",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "Validaciones",
                        value = uiState.totalValidations.toString(),
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Efectivo",
                        value = "S/ ${"%.2f".format(uiState.totalCash)}",
                        icon = Icons.Default.Payment,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Acciones Rápidas
            item {
                Text(
                    text = "Acciones Rápidas",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            
            item {
                ActionCard(
                    title = "Cobro Manual",
                    description = "Registrar pago en efectivo",
                    icon = Icons.Default.AttachMoney,
                    onClick = onNavigateToManualPayment
                )
            }
            
            item {
                ActionCard(
                    title = "Lista de Pasajeros",
                    description = "Ver pasajeros del turno",
                    icon = Icons.Default.People,
                    onClick = onNavigateToPassengerList
                )
            }
            
            item {
                ActionCard(
                    title = "Validaciones Offline",
                    description = "${uiState.offlineValidations} pendientes de sincronizar",
                    icon = Icons.Default.CloudOff,
                    onClick = { viewModel.syncOffline() }
                )
            }
        }
    }
}

@Composable
private fun ShiftStatusCard(
    shiftActive: Boolean,
    assignedDriver: String?,
    assignedRoute: String?,
    onStartShift: () -> Unit,
    onEndShift: () -> Unit,
    onSelectDriver: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (shiftActive) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (shiftActive) "Turno Activo" else "Turno Inactivo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    if (assignedDriver != null) {
                        Text(
                            text = "Conductor: $assignedDriver",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (assignedRoute != null) {
                        Text(
                            text = "Ruta: $assignedRoute",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                
                Icon(
                    if (shiftActive) Icons.Default.PlayCircle else Icons.Default.StopCircle,
                    contentDescription = null,
                    tint = if (shiftActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            
            if (!shiftActive) {
                Button(
                    onClick = onStartShift,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar Turno")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (assignedDriver == null) {
                        OutlinedButton(
                            onClick = onSelectDriver,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Asignar Conductor")
                        }
                    }
                    OutlinedButton(
                        onClick = onEndShift,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Finalizar Turno")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

