# Ejemplos de Prueba - Flujo Completo

Este documento muestra un flujo completo de prueba de las 8 HU implementadas.

## Configuración Inicial

1. Asegúrate de tener MongoDB Atlas configurado
2. Ejecuta la aplicación: `mvn spring-boot:run`
3. Usa Postman, Insomnia o curl para probar

---

## Flujo 1: Estudiante Completo

### Paso 1: Registro de Estudiante (HU001)

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "María García",
    "email": "maria@universidad.edu",
    "password": "password123"
  }'
```

**Guarda el token que recibes en la respuesta**

### Paso 2: Consultar Equipos Disponibles (HU005)

```bash
curl -X GET http://localhost:8080/api/equipos/disponibles \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

### Paso 3: Crear Reserva (HU006)

```bash
curl -X POST http://localhost:8080/api/reservas \
  -H "Authorization: Bearer TU_TOKEN_AQUI" \
  -H "Content-Type: application/json" \
  -d '{
    "fechaInicioPrestamo": "2024-12-05T10:00:00",
    "fechaFinPrestamo": "2024-12-05T16:00:00",
    "items": [
      {
        "equipoId": "ID_DEL_EQUIPO",
        "cantidad": 2
      }
    ]
  }'
```

**Guarda el ID de la reserva**

### Paso 4: Ver Mis Reservas

```bash
curl -X GET http://localhost:8080/api/reservas/mis-reservas \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

### Paso 5: Cancelar Reserva (HU009)

```bash
curl -X DELETE http://localhost:8080/api/reservas/ID_RESERVA \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

---

## Flujo 2: Administrador

### Paso 1: Crear Usuario Administrador Manualmente

Primero, registra un usuario normal y luego actualiza su rol directamente en MongoDB:

```javascript
// En MongoDB Compass o Shell
db.usuarios.updateOne(
  { email: "admin@universidad.edu" },
  { $set: { rol: "ADMINISTRADOR" } }
)
```

O crea uno desde código:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Admin Principal",
    "email": "admin@universidad.edu",
    "password": "admin123"
  }'
```

Luego actualiza en MongoDB.

### Paso 2: Login como Admin (HU001)

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@universidad.edu",
    "password": "admin123"
  }'
```

### Paso 3: Crear Equipos (HU004)

```bash
# Balones de Fútbol
curl -X POST http://localhost:8080/api/equipos \
  -H "Authorization: Bearer TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Balón de Fútbol",
    "descripcion": "Balón profesional talla 5",
    "categoria": "Balones",
    "codigoInventario": "BAL-001",
    "cantidadTotal": 10,
    "ubicacion": "Bodega A"
  }'

# Raquetas de Tenis
curl -X POST http://localhost:8080/api/equipos \
  -H "Authorization: Bearer TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Raqueta de Tenis",
    "descripcion": "Raqueta profesional Wilson",
    "categoria": "Raquetas",
    "codigoInventario": "RAQ-001",
    "cantidadTotal": 5,
    "ubicacion": "Bodega B"
  }'

# Conos de Entrenamiento
curl -X POST http://localhost:8080/api/equipos \
  -H "Authorization: Bearer TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Conos de Entrenamiento",
    "descripcion": "Set de 20 conos",
    "categoria": "Accesorios",
    "codigoInventario": "CON-001",
    "cantidadTotal": 3,
    "ubicacion": "Bodega A"
  }'
```

### Paso 4: Listar Todos los Usuarios (HU002)

```bash
curl -X GET http://localhost:8080/api/usuarios \
  -H "Authorization: Bearer TOKEN_ADMIN"
```

### Paso 5: Actualizar Usuario a Encargado (HU002)

```bash
curl -X PUT http://localhost:8080/api/usuarios/ID_USUARIO \
  -H "Authorization: Bearer TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{
    "rol": "ENCARGADO"
  }'
```

---

## Flujo 3: Encargado

### Paso 1: Login como Encargado (HU001)

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "encargado@universidad.edu",
    "password": "password123"
  }'
```

### Paso 2: Ver Reservas Pendientes

```bash
curl -X GET http://localhost:8080/api/reservas \
  -H "Authorization: Bearer TOKEN_ENCARGADO"
```

### Paso 3: Registrar Préstamo desde Reserva (HU007)

```bash
curl -X POST http://localhost:8080/api/prestamos \
  -H "Authorization: Bearer TOKEN_ENCARGADO" \
  -H "Content-Type: application/json" \
  -d '{
    "usuarioId": "ID_ESTUDIANTE",
    "reservaId": "ID_RESERVA",
    "fechaDevolucionEsperada": "2024-12-05T16:00:00",
    "items": [
      {
        "equipoId": "ID_EQUIPO",
        "cantidad": 2,
        "estadoAlPrestar": "Bueno"
      }
    ],
    "observaciones": "Préstamo para clase de educación física"
  }'
```

### Paso 4: Registrar Préstamo Directo (sin reserva) (HU007)

```bash
curl -X POST http://localhost:8080/api/prestamos \
  -H "Authorization: Bearer TOKEN_ENCARGADO" \
  -H "Content-Type: application/json" \
  -d '{
    "usuarioId": "ID_ESTUDIANTE",
    "fechaDevolucionEsperada": "2024-12-05T18:00:00",
    "items": [
      {
        "equipoId": "ID_EQUIPO_BALON",
        "cantidad": 1,
        "estadoAlPrestar": "Bueno"
      }
    ],
    "observaciones": "Préstamo directo para entrenamiento"
  }'
```

### Paso 5: Ver Préstamos Activos

```bash
curl -X GET http://localhost:8080/api/prestamos/activos \
  -H "Authorization: Bearer TOKEN_ENCARGADO"
```

### Paso 6: Registrar Devolución (HU008)

```bash
curl -X POST http://localhost:8080/api/prestamos/ID_PRESTAMO/devolucion \
  -H "Authorization: Bearer TOKEN_ENCARGADO" \
  -H "Content-Type: application/json" \
  -d '{
    "observaciones": "Devolución completa, todo en buen estado",
    "items": [
      {
        "equipoId": "ID_EQUIPO",
        "estadoAlDevolver": "Bueno"
      }
    ]
  }'
```

### Paso 7: Registrar Devolución con Daño

```bash
curl -X POST http://localhost:8080/api/prestamos/ID_PRESTAMO/devolucion \
  -H "Authorization: Bearer TOKEN_ENCARGADO" \
  -H "Content-Type: application/json" \
  -d '{
    "observaciones": "Balón con pinchazo",
    "items": [
      {
        "equipoId": "ID_EQUIPO",
        "estadoAlDevolver": "Dañado"
      }
    ]
  }'
```

---

## Flujo 4: Verificación de Validaciones

### Intento 1: Reservar sin disponibilidad

```bash
# Primero, presta todos los equipos disponibles
# Luego intenta reservar más

curl -X POST http://localhost:8080/api/reservas \
  -H "Authorization: Bearer TOKEN_ESTUDIANTE" \
  -H "Content-Type: application/json" \
  -d '{
    "fechaInicioPrestamo": "2024-12-05T10:00:00",
    "fechaFinPrestamo": "2024-12-05T16:00:00",
    "items": [
      {
        "equipoId": "ID_EQUIPO",
        "cantidad": 999
      }
    ]
  }'
```

**Esperado:** Error "No hay suficiente disponibilidad"

### Intento 2: Cancelar reserva ya convertida

```bash
# Primero convierte una reserva en préstamo
# Luego intenta cancelarla

curl -X DELETE http://localhost:8080/api/reservas/ID_RESERVA_CONVERTIDA \
  -H "Authorization: Bearer TOKEN_ESTUDIANTE"
```

**Esperado:** Error "Solo se pueden cancelar reservas pendientes"

### Intento 3: Fecha en el pasado

```bash
curl -X POST http://localhost:8080/api/reservas \
  -H "Authorization: Bearer TOKEN_ESTUDIANTE" \
  -H "Content-Type: application/json" \
  -d '{
    "fechaInicioPrestamo": "2020-01-01T10:00:00",
    "fechaFinPrestamo": "2020-01-01T16:00:00",
    "items": [
      {
        "equipoId": "ID_EQUIPO",
        "cantidad": 1
      }
    ]
  }'
```

**Esperado:** Error "La fecha de inicio no puede ser en el pasado"

---

## Flujo 5: Historial de Usuario

### Ver mi historial de préstamos

```bash
curl -X GET http://localhost:8080/api/prestamos/mis-prestamos \
  -H "Authorization: Bearer TOKEN_ESTUDIANTE"
```

### Ver mis reservas

```bash
curl -X GET http://localhost:8080/api/reservas/mis-reservas \
  -H "Authorization: Bearer TOKEN_ESTUDIANTE"
```

---

## Script de Inicialización Completo

Puedes usar este script bash para inicializar datos de prueba:

```bash
#!/bin/bash

BASE_URL="http://localhost:8080/api"

# 1. Registrar Admin
echo "Registrando admin..."
ADMIN_RESPONSE=$(curl -s -X POST $BASE_URL/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Admin Principal",
    "email": "admin@universidad.edu",
    "password": "admin123"
  }')

ADMIN_TOKEN=$(echo $ADMIN_RESPONSE | jq -r '.token')
echo "Admin token: $ADMIN_TOKEN"

# 2. Crear equipos
echo "Creando equipos..."
curl -s -X POST $BASE_URL/equipos \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Balón de Fútbol",
    "descripcion": "Balón profesional talla 5",
    "categoria": "Balones",
    "codigoInventario": "BAL-001",
    "cantidadTotal": 10,
    "ubicacion": "Bodega A"
  }'

# 3. Registrar estudiante
echo "Registrando estudiante..."
STUDENT_RESPONSE=$(curl -s -X POST $BASE_URL/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "María García",
    "email": "maria@universidad.edu",
    "password": "password123"
  }')

STUDENT_TOKEN=$(echo $STUDENT_RESPONSE | jq -r '.token')
echo "Student token: $STUDENT_TOKEN"

echo "Inicialización completa!"
```

---

## Notas Importantes

1. **Tokens JWT**: Expiran en 24 horas. Si un token expira, haz login nuevamente.

2. **IDs de MongoDB**: Son ObjectIds generados automáticamente. Cópialos de las respuestas.

3. **Fechas**: Usa formato ISO 8601: `YYYY-MM-DDTHH:mm:ss`

4. **Roles**: 
   - Estudiantes se crean por defecto al registrarse
   - Encargados y Admins deben ser promovidos manualmente

5. **Disponibilidad**: Se actualiza automáticamente al crear préstamos y devoluciones.

---

## Troubleshooting

### Error: "Credenciales inválidas"
- Verifica email y password
- Asegúrate de que el usuario esté activo

### Error: "No hay suficiente disponibilidad"
- Verifica la cantidad disponible del equipo
- Revisa préstamos activos

### Error: "Usuario sancionado"
- Actualiza el campo `sancionado` a `false` en MongoDB

### Error: 401 Unauthorized
- Token expirado o inválido
- Haz login nuevamente

### Error: 403 Forbidden
- No tienes permisos para esa operación
- Verifica tu rol de usuario
