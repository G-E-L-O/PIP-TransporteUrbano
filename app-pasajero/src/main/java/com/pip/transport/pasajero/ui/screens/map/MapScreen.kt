package com.pip.transport.pasajero.ui.screens.map

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onBack: () -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.loadRoutes()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mapa de Rutas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.error != null -> {
                    // Mostrar error
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Error al cargar el mapa",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = uiState.error ?: "Error desconocido",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Button(onClick = { viewModel.loadRoutes() }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
                uiState.routes.isNotEmpty() -> {
                    // Mostrar mapa - sin try-catch alrededor de composables
                    val defaultLocation = LatLng(-12.0464, -77.0428) // Lima, Perú
                    val cameraPositionState = rememberCameraPositionState {
                        position = CameraPosition.fromLatLngZoom(
                            defaultLocation,
                            12f
                        )
                    }
                    
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        properties = MapProperties(
                            isMyLocationEnabled = false, // Deshabilitado para evitar crash si no hay permisos
                            mapType = MapType.NORMAL
                        ),
                        uiSettings = MapUiSettings(
                            myLocationButtonEnabled = false, // Deshabilitado para evitar crash
                            zoomControlsEnabled = true,
                            compassEnabled = true
                        )
                    ) {
                        // Marcadores de paradas
                        uiState.routes.forEach { route ->
                            route.stops.forEach { stop ->
                                // Validar coordenadas antes de crear marcador
                                if (stop.latitude.isFinite() && stop.longitude.isFinite()) {
                                    Marker(
                                        state = rememberMarkerState(
                                            position = LatLng(stop.latitude, stop.longitude)
                                        ),
                                        title = stop.name,
                                        snippet = "Ruta: ${route.name}"
                                    )
                                }
                            }
                            
                            // Polilínea de la ruta (conectar paradas)
                            if (route.stops.size >= 2) {
                                val routePoints = route.stops
                                    .filter { it.latitude.isFinite() && it.longitude.isFinite() }
                                    .map { stop ->
                                        LatLng(stop.latitude, stop.longitude)
                                    }
                                
                                if (routePoints.size >= 2) {
                                    Polyline(
                                        points = routePoints,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    // Placeholder mientras carga
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}
