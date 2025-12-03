package com.pip.transport.pasajero

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
// PlayIntegrityAppCheckProviderFactory está comentado porque la dependencia firebase-appcheck-playintegrity
// está comentada para evitar errores de resolución. Descomenta si necesitas App Check.
// import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PasajeroApplication : Application(), Configuration.Provider {
    
    @Inject
    lateinit var workerFactory: HiltWorkerFactory
    
    override fun onCreate() {
        // CRÍTICO: Inicializar Firebase ANTES de super.onCreate()
        // Esto es necesario porque super.onCreate() dispara la inyección de dependencias de Hilt,
        // y FirebaseModule necesita Firebase inicializado para crear FirebaseAuth y FirebaseFirestore
        initializeFirebaseIfNeeded()
        
        super.onCreate()
        
        // Firebase App Check (opcional) - se puede inicializar después de super.onCreate()
        // Comentado porque firebase-appcheck-playintegrity está comentado
        // Para habilitarlo, descomenta la dependencia en build.gradle.kts y el import arriba
        /*
        try {
            val firebaseAppCheck = FirebaseAppCheck.getInstance()
            firebaseAppCheck.installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        } catch (e: Exception) {
            android.util.Log.w("PasajeroApplication", "Firebase App Check no disponible: ${e.message}")
        }
        */
    }
    
    /**
     * Inicializa Firebase si no está ya inicializado.
     * Debe llamarse ANTES de super.onCreate() para evitar que Hilt intente crear
     * dependencias de Firebase antes de que Firebase esté inicializado.
     */
    private fun initializeFirebaseIfNeeded() {
        try {
            // Verificar si Firebase ya está inicializado
            val apps = FirebaseApp.getApps(this)
            if (apps.isEmpty()) {
                // Intentar inicializar Firebase
                // Si google-services.json existe y está bien configurado, esto funcionará
                try {
                    FirebaseApp.initializeApp(this)
                    android.util.Log.d("PasajeroApplication", "Firebase inicializado correctamente")
                } catch (e: IllegalStateException) {
                    // Firebase ya está inicializado o hay un problema de configuración
                    val appsAfter = FirebaseApp.getApps(this)
                    if (appsAfter.isEmpty()) {
                        android.util.Log.e("PasajeroApplication", "Firebase no se pudo inicializar: ${e.message}")
                        // No lanzar excepción aquí - dejar que FirebaseModule maneje el error
                    } else {
                        android.util.Log.d("PasajeroApplication", "Firebase ya estaba inicializado")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PasajeroApplication", "Error al inicializar Firebase: ${e.message}", e)
                    // No lanzar excepción aquí - dejar que FirebaseModule maneje el error
                }
            } else {
                android.util.Log.d("PasajeroApplication", "Firebase ya estaba inicializado (${apps.size} app(s))")
            }
        } catch (e: Exception) {
            android.util.Log.e("PasajeroApplication", "Error al verificar/inicializar Firebase: ${e.message}", e)
            // No lanzar excepción aquí - dejar que FirebaseModule maneje el error
        }
    }
    
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
}
