package com.pip.transport.pasajero.ui.screens.driver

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
fun DriverHomeScreen(
    onNavigateToMap: () -> Unit,
    onNavigateToEmergency: () -> Unit = {},
    onNavigateToTraffic: () -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit,
    viewModel: DriverHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Conductor") },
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
                    currentRoute = uiState.currentRoute,
                    onStartShift = { viewModel.startShift() },
                    onEndShift = { viewModel.endShift() }
                )
            }
            
            // GPS Status
            item {
                GpsStatusCard(
                    gpsActive = uiState.gpsActive,
                    currentLocation = uiState.currentLocation,
                    onToggleGps = { viewModel.toggleGps() }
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
                        title = "Pasajeros",
                        value = uiState.totalPassengers.toString(),
                        icon = Icons.Default.People,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Distancia",
                        value = "${"%.1f".format(uiState.distanceKm)} km",
                        icon = Icons.Default.Route,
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
                    title = "Mapa de Pasajeros",
                    description = "${uiState.waitingPassengers} pasajeros esperando",
                    icon = Icons.Default.LocationOn,
                    onClick = onNavigateToMap
                )
            }
            
            item {
                ActionCard(
                    title = "Botón de Emergencia",
                    description = "Reportar incidente inmediatamente",
                    icon = Icons.Default.Warning,
                    onClick = onNavigateToEmergency,
                    isEmergency = true
                )
            }
            
            item {
                ActionCard(
                    title = "Notificaciones de Tráfico",
                    description = "Ver estado del tráfico en ruta",
                    icon = Icons.Default.Traffic,
                    onClick = onNavigateToTraffic
                )
            }
        }
    }
}

@Composable
private fun ShiftStatusCard(
    shiftActive: Boolean,
    currentRoute: String?,
    onStartShift: () -> Unit,
    onEndShift: () -> Unit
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
                    if (currentRoute != null) {
                        Text(
                            text = "Ruta: $currentRoute",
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
                OutlinedButton(
                    onClick = onEndShift,
                    modifier = Modifier.fillMaxWidth(),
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

@Composable
private fun GpsStatusCard(
    gpsActive: Boolean,
    currentLocation: String?,
    onToggleGps: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = if (gpsActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Column {
                    Text(
                        text = if (gpsActive) "GPS Activo" else "GPS Inactivo",
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (currentLocation != null) {
                        Text(
                            text = currentLocation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            Switch(
                checked = gpsActive,
                onCheckedChange = { onToggleGps() }
            )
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
    onClick: () -> Unit,
    isEmergency: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = if (isEmergency) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        } else {
            CardDefaults.cardColors()
        }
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
                tint = if (isEmergency) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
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

