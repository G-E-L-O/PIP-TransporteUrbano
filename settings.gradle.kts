pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "PIP-TransporteUrbano"

// Módulos de aplicación
include(":app-pasajero")
include(":app-cobrador")
include(":app-conductor")

// Módulos de features
include(":feature-gps")
include(":feature-ia")
include(":feature-pagos")
include(":feature-auditoria")
include(":feature-validacion")

// Módulos core
include(":core-domain")
include(":core-data")
include(":core-network")
include(":core-security")
include(":core-ui")
