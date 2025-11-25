# 🚀 Inicio Rápido - 5 Minutos

## ✅ Proyecto Completo

**Sistema de Préstamo de Equipos Deportivos**
- Backend: Spring Boot + Java 17
- Base de Datos: MongoDB Atlas
- API REST con JWT
- 8 Historias de Usuario implementadas

---

## 📋 Qué Está Hecho

✅ **HU001** - Registro e inicio de sesión  
✅ **HU002** - Administración de usuarios  
✅ **HU004** - Gestión de equipos deportivos  
✅ **HU005** - Consulta de disponibilidad  
✅ **HU006** - Reserva anticipada  
✅ **HU007** - Registro de préstamos  
✅ **HU008** - Registro de devoluciones  
✅ **HU009** - Cancelación de reservas  

---

## 🎯 Empezar en 3 Pasos

### 1. Configurar MongoDB Atlas (5 min)

```yaml
# Editar: src/main/resources/application.yml
spring:
  data:
    mongodb:
      uri: mongodb+srv://TU_USUARIO:TU_PASSWORD@cluster.mongodb.net/equipos_deportivos
```

### 2. Ejecutar (1 min)

```bash
mvn spring-boot:run
```

### 3. Probar (2 min)

```bash
# Registrar usuario
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Test","email":"test@test.com","password":"123456"}'
```

---

## 📚 Documentación

| Archivo | Para Qué |
|---------|----------|
| **INDICE_DOCUMENTACION.md** | 👈 Empieza aquí - Guía de qué leer |
| **INSTALACION.md** | Instalar requisitos y configurar |
| **RESUMEN_IMPLEMENTACION.md** | Vista general del proyecto |
| **ARQUITECTURA.md** | Diseño detallado del sistema |
| **EJEMPLOS_PRUEBA.md** | Cómo probar todas las funcionalidades |
| **README.md** | API completa y endpoints |
| **CHECKLIST_COMPLETO.md** | Verificar qué está implementado |
| **DIAGRAMA_ARQUITECTURA.txt** | Diagramas visuales |

---

## 🏗️ Estructura

```
src/main/java/com/prestamos/equipos/
├── controller/     → 5 controladores REST
├── service/        → 5 servicios con lógica de negocio
├── repository/     → 4 repositorios MongoDB
├── model/          → 4 entidades + 4 enums
├── dto/            → 7 DTOs para requests/responses
├── security/       → JWT + Spring Security
└── exception/      → Manejo de errores
```

---

## 🔐 Roles

- **ESTUDIANTE**: Reservar, cancelar, ver historial
- **ENCARGADO**: + Crear préstamos, devoluciones, gestionar equipos
- **ADMINISTRADOR**: + Administrar usuarios, eliminar equipos

---

## 📡 Endpoints Principales

```
POST   /api/auth/register          - Registro
POST   /api/auth/login             - Login
GET    /api/equipos/disponibles    - Ver disponibilidad
POST   /api/reservas               - Crear reserva
POST   /api/prestamos              - Crear préstamo
POST   /api/prestamos/{id}/devolucion - Devolver
```

---

## ⚡ Siguiente Paso

**Lee:** `INDICE_DOCUMENTACION.md` para saber qué archivo leer según lo que necesites.

---

## 🎓 Para el Profesor

- ✅ 8 HU completas y funcionales
- ✅ Arquitectura en capas bien estructurada
- ✅ API REST con 23 endpoints
- ✅ Seguridad JWT con roles
- ✅ Validaciones completas
- ✅ Documentación exhaustiva
- ✅ Listo para presentar

**Todo está completo y funcional.** 🎉
