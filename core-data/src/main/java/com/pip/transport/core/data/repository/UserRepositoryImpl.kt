package com.pip.transport.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.pip.transport.core.domain.model.*
import com.pip.transport.core.domain.repository.UserRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación de UserRepository con Firebase Auth y Firestore
 */
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : UserRepository {
    
    // Usuario actual (sincronizado con Firebase Auth)
    private val _currentUser = MutableStateFlow<User?>(null)
    
    // Datos mock
    private val mockUsers = mapOf(
        UserRole.PASSENGER to User(
            id = "user_passenger",
            email = "pasajero@demo.com",
            name = "Juan Pérez",
            phone = "+51987654321",
            role = UserRole.PASSENGER,
            documentNumber = "12345678",
            registrationDate = Instant.now(),
            isActive = true,
            walletBalance = 50.0
        ),
        UserRole.COLLECTOR to User(
            id = "user_collector",
            email = "cobrador@demo.com",
            name = "María García",
            phone = "+51987654322",
            role = UserRole.COLLECTOR,
            documentNumber = "87654321",
            registrationDate = Instant.now(),
            isActive = true,
            walletBalance = 0.0
        ),
        UserRole.DRIVER to User(
            id = "user_driver",
            email = "conductor@demo.com",
            name = "Carlos López",
            phone = "+51987654323",
            role = UserRole.DRIVER,
            documentNumber = "11223344",
            registrationDate = Instant.now(),
            isActive = true,
            walletBalance = 0.0
        )
    )
    
    override fun getCurrentUser(): Flow<User?> {
        return callbackFlow {
            var listener: FirebaseAuth.AuthStateListener? = null
            try {
                listener = FirebaseAuth.AuthStateListener { auth ->
                    try {
                        val firebaseUser = auth.currentUser
                        if (firebaseUser != null) {
                            // Cargar datos del usuario desde Firestore
                            loadUserFromFirestore(firebaseUser.uid) { user ->
                                _currentUser.value = user
                                trySend(user)
                            }
                        } else {
                            _currentUser.value = null
                            trySend(null)
                        }
                    } catch (e: Exception) {
                        // Si Firebase no está configurado, retornar null
                        _currentUser.value = null
                        trySend(null)
                    }
                }
                firebaseAuth.addAuthStateListener(listener)
            } catch (e: Exception) {
                // Si Firebase no está inicializado, retornar null
                _currentUser.value = null
                trySend(null)
            }
            
            // awaitClose debe estar fuera del try-catch para evitar múltiples registros
            awaitClose { 
                try {
                    listener?.let { firebaseAuth.removeAuthStateListener(it) }
                } catch (e: Exception) {
                    // Ignorar errores al remover listener
                }
            }
        }
    }
    
    /**
     * Método helper para establecer usuario según rol (para modo demo)
     * Mantiene compatibilidad con el sistema de login demo
     */
    fun setCurrentUserByRole(role: UserRole) {
        _currentUser.value = mockUsers[role]
    }
    
    /**
     * Iniciar sesión con Firebase Auth
     */
    suspend fun loginWithEmail(email: String, password: String): Result<User> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: return Result.failure(Exception("Usuario no encontrado"))
            
            val user = loadUserFromFirestoreSync(firebaseUser.uid)
                ?: return Result.failure(Exception("Datos de usuario no encontrados"))
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Registrar nuevo usuario
     */
    suspend fun registerUser(
        email: String,
        password: String,
        name: String,
        phone: String,
        documentNumber: String,
        role: UserRole
    ): Result<User> {
        return try {
            // Crear usuario en Firebase Auth
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: return Result.failure(Exception("Error al crear usuario"))
            
            // Crear perfil en Firestore
            val user = User(
                id = firebaseUser.uid,
                email = email,
                name = name,
                phone = phone,
                role = role,
                documentNumber = documentNumber,
                registrationDate = Instant.now(),
                isActive = true,
                walletBalance = 0.0
            )
            
            saveUserToFirestore(user)
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Cerrar sesión
     */
    fun logout() {
        firebaseAuth.signOut()
        _currentUser.value = null
    }
    
    /**
     * Cargar usuario desde Firestore (async)
     */
    private fun loadUserFromFirestore(userId: String, callback: (User?) -> Unit) {
        try {
            firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->
                    try {
                        if (document.exists()) {
                            callback(document.toUser())
                        } else {
                            callback(null)
                        }
                    } catch (e: Exception) {
                        callback(null)
                    }
                }
                .addOnFailureListener {
                    callback(null)
                }
        } catch (e: Exception) {
            // Si Firestore no está disponible, retornar null
            callback(null)
        }
    }
    
    /**
     * Cargar usuario desde Firestore (sync para coroutines)
     */
    private suspend fun loadUserFromFirestoreSync(userId: String): User? {
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .get()
                .await()
            
            if (document.exists()) {
                document.toUser()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Guardar usuario en Firestore
     */
    private suspend fun saveUserToFirestore(user: User) {
        try {
            firestore.collection("users")
                .document(user.id)
                .set(user.toFirestoreMap())
                .await()
        } catch (e: Exception) {
            // Log error
        }
    }
    
    /**
     * Convertir DocumentSnapshot a User
     */
    private fun com.google.firebase.firestore.DocumentSnapshot.toUser(): User {
        return User(
            id = id,
            email = getString("email") ?: "",
            name = getString("name") ?: "",
            phone = getString("phone") ?: "",
            role = UserRole.valueOf(getString("role") ?: "PASSENGER"),
            documentNumber = getString("documentNumber") ?: "",
            registrationDate = try {
                val timestamp = getTimestamp("registrationDate")
                if (timestamp != null) {
                    Instant.ofEpochSecond(timestamp.seconds)
                } else {
                    Instant.now()
                }
            } catch (e: Exception) {
                Instant.now()
            },
            isActive = getBoolean("isActive") ?: true,
            walletBalance = (getDouble("walletBalance") ?: 0.0),
            profileImageUrl = getString("profileImageUrl"),
            deviceToken = getString("deviceToken"),
            biometricEnabled = getBoolean("biometricEnabled") ?: false
        )
    }
    
    /**
     * Convertir User a Map para Firestore
     */
    private fun User.toFirestoreMap(): Map<String, Any> {
        return mapOf(
            "email" to email,
            "name" to name,
            "phone" to phone,
            "role" to role.name,
            "documentNumber" to documentNumber,
            "registrationDate" to com.google.firebase.Timestamp(
                registrationDate.epochSecond,
                (registrationDate.nano / 1_000_000).toInt()
            ),
            "isActive" to isActive,
            "walletBalance" to walletBalance,
            "profileImageUrl" to (profileImageUrl ?: ""),
            "deviceToken" to (deviceToken ?: ""),
            "biometricEnabled" to biometricEnabled
        )
    }
    
    override suspend fun getUserById(userId: String): Result<User> {
        return Result.failure(Exception("Not implemented yet"))
    }
    
    override suspend fun updateUserProfile(user: User): Result<Unit> {
        return Result.failure(Exception("Not implemented yet"))
    }
    
    override suspend fun updateWalletBalance(userId: String, amount: Double): Result<Double> {
        return Result.failure(Exception("Not implemented yet"))
    }
    
    override suspend fun getPassengerData(userId: String): Result<Passenger> {
        val user = mockUsers[UserRole.PASSENGER] ?: return Result.failure(Exception("Usuario no encontrado"))
        val passenger = Passenger(
            user = user,
            preferences = PassengerPreferences(),
            statistics = PassengerStatistics(
                totalTrips = 45,
                totalSpent = 125.50,
                averageTripsPerWeek = 5.2,
                mostUsedRoute = "route1",
                co2Saved = 12.5
            )
        )
        return Result.success(passenger)
    }
    
    override suspend fun updatePassengerPreferences(
        userId: String,
        preferences: Map<String, Any>
    ): Result<Unit> {
        return Result.failure(Exception("Not implemented yet"))
    }
    
    override suspend fun getCollectorData(userId: String): Result<Collector> {
        val user = mockUsers[UserRole.COLLECTOR] ?: return Result.failure(Exception("Usuario no encontrado"))
        val collector = Collector(
            user = user,
            assignedDriverId = null,
            assignedRouteId = "route1",
            currentShiftId = null,
            statistics = CollectorStatistics(
                totalValidations = 0,
                totalCashCollected = 0.0,
                fraudDetections = 0,
                averageValidationsPerShift = 0.0,
                accuracyRate = 100.0
            )
        )
        return Result.success(collector)
    }
    
    override suspend fun assignDriverToCollector(
        collectorId: String,
        driverId: String
    ): Result<Unit> {
        return Result.failure(Exception("Not implemented yet"))
    }
    
    override suspend fun getDriverData(userId: String): Result<Driver> {
        val user = mockUsers[UserRole.DRIVER] ?: return Result.failure(Exception("Usuario no encontrado"))
        val driver = Driver(
            user = user,
            licenseNumber = "LIC123456",
            vehicleId = "VEH001",
            currentRouteId = null,
            currentShiftId = null,
            rating = 4.8,
            statistics = DriverStatistics(
                totalShifts = 120,
                totalDistanceKm = 4500.0,
                totalPassengers = 3600,
                averageRating = 4.8,
                safetyScore = 98.5
            )
        )
        return Result.success(driver)
    }
    
    override suspend fun updateDriverLocation(
        driverId: String,
        latitude: Double,
        longitude: Double
    ): Result<Unit> {
        return Result.failure(Exception("Not implemented yet"))
    }
    
    override suspend fun setBiometricEnabled(userId: String, enabled: Boolean): Result<Unit> {
        return Result.failure(Exception("Not implemented yet"))
    }
}

