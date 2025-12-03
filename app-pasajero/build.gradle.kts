plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    // secrets-gradle-plugin removido - manejamos BuildConfig manualmente para valores opcionales
    
    // Firebase plugins - aplicados condicionalmente si existe google-services.json
    // Según instrucciones oficiales de Firebase, el plugin debe estar en el bloque plugins
    // pero lo aplicamos condicionalmente para mantener Firebase opcional
}

// Aplicar plugins de Firebase solo si existe google-services.json
val googleServicesFile = file("google-services.json")
if (googleServicesFile.exists()) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
    // firebase-perf plugin puede causar problemas si firebase-perf-ktx no está disponible
    // Descomenta cuando necesites Performance Monitoring
    // apply(plugin = "com.google.firebase.firebase-perf")
}

// Leer valores de local.properties (opcional)
// Usar try-catch para evitar crashes si hay problemas leyendo el archivo
val mapsApiKey = try {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        val lines = localPropertiesFile.readLines()
        lines.find { it.startsWith("MAPS_API_KEY=") }
            ?.substringAfter("=", "")
            ?.trim()
            ?: ""
    } else {
        ""
    }
} catch (e: Exception) {
    "" // Si hay error, usar string vacío
}

val firebaseAppCheckToken = try {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        val lines = localPropertiesFile.readLines()
        lines.find { it.startsWith("FIREBASE_APPCHECK_DEBUG_TOKEN=") }
            ?.substringAfter("=", "")
            ?.trim()
            ?: ""
    } else {
        ""
    }
} catch (e: Exception) {
    "" // Si hay error, usar string vacío
}

android {
    namespace = "com.pip.transport.pasajero"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.pip.transport.pasajero"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        vectorDrawables {
            useSupportLibrary = true
        }
        
        // Valores para BuildConfig (con valores por defecto si están vacíos)
        buildConfigField("String", "MAPS_API_KEY", "\"$mapsApiKey\"")
        buildConfigField("String", "FIREBASE_APPCHECK_DEBUG_TOKEN", "\"$firebaseAppCheckToken\"")
        
        // Recursos para usar en AndroidManifest (valores opcionales)
        resValue("string", "maps_api_key", mapsApiKey)
        resValue("string", "firebase_appcheck_debug_token", firebaseAppCheckToken)
    }

    signingConfigs {
        create("release") {
            storeFile = file("../keystore/pip-release.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "pip_transport_2025"
            keyAlias = System.getenv("KEY_ALIAS") ?: "pip_key"
            keyPassword = System.getenv("KEY_PASSWORD") ?: "pip_key_2025"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            // Comentado para evitar conflicto con google-services.json
            // El google-services.json debe tener el package name exacto: com.pip.transport.pasajero
            // Si necesitas el suffix, agrega también "com.pip.transport.pasajero.debug" en Firebase Console
            // applicationIdSuffix = ".debug"
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Módulos del proyecto
    implementation(project(":core-domain"))
    implementation(project(":core-data"))
    implementation(project(":core-network"))
    implementation(project(":core-security"))
    implementation(project(":core-ui"))
    implementation(project(":feature-validacion"))
    implementation(project(":feature-gps"))
    implementation(project(":feature-ia"))
    implementation(project(":feature-pagos"))
    implementation(project(":feature-auditoria"))
    
    // Kotlin
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.0")
    
    // Compose
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3:1.2.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
    
    // Hilt
    implementation("com.google.dagger:hilt-android:2.50")
    ksp("com.google.dagger:hilt-android-compiler:2.50")
    
    // Firebase
    // Import the Firebase BoM (Bill of Materials)
    // Si usas la BoM de Firebase para Android, tu app siempre utilizará versiones compatibles
    // Usando versión estable verificada (33.7.0 es una versión estable conocida)
    // Si esta versión no funciona, prueba con: 33.6.0, 33.5.0, o 33.4.0
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    
    // TODO: Add the dependencies for Firebase products you want to use
    // When using the BoM, don't specify versions in Firebase dependencies
    // https://firebase.google.com/docs/android/setup#available-libraries
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")
    implementation("com.google.firebase:firebase-crashlytics-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")
    // firebase-perf-ktx puede no estar disponible en todas las versiones del BoM
    // Si necesitas Performance Monitoring, verifica la versión correcta
    // implementation("com.google.firebase:firebase-perf-ktx")
    // firebase-config-ktx puede no estar disponible en todas las versiones del BoM
    // Si necesitas Remote Config, descomenta la siguiente línea después de sincronizar
    // implementation("com.google.firebase:firebase-config-ktx")
    // firebase-appcheck-playintegrity puede requerir configuración adicional
    // Comentado temporalmente si causa problemas de resolución
    // implementation("com.google.firebase:firebase-appcheck-playintegrity")
    
    // Google Maps
    implementation("com.google.maps.android:maps-compose:4.3.0")
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.1.0")
    
    // ML Kit & TensorFlow
    implementation("com.google.mlkit:barcode-scanning:17.2.0")
    implementation("org.tensorflow:tensorflow-lite:2.14.0")
    implementation("org.tensorflow:tensorflow-lite-support:0.4.4")
    
    // QR Code Generation
    implementation("com.google.zxing:core:3.5.2")
    implementation("com.google.zxing:android-integration:3.3.0")
    
    // NFC
    // (APIs estándar de Android)
    
    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    
    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    implementation("androidx.hilt:hilt-work:1.1.0")
    ksp("androidx.hilt:hilt-compiler:1.1.0")
    
    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    
    // Coil (imágenes)
    implementation("io.coil-kt:coil-compose:2.5.0")
    
    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
    testImplementation("io.mockk:mockk:1.13.9")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.02.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
