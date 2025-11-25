# Guía de Instalación - Sistema de Préstamo de Equipos Deportivos

## Requisitos Previos

Antes de ejecutar el proyecto, necesitas instalar:

### 1. Java Development Kit (JDK) 17 o superior

**Windows:**
1. Descargar desde: https://www.oracle.com/java/technologies/downloads/#java17
2. Ejecutar el instalador
3. Verificar instalación:
```bash
java -version
```

**Alternativa (OpenJDK):**
- Descargar desde: https://adoptium.net/

---

### 2. Maven 3.6 o superior

**Windows:**
1. Descargar desde: https://maven.apache.org/download.cgi
2. Descomprimir en `C:\Program Files\Apache\maven`
3. Agregar a PATH:
   - Variables de entorno → Path → Nuevo
   - Agregar: `C:\Program Files\Apache\maven\bin`
4. Verificar instalación:
```bash
mvn -version
```

---

### 3. MongoDB Atlas (Base de Datos en la Nube)

**Crear cuenta gratuita:**

1. Ir a: https://www.mongodb.com/cloud/atlas/register
2. Crear cuenta (gratis)
3. Crear un cluster gratuito (M0)
4. Configurar acceso:
   - Database Access → Add New Database User
   - Usuario: `admin`
   - Password: (guardar para después)
   - Rol: `Atlas admin`
5. Network Access → Add IP Address
   - Opción 1: Allow Access from Anywhere (0.0.0.0/0) - Para desarrollo
   - Opción 2: Tu IP específica - Más seguro
6. Obtener Connection String:
   - Clusters → Connect → Connect your application
   - Copiar el string: `mongodb+srv://admin:<password>@cluster...`

---

## Configuración del Proyecto

### 1. Clonar o Descargar el Proyecto

Si tienes Git:
```bash
git clone <url-del-repositorio>
cd equipos-deportivos
```

Si no tienes Git, descarga el ZIP y descomprímelo.

---

### 2. Configurar MongoDB Atlas

Editar el archivo: `src/main/resources/application.yml`

```yaml
spring:
  data:
    mongodb:
      # Reemplaza con tu connection string
      uri: mongodb+srv://admin:TU_PASSWORD@cluster0.xxxxx.mongodb.net/equipos_deportivos?retryWrites=true&w=majority
      database: equipos_deportivos
```

**Importante:** Reemplaza:
- `admin` con tu usuario de MongoDB
- `TU_PASSWORD` con tu contraseña
- `cluster0.xxxxx` con tu cluster real

---

### 3. Cambiar JWT Secret (Opcional pero Recomendado)

En el mismo archivo `application.yml`:

```yaml
jwt:
  secret: cambia-esta-clave-por-algo-mas-seguro-y-largo
  expiration: 86400000  # 24 horas
```

---

## Compilar y Ejecutar

### Opción 1: Usando Maven (Recomendado)

```bash
# Compilar el proyecto
mvn clean install

# Ejecutar la aplicación
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

---

### Opción 2: Usando IDE (IntelliJ IDEA, Eclipse, VS Code)

**IntelliJ IDEA:**
1. File → Open → Seleccionar carpeta del proyecto
2. Esperar a que Maven descargue dependencias
3. Buscar `EquiposDeportivosApplication.java`
4. Click derecho → Run

**Eclipse:**
1. File → Import → Existing Maven Projects
2. Seleccionar carpeta del proyecto
3. Buscar `EquiposDeportivosApplication.java`
4. Run As → Java Application

**VS Code:**
1. Abrir carpeta del proyecto
2. Instalar extensión: "Extension Pack for Java"
3. Abrir `EquiposDeportivosApplication.java`
4. Click en "Run" arriba del método main

---

## Verificar que Funciona

### 1. Verificar que el servidor está corriendo

Deberías ver en la consola:
```
Started EquiposDeportivosApplication in X.XXX seconds
```

### 2. Probar el endpoint de registro

**Usando curl:**
```bash
curl -X POST http://localhost:8080/api/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"nombre\":\"Test User\",\"email\":\"test@test.com\",\"password\":\"123456\"}"
```

**Usando Postman:**
1. Descargar Postman: https://www.postman.com/downloads/
2. Crear nuevo request:
   - Method: POST
   - URL: `http://localhost:8080/api/auth/register`
   - Body → raw → JSON:
   ```json
   {
     "nombre": "Test User",
     "email": "test@test.com",
     "password": "123456"
   }
   ```
3. Send

**Respuesta esperada:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "id": "65a1b2c3d4e5f6g7h8i9j0k1",
  "nombre": "Test User",
  "email": "test@test.com",
  "rol": "ESTUDIANTE"
}
```

---

## Crear Primer Administrador

Por defecto, todos los usuarios se registran como ESTUDIANTE. Para crear un administrador:

### Opción 1: Desde MongoDB Compass

1. Descargar MongoDB Compass: https://www.mongodb.com/try/download/compass
2. Conectar usando tu connection string
3. Ir a base de datos `equipos_deportivos` → colección `usuarios`
4. Buscar tu usuario
5. Editar el campo `rol` a `"ADMINISTRADOR"`
6. Save

### Opción 2: Desde MongoDB Atlas Web

1. Ir a tu cluster en MongoDB Atlas
2. Collections → equipos_deportivos → usuarios
3. Buscar tu usuario
4. Edit Document
5. Cambiar `"rol": "ESTUDIANTE"` a `"rol": "ADMINISTRADOR"`
6. Update

### Opción 3: Crear directamente en código (temporal)

Modificar `AuthService.java` temporalmente:

```java
// En el método register(), cambiar:
usuario.setRol(RolUsuario.ADMINISTRADOR); // Temporal para crear admin
```

Registrar un usuario, luego volver a cambiar a:
```java
usuario.setRol(RolUsuario.ESTUDIANTE);
```

---

## Probar Todas las Funcionalidades

Ver el archivo `EJEMPLOS_PRUEBA.md` para flujos completos de prueba.

---

## Solución de Problemas Comunes

### Error: "Connection refused" o "Unable to connect to MongoDB"

**Causa:** No se puede conectar a MongoDB Atlas

**Solución:**
1. Verificar que el connection string sea correcto
2. Verificar que la contraseña no tenga caracteres especiales (o estén URL-encoded)
3. Verificar que tu IP esté en la whitelist de MongoDB Atlas
4. Verificar que tengas internet

---

### Error: "JWT secret cannot be null"

**Causa:** Falta configurar el secret en application.yml

**Solución:**
Verificar que `application.yml` tenga:
```yaml
jwt:
  secret: tu-clave-secreta
  expiration: 86400000
```

---

### Error: "Port 8080 is already in use"

**Causa:** Otro proceso está usando el puerto 8080

**Solución 1:** Cambiar el puerto en `application.yml`:
```yaml
server:
  port: 8081
```

**Solución 2:** Matar el proceso que usa el puerto:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

---

### Error: "mvn: command not found"

**Causa:** Maven no está instalado o no está en el PATH

**Solución:**
1. Instalar Maven (ver arriba)
2. Agregar al PATH
3. Reiniciar terminal
4. O usar un IDE que tenga Maven integrado

---

### Error al compilar: "package lombok does not exist"

**Causa:** Lombok no está configurado en el IDE

**Solución IntelliJ:**
1. File → Settings → Plugins
2. Buscar "Lombok"
3. Instalar y reiniciar

**Solución Eclipse:**
1. Descargar lombok.jar
2. Ejecutar: `java -jar lombok.jar`
3. Seleccionar Eclipse y instalar

---

## Herramientas Recomendadas

### Para Probar la API:
- **Postman** (https://www.postman.com/) - Recomendado
- **Insomnia** (https://insomnia.rest/)
- **Thunder Client** (extensión de VS Code)
- **curl** (línea de comandos)

### Para Ver la Base de Datos:
- **MongoDB Compass** (https://www.mongodb.com/products/compass) - Recomendado
- **MongoDB Atlas Web UI** (en el navegador)

### IDEs Recomendados:
- **IntelliJ IDEA Community** (https://www.jetbrains.com/idea/download/) - Recomendado
- **Eclipse** (https://www.eclipse.org/downloads/)
- **VS Code** con Extension Pack for Java

---

## Siguiente Paso

Una vez que el proyecto esté corriendo:

1. Leer `README.md` para entender la API
2. Leer `ARQUITECTURA.md` para entender el diseño
3. Seguir `EJEMPLOS_PRUEBA.md` para probar todas las funcionalidades

---

## Contacto y Soporte

Si tienes problemas:
1. Verificar que todos los requisitos estén instalados
2. Verificar la configuración de MongoDB Atlas
3. Revisar los logs en la consola
4. Buscar el error específico en Google

**El proyecto está completo y funcional.** Si sigues estos pasos, debería funcionar sin problemas. 🚀
