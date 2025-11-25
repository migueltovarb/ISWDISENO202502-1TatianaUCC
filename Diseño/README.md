# Sistema de Préstamo de Equipos Deportivos - Backend

Backend REST API para sistema de préstamos de equipos deportivos desarrollado con Spring Boot y MongoDB.

## 🚀 Tecnologías

- **Java 17**
- **Spring Boot 3.2** (Web, Security, Data MongoDB)
- **MongoDB Atlas** - Base de datos
- **JWT** - Autenticación y autorización
- **Swagger/OpenAPI 3** - Documentación de API
- **Maven** - Gestión de dependencias

## 📋 Funcionalidades

- ✅ Autenticación con JWT y roles (Estudiante, Encargado, Administrador)
- ✅ Gestión de usuarios con correos institucionales
- ✅ CRUD de equipos deportivos con control de disponibilidad
- ✅ Sistema de reservas anticipadas
- ✅ Gestión de préstamos y devoluciones
- ✅ Sistema de sanciones automáticas por retrasos
- ✅ Notificaciones y reportes
- ✅ Documentación completa con Swagger

## 🛠️ Instalación y Ejecución

### Prerrequisitos
- Java 17+
- Maven 3.6+
- Conexión a internet (para MongoDB Atlas)

### Pasos
1. **Clonar el repositorio**
   ```bash
   git clone <repository-url>
   cd equipos-deportivos-backend
   ```

2. **Configurar base de datos**
   - El proyecto está configurado para MongoDB Atlas
   - Actualizar credenciales en `src/main/resources/application.yml` si es necesario

3. **Compilar y ejecutar**
   ```bash
   mvn clean compile
   mvn spring-boot:run
   ```

4. **Verificar funcionamiento**
   - API: http://localhost:8080/api
   - Health: http://localhost:8080/api/actuator/health
   - Swagger UI: http://localhost:8080/api/swagger-ui.html

## 📚 Documentación

- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **Documentación técnica**: Ver carpeta `docs/`
- **Arquitectura**: `docs/ARQUITECTURA.md`
- **Guía de inicio**: `docs/INICIO_RAPIDO.md`

## 🔗 Endpoints Principales

| Módulo | Endpoint | Descripción |
|--------|----------|-------------|
| Auth | `POST /api/auth/register` | Registro de usuarios |
| Auth | `POST /api/auth/login` | Inicio de sesión |
| Equipos | `GET /api/equipos/disponibles` | Consultar equipos disponibles |
| Equipos | `POST /api/equipos` | Crear equipo (Admin) |
| Reservas | `POST /api/reservas` | Crear reserva |
| Préstamos | `POST /api/prestamos` | Registrar préstamo (Encargado) |
| Devoluciones | `POST /api/devoluciones` | Registrar devolución |

## 🏗️ Arquitectura

```
src/main/java/com/prestamos/equipos/
├── config/          # Configuraciones (CORS, Security, Swagger)
├── controller/      # Controladores REST
├── dto/             # Data Transfer Objects
├── exception/       # Manejo de excepciones
├── model/           # Entidades y enums
├── repository/      # Repositorios MongoDB
├── security/        # Configuración JWT y Security
└── service/         # Lógica de negocio
```

## 👥 Roles y Permisos

- **Estudiante**: Consultar equipos, crear/cancelar reservas, ver historial
- **Encargado**: Todo lo anterior + registrar préstamos/devoluciones
- **Administrador**: Acceso completo + gestión de usuarios y equipos

## 🔧 Configuración

### Variables de Entorno
- `MONGODB_URI`: URI de conexión a MongoDB
- `JWT_SECRET`: Clave secreta para JWT
- `MAIL_USERNAME`: Usuario para notificaciones por email
- `MAIL_PASSWORD`: Contraseña para notificaciones por email

### Perfiles
- `default`: Producción con MongoDB Atlas
- `test`: Pruebas con configuración local

## 📄 Licencia

Proyecto académico - Universidad [Nombre de la Universidad]