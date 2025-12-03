package com.pip.transport.pasajero.ui.screens.driver

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pip.transport.core.data.emergency.EmergencyType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(
    onBack: () -> Unit,
    viewModel: EmergencyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reporte de Emergencia") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    titleContentColor = MaterialTheme.colorScheme.onError
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Advertencia
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Solo usar en caso de emergencia real",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            
            // Tipo de Emergencia
            Text(
                text = "Selecciona el tipo de emergencia",
                style = MaterialTheme.typography.titleLarge
            )
            
            EmergencyTypeCard(
                title = "Accidente",
                description = "Accidente de tránsito",
                icon = Icons.Default.Warning,
                isSelected = uiState.emergencyType == EmergencyType.ACCIDENT,
                onClick = { viewModel.selectType(EmergencyType.ACCIDENT) }
            )
            
            EmergencyTypeCard(
                title = "Avería",
                description = "Problema mecánico del vehículo",
                icon = Icons.Default.Build,
                isSelected = uiState.emergencyType == EmergencyType.BREAKDOWN,
                onClick = { viewModel.selectType(EmergencyType.BREAKDOWN) }
            )
            
            EmergencyTypeCard(
                title = "Emergencia Médica",
                description = "Problema médico a bordo",
                icon = Icons.Default.LocalHospital,
                isSelected = uiState.emergencyType == EmergencyType.MEDICAL,
                onClick = { viewModel.selectType(EmergencyType.MEDICAL) }
            )
            
            EmergencyTypeCard(
                title = "Seguridad",
                description = "Problema de seguridad",
                icon = Icons.Default.Security,
                isSelected = uiState.emergencyType == EmergencyType.SECURITY,
                onClick = { viewModel.selectType(EmergencyType.SECURITY) }
            )
            
            EmergencyTypeCard(
                title = "Tráfico",
                description = "Problema de tráfico",
                icon = Icons.Default.Traffic,
                isSelected = uiState.emergencyType == EmergencyType.TRAFFIC,
                onClick = { viewModel.selectType(EmergencyType.TRAFFIC) }
            )
            
            EmergencyTypeCard(
                title = "Otro",
                description = "Otra emergencia",
                icon = Icons.Default.Info,
                isSelected = uiState.emergencyType == EmergencyType.OTHER,
                onClick = { viewModel.selectType(EmergencyType.OTHER) }
            )
            
            // Descripción adicional
            if (uiState.emergencyType != null) {
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = { viewModel.updateDescription(it) },
                    label = { Text("Descripción adicional (opcional)") },
                    placeholder = { Text("Detalles de la emergencia") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Botón de Reporte
            Button(
                onClick = { viewModel.reportEmergency() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState.emergencyType != null && !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onError
                    )
                } else {
                    Icon(Icons.Default.Warning, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reportar Emergencia")
                }
            }
            
            // Resultado
            uiState.result?.let { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (result.success) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (result.success) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (result.success) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = result.message,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun EmergencyTypeCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(
                2.dp,
                MaterialTheme.colorScheme.error
            )
        } else null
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
                tint = if (isSelected) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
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
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

