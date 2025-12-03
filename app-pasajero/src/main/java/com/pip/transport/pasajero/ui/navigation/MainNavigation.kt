package com.pip.transport.pasajero.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pip.transport.core.domain.model.UserRole
import com.pip.transport.pasajero.ui.auth.LoginScreen
import com.pip.transport.pasajero.ui.screens.collector.CollectorHomeScreen
import com.pip.transport.pasajero.ui.screens.collector.ValidationScreen
import com.pip.transport.pasajero.ui.screens.collector.ManualPaymentScreen
import com.pip.transport.pasajero.ui.screens.collector.PassengerListScreen
import com.pip.transport.pasajero.ui.screens.driver.DriverHomeScreen
import com.pip.transport.pasajero.ui.screens.driver.PassengerMapScreen
import com.pip.transport.pasajero.ui.screens.driver.EmergencyScreen
import com.pip.transport.pasajero.ui.screens.driver.TrafficAlertsScreen
import com.pip.transport.pasajero.ui.screens.home.HomeScreen
import com.pip.transport.pasajero.ui.screens.ticket.TicketScreen
import com.pip.transport.pasajero.ui.screens.purchase.PurchaseScreen
import com.pip.transport.pasajero.ui.screens.map.MapScreen
import com.pip.transport.pasajero.ui.screens.profile.ProfileScreen
import com.pip.transport.pasajero.ui.screens.history.HistoryScreen
import com.pip.transport.core.data.repository.UserRepositoryImpl

sealed class MainScreen(val route: String) {
    data object Login : MainScreen("login")
    data object PassengerHome : MainScreen("passenger/home")
    data object CollectorHome : MainScreen("collector/home")
    data object DriverHome : MainScreen("driver/home")
    data object Ticket : MainScreen("ticket/{ticketId}") {
        fun createRoute(ticketId: String) = "ticket/$ticketId"
    }
    data object Purchase : MainScreen("purchase")
    data object Map : MainScreen("map")
    data object Profile : MainScreen("profile")
    data object History : MainScreen("history")
    // Cobrador
    data object Validation : MainScreen("validation")
    data object ManualPayment : MainScreen("manual_payment")
    data object PassengerList : MainScreen("passenger_list")
    // Conductor
    data object PassengerMap : MainScreen("passenger_map")
    data object Emergency : MainScreen("emergency")
    data object TrafficAlerts : MainScreen("traffic_alerts")
}

@Composable
fun MainNavigation(
    initialRole: UserRole? = null
) {
    val navController = rememberNavController()
    var currentRole by remember { mutableStateOf<UserRole?>(initialRole) }
    
    // Determinar destino inicial
    val startDestination = when (currentRole) {
        UserRole.PASSENGER -> MainScreen.PassengerHome.route
        UserRole.COLLECTOR -> MainScreen.CollectorHome.route
        UserRole.DRIVER -> MainScreen.DriverHome.route
        else -> MainScreen.Login.route
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Login / Selector de Rol
        composable(MainScreen.Login.route) {
            LoginScreen(
                onLoginSuccess = { role ->
                    currentRole = role
                    when (role) {
                        UserRole.PASSENGER -> navController.navigate(MainScreen.PassengerHome.route) {
                            popUpTo(MainScreen.Login.route) { inclusive = true }
                        }
                        UserRole.COLLECTOR -> navController.navigate(MainScreen.CollectorHome.route) {
                            popUpTo(MainScreen.Login.route) { inclusive = true }
                        }
                        UserRole.DRIVER -> navController.navigate(MainScreen.DriverHome.route) {
                            popUpTo(MainScreen.Login.route) { inclusive = true }
                        }
                        else -> {}
                    }
                }
            )
        }
        
        // Navegación Pasajero
        composable(MainScreen.PassengerHome.route) {
            HomeScreen(
                onNavigateToTicket = { ticketId ->
                    navController.navigate(MainScreen.Ticket.createRoute(ticketId))
                },
                onNavigateToPurchase = {
                    navController.navigate(MainScreen.Purchase.route)
                },
                onNavigateToMap = {
                    navController.navigate(MainScreen.Map.route)
                },
                onNavigateToProfile = {
                    navController.navigate(MainScreen.Profile.route)
                },
                onNavigateToHistory = {
                    navController.navigate(MainScreen.History.route)
                },
                onLogout = {
                    currentRole = null
                    navController.navigate(MainScreen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Navegación Cobrador
        composable(MainScreen.CollectorHome.route) {
            CollectorHomeScreen(
                onNavigateToValidation = {
                    navController.navigate(MainScreen.Validation.route)
                },
                onNavigateToManualPayment = {
                    navController.navigate(MainScreen.ManualPayment.route)
                },
                onNavigateToPassengerList = {
                    navController.navigate(MainScreen.PassengerList.route)
                },
                onNavigateToProfile = {
                    navController.navigate(MainScreen.Profile.route)
                },
                onLogout = {
                    currentRole = null
                    navController.navigate(MainScreen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(MainScreen.Validation.route) {
            ValidationScreen(
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(MainScreen.ManualPayment.route) {
            ManualPaymentScreen(
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(MainScreen.PassengerList.route) {
            PassengerListScreen(
                onBack = { navController.popBackStack() }
            )
        }
        
        // Navegación Conductor
        composable(MainScreen.DriverHome.route) {
            DriverHomeScreen(
                onNavigateToMap = {
                    navController.navigate(MainScreen.PassengerMap.route)
                },
                onNavigateToEmergency = {
                    navController.navigate(MainScreen.Emergency.route)
                },
                onNavigateToTraffic = {
                    navController.navigate(MainScreen.TrafficAlerts.route)
                },
                onNavigateToProfile = {
                    navController.navigate(MainScreen.Profile.route)
                },
                onLogout = {
                    currentRole = null
                    navController.navigate(MainScreen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(MainScreen.PassengerMap.route) {
            PassengerMapScreen(
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(MainScreen.Emergency.route) {
            EmergencyScreen(
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(MainScreen.TrafficAlerts.route) {
            TrafficAlertsScreen(
                onBack = { navController.popBackStack() }
            )
        }
        
        // Pantallas compartidas
        composable(MainScreen.Ticket.route) { backStackEntry ->
            val ticketId = backStackEntry.arguments?.getString("ticketId") ?: ""
            TicketScreen(
                ticketId = ticketId,
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(MainScreen.Purchase.route) {
            PurchaseScreen(
                onBack = { navController.popBackStack() },
                onPurchaseComplete = { ticketId ->
                    navController.navigate(MainScreen.Ticket.createRoute(ticketId)) {
                        popUpTo(MainScreen.PassengerHome.route)
                    }
                }
            )
        }
        
        composable(MainScreen.Map.route) {
            MapScreen(
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(MainScreen.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    currentRole = null
                    navController.navigate(MainScreen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(MainScreen.History.route) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onTicketClick = { ticketId ->
                    navController.navigate(MainScreen.Ticket.createRoute(ticketId))
                }
            )
        }
    }
}

