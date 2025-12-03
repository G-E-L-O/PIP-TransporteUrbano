package com.pip.transport.pasajero.ui.screens.purchase

import androidx.compose.foundation.clickable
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
import com.pip.transport.core.domain.model.Route
import com.pip.transport.core.domain.model.Stop


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseScreen(
    onBack: () -> Unit,
    onPurchaseComplete: (String) -> Unit,
    viewModel: PurchaseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comprar Boleto") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            if (uiState.selectedRoute != null && uiState.originStop != null) {
                PurchaseBottomBar(
                    amount = uiState.amount,
                    paymentMethod = uiState.paymentMethod,
                    isLoading = uiState.isLoading,
                    onPaymentMethodClick = { /* TODO: Mostrar selector */ },
                    onPurchaseClick = {
                        // TODO: Obtener userId real
                        viewModel.purchaseTicket(
                            userId = "user123",
                            onSuccess = onPurchaseComplete,
                            onError = { error ->
                                // Mostrar error
                            }
                        )
                    }
                )
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading && uiState.routes.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            uiState.error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Error,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = uiState.error ?: "Error desconocido",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadRoutes() }) {
                        Text("Reintentar")
                    }
                }
            }
            
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Selección de Ruta
                    item {
                        Text(
                            text = "Seleccionar Ruta",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    
                    items(uiState.routes) { route ->
                        RouteCard(
                            route = route,
                            isSelected = uiState.selectedRoute?.id == route.id,
                            onClick = { viewModel.selectRoute(route) }
                        )
                    }
                    
                    // Selección de Paradas (solo si hay ruta seleccionada)
                    uiState.selectedRoute?.let { route ->
                        item {
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            Text(
                                text = "Parada de Origen",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        
                        items(route.stops) { stop ->
                            StopCard(
                                stop = stop,
                                isSelected = uiState.originStop?.id == stop.id,
                                onClick = { viewModel.selectOriginStop(stop) }
                            )
                        }
                        
                        // Selección de Destino (opcional)
                        if (uiState.originStop != null) {
                            item {
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                Text(
                                    text = "Parada de Destino (Opcional)",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Selecciona para calcular precio exacto",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            items(route.stops.filter { it.id != uiState.originStop?.id }) { stop ->
                                StopCard(
                                    stop = stop,
                                    isSelected = uiState.destinationStop?.id == stop.id,
                                    onClick = { viewModel.selectDestinationStop(stop) }
                                )
                            }
                        }
                        
                        // Método de Pago
                        if (uiState.originStop != null) {
                            item {
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                Text(
                                    text = "Método de Pago",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            
                            item {
                                PaymentMethodSelector(
                                    selectedMethod = uiState.paymentMethod,
                                    onMethodSelected = viewModel::selectPaymentMethod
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
private fun RouteCard(
    route: Route,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = route.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = route.code,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Precio base: S/ ${"%.2f".format(route.basePrice)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun StopCard(
    stop: Stop,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stop.name,
                    style = MaterialTheme.typography.titleSmall
                )
                if (stop.isInformalZone) {
                    Text(
                        text = "Zona informal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodSelector(
    selectedMethod: PaymentMethod,
    onMethodSelected: (PaymentMethod) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PaymentMethodChip(
            method = PaymentMethod.YAPE,
            isSelected = selectedMethod == PaymentMethod.YAPE,
            onClick = { onMethodSelected(PaymentMethod.YAPE) }
        )
        PaymentMethodChip(
            method = PaymentMethod.PLIN,
            isSelected = selectedMethod == PaymentMethod.PLIN,
            onClick = { onMethodSelected(PaymentMethod.PLIN) }
        )
        PaymentMethodChip(
            method = PaymentMethod.WALLET,
            isSelected = selectedMethod == PaymentMethod.WALLET,
            onClick = { onMethodSelected(PaymentMethod.WALLET) }
        )
    }
}

@Composable
private fun PaymentMethodChip(
    method: PaymentMethod,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(method.name) }
    )
}

@Composable
private fun PurchaseBottomBar(
    amount: Double,
    paymentMethod: PaymentMethod,
    isLoading: Boolean,
    onPaymentMethodClick: () -> Unit,
    onPurchaseClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total a Pagar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "S/ ${"%.2f".format(amount)}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Button(
                    onClick = onPurchaseClick,
                    enabled = !isLoading && amount > 0,
                    modifier = Modifier.height(56.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Comprar")
                    }
                }
            }
        }
    }
}
