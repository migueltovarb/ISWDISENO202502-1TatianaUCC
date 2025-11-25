package com.prestamos.equipos.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de Swagger/OpenAPI 3 para documentación de la API
 */
@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                    new Server()
                        .url("http://localhost:" + serverPort + "/api")
                        .description("Servidor de desarrollo"),
                    new Server()
                        .url("https://equipos-deportivos-api.herokuapp.com/api")
                        .description("Servidor de producción")
                ))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                    .addSecuritySchemes("Bearer Authentication", createAPIKeyScheme()));
    }

    private Info apiInfo() {
        return new Info()
                .title("API Sistema de Préstamo de Equipos Deportivos")
                .description("""
                    API REST para la gestión integral de préstamos de equipos deportivos institucionales.
                    
                    ## Funcionalidades principales:
                    - **Autenticación**: Registro e inicio de sesión con credenciales institucionales
                    - **Gestión de Usuarios**: Administración completa de usuarios y roles
                    - **Equipos Deportivos**: CRUD completo de equipos con control de disponibilidad
                    - **Reservas**: Sistema de reservas anticipadas con cancelación
                    - **Préstamos**: Registro y seguimiento de préstamos activos
                    - **Devoluciones**: Control de devoluciones con validaciones
                    - **Sanciones**: Gestión automática y manual de sanciones por retrasos
                    - **Notificaciones**: Sistema de notificaciones por email
                    - **Reportes**: Generación de reportes en PDF y Excel
                    
                    ## Arquitectura:
                    - Spring Boot 3 + Java 21
                    - MongoDB como base de datos
                    - JWT para autenticación
                    - Clean Architecture con 3 capas
                    
                    ## Autenticación:
                    Para usar los endpoints protegidos, incluye el token JWT en el header:
                    `Authorization: Bearer <tu-token-jwt>`
                    """)
                .version("1.0.0")
                .contact(new Contact()
                    .name("Equipo de Desarrollo")
                    .email("desarrollo@institucion.edu.co")
                    .url("https://github.com/tu-repo/equipos-deportivos"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT"));
    }

    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .bearerFormat("JWT")
                .scheme("bearer")
                .description("Ingresa el token JWT obtenido del endpoint de login");
    }
}