package com.pip.transport.core.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo de Hilt para proveer instancias de Firebase
 * Maneja casos donde Firebase no está inicializado
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    
    @Provides
    @Singleton
    fun provideFirebaseAuth(@ApplicationContext context: Context): FirebaseAuth {
        // Asegurar que Firebase esté inicializado antes de obtener FirebaseAuth
        ensureFirebaseInitialized(context)
        
        return try {
            FirebaseAuth.getInstance()
        } catch (e: IllegalStateException) {
            Log.e("FirebaseModule", "Error crítico: Firebase no está inicializado. ${e.message}")
            // Si Firebase no está inicializado, lanzar excepción descriptiva
            throw IllegalStateException(
                "Firebase no está inicializado. Por favor, agrega google-services.json a " +
                "app-pasajero/ o desactiva Firebase temporalmente renombrando el archivo.",
                e
            )
        }
    }
    
    @Provides
    @Singleton
    fun provideFirebaseFirestore(@ApplicationContext context: Context): FirebaseFirestore {
        // Asegurar que Firebase esté inicializado antes de obtener FirebaseFirestore
        ensureFirebaseInitialized(context)
        
        return try {
            FirebaseFirestore.getInstance()
        } catch (e: IllegalStateException) {
            Log.e("FirebaseModule", "Error crítico: Firebase no está inicializado. ${e.message}")
            // Si Firebase no está inicializado, lanzar excepción descriptiva
            throw IllegalStateException(
                "Firebase no está inicializado. Por favor, agrega google-services.json a " +
                "app-pasajero/ o desactiva Firebase temporalmente renombrando el archivo.",
                e
            )
        }
    }
    
    @Provides
    @Singleton
    fun provideFirebaseMessaging(@ApplicationContext context: Context): FirebaseMessaging {
        // Asegurar que Firebase esté inicializado antes de obtener FirebaseMessaging
        ensureFirebaseInitialized(context)
        
        return try {
            FirebaseMessaging.getInstance()
        } catch (e: IllegalStateException) {
            Log.e("FirebaseModule", "Error crítico: Firebase no está inicializado. ${e.message}")
            // Si Firebase no está inicializado, lanzar excepción descriptiva
            throw IllegalStateException(
                "Firebase no está inicializado. Por favor, agrega google-services.json a " +
                "app-pasajero/ o desactiva Firebase temporalmente renombrando el archivo.",
                e
            )
        }
    }
    
    /**
     * Asegura que Firebase esté inicializado. Si no lo está, intenta inicializarlo.
     * Si no puede inicializarse (por ejemplo, no hay google-services.json),
     * lanza una excepción descriptiva.
     */
    private fun ensureFirebaseInitialized(context: Context) {
        try {
            val apps = FirebaseApp.getApps(context)
            if (apps.isEmpty()) {
                Log.w("FirebaseModule", "Firebase no está inicializado. Verificando google-services.json...")
                
                // Verificar si google-services.json existe
                // El archivo debería estar en app-pasajero/google-services.json
                // Pero desde el módulo core-data no podemos acceder directamente
                // Intentaremos inicializar y manejar el error si falla
                
                try {
                    // Intentar inicializar Firebase
                    // Si google-services.json existe, esto funcionará
                    // Si no existe, lanzará una excepción
                    FirebaseApp.initializeApp(context)
                    
                    // Verificar que realmente se inicializó
                    val appsAfter = FirebaseApp.getApps(context)
                    if (appsAfter.isEmpty()) {
                        // Firebase no se pudo inicializar - probablemente no hay google-services.json
                        Log.e("FirebaseModule", "Firebase no se pudo inicializar. Probablemente falta google-services.json")
                        throw IllegalStateException(
                            "Firebase no se pudo inicializar. Por favor, agrega google-services.json " +
                            "a app-pasajero/ o renombra el archivo para desactivar Firebase temporalmente."
                        )
                    }
                    Log.d("FirebaseModule", "Firebase inicializado correctamente en FirebaseModule")
                } catch (e: IllegalStateException) {
                    // Verificar si el error es porque Firebase ya está inicializado o porque no hay google-services.json
                    val appsAfter = FirebaseApp.getApps(context)
                    if (appsAfter.isEmpty()) {
                        // Firebase no se pudo inicializar - probablemente no hay google-services.json
                        // El mensaje de error de Firebase suele ser: "Default FirebaseApp is not initialized"
                        val errorMessage = e.message ?: "Unknown error"
                        if (errorMessage.contains("not initialized") || errorMessage.contains("no default options")) {
                            Log.e("FirebaseModule", "Firebase no se pudo inicializar: ${e.message}")
                            throw IllegalStateException(
                                "Firebase no se pudo inicializar porque no se encontró google-services.json. " +
                                "Por favor, agrega google-services.json a app-pasajero/ o renombra el archivo " +
                                "para desactivar Firebase temporalmente. Error: ${e.message}",
                                e
                            )
                        } else {
                            // Otro tipo de IllegalStateException
                            throw e
                        }
                    } else {
                        // Firebase ya estaba inicializado
                        Log.d("FirebaseModule", "Firebase ya estaba inicializado")
                    }
                } catch (e: Exception) {
                    // Otro error al inicializar Firebase
                    Log.e("FirebaseModule", "Error al inicializar Firebase: ${e.message}", e)
                    throw IllegalStateException(
                        "Error al inicializar Firebase: ${e.message}. " +
                        "Por favor, verifica que google-services.json existe y está correctamente configurado.",
                        e
                    )
                }
            } else {
                Log.d("FirebaseModule", "Firebase ya está inicializado (${apps.size} app(s))")
            }
        } catch (e: IllegalStateException) {
            // Re-lanzar IllegalStateException tal cual (ya tiene el mensaje correcto)
            throw e
        } catch (e: Exception) {
            Log.e("FirebaseModule", "Error al verificar/inicializar Firebase: ${e.message}", e)
            throw IllegalStateException(
                "Error al verificar/inicializar Firebase: ${e.message}",
                e
            )
        }
    }
}

