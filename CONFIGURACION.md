# ⚙️ Configuración del Proyecto

Guía completa para configurar Firebase, Google Maps y otros servicios opcionales.

## 📋 Tabla de Contenidos

1. [Configuración Básica](#configuración-básica)
2. [Firebase (Opcional)](#firebase-opcional)
3. [Google Maps (Opcional)](#google-maps-opcional)
4. [Modo de Desarrollo](#modo-de-desarrollo)

---

## 🔧 Configuración Básica

### Requisitos Mínimos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK 34
- Gradle 8.5+

### Primera Configuración

1. **Abrir el proyecto**
   ```
   File → Open → Selecciona D:\PIP-TransporteUrbano
   ```

2. **Sincronizar Gradle**
   ```
   File → Sync Project with Gradle Files
   ```
   Espera a que termine (puede tardar varios minutos la primera vez)

3. **Verificar compilación**
   ```
   Build → Make Project (Ctrl+F9)
   ```

> **✅ La app funciona sin Firebase ni Google Maps para desarrollo básico**

---

## 🔥 Firebase (Opcional)

Firebase se usa para:
- Autenticación de usuarios
- Base de datos (Firestore)
- Notificaciones push (FCM)
- Analytics y Crashlytics

### Pasos para Configurar

1. **Crear proyecto Firebase**
   - Ve a [Firebase Console](https://console.firebase.google.com)
   - Click en "Agregar proyecto"
   - Sigue los pasos del asistente

2. **Agregar app Android**
   - En el dashboard de Firebase, click en el ícono de Android
   - **Package name**: `com.pip.transport.pasajero`
   - **App nickname**: PIP Transport (opcional)
   - Click en "Registrar app"

3. **Descargar google-services.json**
   - Descarga el archivo `google-services.json`
   - **Colócalo en**: `app-pasajero/google-services.json`
   - ⚠️ **IMPORTANTE**: Debe estar en la carpeta `app-pasajero/`, no en la raíz

4. **Habilitar servicios**
   - **Authentication**: Activa Email/Password
   - **Firestore Database**: Crea una base de datos en modo prueba
   - **Cloud Messaging**: Se activa automáticamente

5. **Sincronizar Gradle**
   ```
   File → Sync Project with Gradle Files
   ```

### Verificar Configuración

Si Firebase está configurado correctamente:
- La app se ejecuta sin errores
- Puedes hacer login con email/password
- Los datos se guardan en Firestore

Si no está configurado:
- La app funciona en modo demo
- Los datos son mock/temporales
- No hay autenticación real

---

## 🗺️ Google Maps (Opcional)

Google Maps se usa para:
- Mostrar rutas y paradas
- Mapa de pasajeros esperando
- Navegación GPS

### Pasos para Configurar

1. **Crear proyecto en Google Cloud**
   - Ve a [Google Cloud Console](https://console.cloud.google.com)
   - Crea un nuevo proyecto o selecciona uno existente

2. **Habilitar APIs**
   - Ve a "APIs y servicios" → "Biblioteca"
   - Busca y habilita:
     - **Maps SDK for Android**
     - **Places API** (opcional)

3. **Crear API Key**
   - Ve a "APIs y servicios" → "Credenciales"
   - Click en "Crear credenciales" → "Clave de API"
   - Copia la API Key generada

4. **Configurar API Key en el proyecto**
   - Abre `local.properties` en la raíz del proyecto
   - Agrega:
     ```
     MAPS_API_KEY=tu_api_key_aqui
     ```
   - Reemplaza `tu_api_key_aqui` con tu API Key real

5. **Restringir API Key (Recomendado para producción)**
   - En Google Cloud Console, edita tu API Key
   - En "Restricciones de aplicación":
     - Selecciona "Aplicaciones Android"
     - Agrega el package name: `com.pip.transport.pasajero`
     - Agrega el SHA-1 de tu certificado (ver abajo)

6. **Obtener SHA-1 Certificate Fingerprint**
   
   **Método 1: Android Studio**
   - Abre el panel "Gradle" (lateral derecho)
   - Navega: `app-pasajero` → `Tasks` → `android` → `signingReport`
   - Doble click en `signingReport`
   - Copia el SHA-1 que aparece en la consola

   **Método 2: Terminal**
   ```bash
   cd D:\PIP-TransporteUrbano
   .\gradlew signingReport
   ```
   Busca el SHA-1 en la salida

7. **Sincronizar Gradle**
   ```
   File → Sync Project with Gradle Files
   ```

### Verificar Configuración

Si Google Maps está configurado:
- Los mapas se muestran correctamente
- Las rutas y paradas aparecen en el mapa
- No hay errores en Logcat relacionados con Maps

Si no está configurado:
- Los mapas aparecen en blanco
- Verás errores en Logcat sobre API Key
- La app sigue funcionando, pero sin mapas

---

## 🧪 Modo de Desarrollo

### Sin Firebase ni Google Maps

La app funciona completamente sin estos servicios:
- ✅ Login en modo demo
- ✅ Compra de boletos (datos mock)
- ✅ Validación de boletos (local)
- ✅ Navegación entre pantallas
- ❌ Mapas (aparecen en blanco)
- ❌ Datos persistentes (solo en memoria)

### Con Firebase (sin Google Maps)

- ✅ Autenticación real
- ✅ Datos persistentes en Firestore
- ✅ Notificaciones push
- ❌ Mapas (aparecen en blanco)

### Con Google Maps (sin Firebase)

- ✅ Mapas funcionando
- ✅ Rutas y paradas visibles
- ❌ Autenticación (solo modo demo)
- ❌ Datos persistentes (solo en memoria)

### Con Ambos (Configuración Completa)

- ✅ Todo funciona completamente
- ✅ Autenticación real
- ✅ Datos persistentes
- ✅ Mapas funcionando
- ✅ Notificaciones push

---

## 🔍 Solución de Problemas

### Error: "Default FirebaseApp failed to initialize"
- **Causa**: Falta `google-services.json` o está mal ubicado
- **Solución**: Coloca `google-services.json` en `app-pasajero/`

### Error: "API key not valid"
- **Causa**: API Key incorrecta o no configurada
- **Solución**: Verifica `local.properties` y que `MAPS_API_KEY` esté correcto

### Mapas en blanco
- **Causa**: API Key no configurada o incorrecta
- **Solución**: Verifica la configuración de Google Maps arriba

### App se cierra al iniciar
- **Causa**: Error en inicialización de Firebase
- **Solución**: 
  1. Verifica que `google-services.json` existe
  2. Si no quieres usar Firebase, renombra temporalmente `google-services.json` a `google-services.json.bak`
  3. Sincroniza Gradle

---

## 📝 Archivos de Configuración

### `local.properties`
```properties
# Ubicación: raíz del proyecto
MAPS_API_KEY=tu_api_key_aqui
FIREBASE_APPCHECK_DEBUG_TOKEN=opcional
```

### `app-pasajero/google-services.json`
- Descargado de Firebase Console
- Debe estar en `app-pasajero/`, no en la raíz

---

## ✅ Checklist de Configuración

- [ ] Proyecto abre en Android Studio
- [ ] Gradle sincroniza sin errores
- [ ] App compila y ejecuta
- [ ] (Opcional) Firebase configurado
- [ ] (Opcional) Google Maps configurado
- [ ] (Opcional) SHA-1 agregado a restricciones de API Key

---

**¿Necesitas más ayuda?** Revisa los logs en Logcat para errores específicos.

