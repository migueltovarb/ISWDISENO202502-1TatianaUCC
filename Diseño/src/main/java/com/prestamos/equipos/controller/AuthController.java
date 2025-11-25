package com.prestamos.equipos.controller;

import com.prestamos.equipos.dto.auth.AuthResponse;
import com.prestamos.equipos.dto.auth.LoginRequest;
import com.prestamos.equipos.dto.auth.RegisterRequest;
import com.prestamos.equipos.dto.common.ApiResponse;
import com.prestamos.equipos.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Endpoints para registro e inicio de sesión de usuarios")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo usuario", 
               description = "Permite registrar un nuevo usuario con credenciales institucionales")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Usuario registrado exitosamente",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Error en validación de datos",
            content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse authResponse = authService.register(request);
        
        ApiResponse<AuthResponse> response = ApiResponse.success(
            "Usuario registrado exitosamente", 
            authResponse
        );
        
        return ResponseEntity.ok(response);
    }
    

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", 
               description = "Permite iniciar sesión con credenciales institucionales")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Inicio de sesión exitoso",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Credenciales incorrectas",
            content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse authResponse = authService.login(request);
        
        LoginResponse loginData = new LoginResponse(authResponse.getRol().name().toLowerCase());
        
        ApiResponse<LoginResponse> response = ApiResponse.success(
            "Inicio de sesión exitoso", 
            loginData
        );
        
        return ResponseEntity.ok(response);
    }
    

    @GetMapping("/validate")
    @Operation(summary = "Validar token JWT", 
               description = "Valida si el token JWT actual es válido")
    public ResponseEntity<ApiResponse<String>> validateToken() {
        ApiResponse<String> response = ApiResponse.success("Token válido");
        return ResponseEntity.ok(response);
    }
    

    public static class LoginResponse {
        private String rol;
        
        public LoginResponse(String rol) {
            this.rol = rol;
        }
        
        public String getRol() {
            return rol;
        }
        
        public void setRol(String rol) {
            this.rol = rol;
        }
    }
}