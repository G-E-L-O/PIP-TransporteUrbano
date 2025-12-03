# 🚍 PIP Transport - Sistema de Transporte Urbano

Sistema Android para gestión integral de transporte urbano en Perú, con soporte para pasajeros, cobradores y conductores en una sola aplicación.

## ✨ Características Principales

- 🎫 **Compra de boletos** con múltiples métodos de pago (Yape, Plin, Wallet)
- 📱 **Validación múltiple**: QR dinámico, NFC y código offline
- 🗺️ **Mapas en tiempo real** con Google Maps
- 🔄 **Funcionamiento offline** con sincronización automática
- 🚨 **Sistema de emergencias** integrado
- 📊 **Reportes automáticos** y auditoría
- 🇵🇪 **Diseño inspirado en Marca Perú**

## 🚀 Inicio Rápido

### Requisitos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK 34
- Dispositivo Android o emulador (API 26+)

### Instalación

1. **Clonar o abrir el proyecto**
   ```bash
   cd D:\PIP-TransporteUrbano
   ```

2. **Sincronizar Gradle**
   - Abre Android Studio
   - File → Sync Project with Gradle Files
   - Espera a que termine la sincronización

3. **Configurar tokens (Opcional)**
   - Ver `CONFIGURACION.md` para detalles
   - Firebase y Google Maps son opcionales para desarrollo

4. **Ejecutar la app**
   - Conecta un dispositivo o inicia un emulador
   - Click en Run ▶️ o presiona `Shift + F10`
   - Selecciona el módulo `app-pasajero`

## 📱 Uso de la Aplicación

### Roles Disponibles

La aplicación soporta tres roles en una sola app:

1. **Pasajero**
   - Compra boletos
   - Visualiza rutas y mapas
   - Gestiona tickets activos
   - Historial de viajes

2. **Cobrador**
   - Valida boletos (QR/NFC/Offline)
   - Registra pagos manuales
   - Gestiona turnos
   - Lista de pasajeros

3. **Conductor**
   - Control de GPS
   - Mapa de pasajeros esperando
   - Reporte de emergencias
   - Alertas de tráfico

### Login

Al iniciar la app, selecciona tu rol:
- **Pasajero** - Para comprar boletos y viajar
- **Cobrador** - Para validar boletos
- **Conductor** - Para gestionar rutas

> **Nota**: En modo demo, puedes seleccionar cualquier rol sin autenticación real.

## 🏗️ Arquitectura

El proyecto sigue **Clean Architecture** con **MVVM**:

```
app-pasajero/          # Aplicación principal
core-domain/           # Modelos y lógica de negocio
core-data/             # Repositorios e integraciones
core-ui/               # Componentes UI compartidos
core-network/          # Cliente de red (Ktor)
core-security/         # Encriptación y firmas
feature-gps/           # Módulo GPS
feature-ia/            # IA operativa
feature-pagos/         # Integración de pagos
feature-auditoria/     # Auditoría anticorrupción
```

## 🔧 Configuración

### Firebase (Opcional)

1. Crea un proyecto en [Firebase Console](https://console.firebase.google.com)
2. Descarga `google-services.json`
3. Colócalo en `app-pasajero/google-services.json`
4. Sincroniza Gradle

### Google Maps (Opcional)

1. Obtén una API Key en [Google Cloud Console](https://console.cloud.google.com)
2. Agrega en `local.properties`:
   ```
   MAPS_API_KEY=tu_api_key_aqui
   ```
3. Sincroniza Gradle

> **Ver `CONFIGURACION.md` para instrucciones detalladas**

## 🛠️ Tecnologías

- **Kotlin** 2.0.0
- **Jetpack Compose** - UI moderna
- **Material 3** - Diseño actualizado
- **Hilt** - Inyección de dependencias
- **Firebase** - Backend y autenticación
- **Google Maps** - Mapas y ubicación
- **Room** - Base de datos local (planeado)
- **Ktor** - Cliente HTTP (planeado)

## 📝 Validación de Boletos

El sistema soporta tres métodos de validación:

1. **QR Dinámico**
   - Se regenera cada 12 segundos
   - Incluye firma digital RSA
   - Funciona sin internet

2. **NFC**
   - Validación ultra rápida
   - Funciona con pantalla apagada
   - Tokens cifrados AES-256

3. **Código Offline**
   - 6 dígitos
   - 100% offline
   - Para dispositivos sin NFC/cámara

## 🔐 Seguridad

- Encriptación AES-256 para tokens
- Firmas digitales RSA-2048
- Validación GPS inteligente
- Auditoría anticorrupción
- Trazabilidad completa

## 📄 Licencia

Este proyecto es parte del sistema PIP Transport.

## 🤝 Contribución

Para contribuir al proyecto, por favor sigue las guías de desarrollo y mantén el código limpio y documentado.

---

**¿Necesitas ayuda?** Consulta `CONFIGURACION.md` para detalles de configuración.

