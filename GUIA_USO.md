# 📖 Guía de Uso - PIP Transport

Guía completa para usar la aplicación como pasajero, cobrador o conductor.

## 🎯 Inicio de Sesión

Al abrir la app por primera vez, verás la pantalla de login con tres opciones:

### Seleccionar Rol

1. **Pasajero** 👤
   - Para comprar boletos y viajar
   - Acceso a rutas, mapas y compra

2. **Cobrador** 💰
   - Para validar boletos en el bus
   - Gestión de turnos y pagos

3. **Conductor** 🚌
   - Para gestionar la ruta
   - Control GPS y emergencias

> **Nota**: En modo demo, puedes seleccionar cualquier rol sin contraseña.

---

## 👤 Modo Pasajero

### Pantalla Principal

Al iniciar como pasajero, verás:
- **Boleto activo** (si tienes uno)
- **Botón "Comprar Boleto"**
- **Mapa de rutas**
- **Historial de viajes**

### Comprar un Boleto

1. Click en **"Comprar Boleto"**
2. Selecciona la **ruta** (ej: "Ruta A - Centro a Surco")
3. Selecciona **parada de origen**
4. Selecciona **parada de destino**
5. Elige **método de pago**:
   - 💰 Efectivo
   - 📱 Yape
   - 📱 Plin
   - 💳 Wallet (si tienes saldo)
6. Click en **"Comprar"**
7. Se generará tu boleto con QR dinámico

### Ver Boleto Activo

1. En la pantalla principal, verás tu boleto activo
2. Click en el boleto para ver detalles:
   - **QR Code** (se actualiza cada 12 segundos)
   - **Código offline** (6 dígitos)
   - **Estado NFC** (si tu dispositivo lo soporta)
   - **Ruta y paradas**
   - **Fecha y hora**

### Usar el Boleto

Cuando subas al bus:
- **Opción 1**: Muestra el QR al cobrador
- **Opción 2**: Acerca tu teléfono al lector NFC
- **Opción 3**: Di el código de 6 dígitos al cobrador

> **Importante**: El QR cambia cada 12 segundos. No necesitas internet para validarlo.

### Ver Mapa de Rutas

1. Click en el ícono de **mapa** en la barra inferior
2. Verás todas las rutas disponibles
3. Las paradas aparecen como marcadores
4. Las rutas se muestran como líneas

### Historial

1. Click en **"Historial"** en la barra inferior
2. Verás todos tus viajes anteriores
3. Click en un viaje para ver detalles

---

## 💰 Modo Cobrador

### Pantalla Principal

Al iniciar como cobrador, verás:
- **Estado del turno** (Activo/Inactivo)
- **Botón "Iniciar Turno"**
- **Validaciones del día**
- **Dinero recaudado**

### Iniciar Turno

1. Click en **"Iniciar Turno"**
2. Selecciona la **ruta asignada**
3. Selecciona el **bus**
4. Click en **"Confirmar"**
5. El turno queda activo

### Validar Boletos

#### Validar QR

1. Click en **"Validar Boleto"**
2. Selecciona **"Escanear QR"**
3. Apunta la cámara al QR del pasajero
4. El sistema valida automáticamente
5. Verás confirmación si es válido

#### Validar NFC

1. Click en **"Validar Boleto"**
2. Selecciona **"Validar NFC"**
3. Pide al pasajero que acerque su teléfono
4. El sistema valida automáticamente

#### Validar Código Offline

1. Click en **"Validar Boleto"**
2. Selecciona **"Código Offline"**
3. Ingresa el código de 6 dígitos
4. Click en **"Validar"**

### Registrar Pago Manual

Si un pasajero paga en efectivo:

1. Click en **"Pago Manual"**
2. Selecciona la **ruta**
3. Selecciona **origen** y **destino**
4. Ingresa el **monto**
5. Selecciona **método de pago** (Efectivo/Yape/Plin)
6. Click en **"Registrar"**

### Ver Lista de Pasajeros

1. Click en **"Lista de Pasajeros"**
2. Verás todos los pasajeros del turno actual
3. Información mostrada:
   - Nombre
   - Ruta
   - Parada de origen
   - Parada de destino
   - Hora de validación

### Finalizar Turno

1. Click en **"Finalizar Turno"**
2. Revisa el resumen:
   - Total recaudado
   - Número de pasajeros
   - Validaciones realizadas
3. Click en **"Confirmar"**
4. Los datos se sincronizan automáticamente

---

## 🚌 Modo Conductor

### Pantalla Principal

Al iniciar como conductor, verás:
- **Estado del turno** (Activo/Inactivo)
- **Control GPS** (Encendido/Apagado)
- **Ruta actual**
- **Alertas de tráfico**

### Iniciar Turno

1. Click en **"Iniciar Turno"**
2. Selecciona la **ruta**
3. Selecciona el **bus**
4. Click en **"Confirmar"**
5. El turno queda activo

### Control GPS

El GPS se activa automáticamente al iniciar el turno:
- **Encendido**: El sistema rastrea tu ubicación
- **Apagado**: Click en el botón para desactivar

> **Nota**: El GPS se usa para identificar paradas y validar boletos.

### Mapa de Pasajeros

1. Click en **"Mapa de Pasajeros"**
2. Verás un mapa con:
   - **Tu ubicación actual** (punto azul)
   - **Pasajeros esperando** (marcadores rojos)
   - **Paradas de la ruta** (marcadores verdes)
3. Click en un marcador para ver detalles:
   - Número de pasajeros esperando
   - Nombre de la parada
   - Distancia aproximada

### Reportar Emergencia

1. Click en **"Emergencia"**
2. Selecciona el **tipo de emergencia**:
   - 🚨 Accidente
   - 🔧 Avería
   - 🏥 Emergencia médica
   - 🚔 Seguridad
   - 🚧 Tráfico
   - ⚠️ Otro
3. Agrega una **descripción** (opcional)
4. Click en **"Reportar"**
5. El sistema:
   - Obtiene tu ubicación GPS
   - Notifica a la empresa
   - Notifica a autoridades
   - Alerta a otros buses

### Alertas de Tráfico

1. Click en **"Alertas"**
2. Verás notificaciones sobre:
   - Accidentes en la ruta
   - Congestiones
   - Cierres de calles
   - Eventos especiales

### Finalizar Turno

1. Click en **"Finalizar Turno"**
2. Revisa el resumen:
   - Distancia recorrida
   - Tiempo del turno
   - Pasajeros transportados
3. Click en **"Confirmar"**

---

## 🔄 Funcionamiento Offline

La app funciona sin internet:

### Pasajero
- ✅ Ver boletos activos
- ✅ Generar QR (se actualiza automáticamente)
- ✅ Mostrar código offline
- ❌ Comprar nuevos boletos (requiere internet)

### Cobrador
- ✅ Validar boletos (QR/NFC/Offline)
- ✅ Registrar pagos manuales
- ✅ Ver lista de pasajeros
- ✅ Los datos se sincronizan cuando hay internet

### Conductor
- ✅ Control GPS
- ✅ Ver mapa (si está en caché)
- ✅ Reportar emergencias (se envía cuando hay internet)
- ❌ Ver pasajeros en tiempo real (requiere internet)

---

## ❓ Preguntas Frecuentes

### ¿El QR siempre funciona sin internet?
Sí, el QR se genera localmente y se actualiza cada 12 segundos automáticamente.

### ¿Puedo usar la app sin Firebase?
Sí, la app funciona en modo demo sin Firebase. Los datos son temporales.

### ¿Necesito Google Maps para usar la app?
No, pero sin Google Maps no verás los mapas. La app funciona sin ellos.

### ¿Cómo cambio de rol?
Cierra sesión y vuelve a iniciar. Selecciona el rol que necesites.

### ¿Los datos se guardan?
Solo si Firebase está configurado. En modo demo, los datos son temporales.

---

**¿Necesitas ayuda?** Revisa `CONFIGURACION.md` para problemas técnicos.

