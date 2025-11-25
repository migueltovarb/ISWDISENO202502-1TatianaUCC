package com.prestamos.equipos.controller;

import com.prestamos.equipos.dto.common.ApiResponse;
import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador de usuarios que implementa HU002 y HU003
 * Endpoints para administración de usuarios e historial
 */
@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuarios", description = "Endpoints para gestión de usuarios y consulta de historial")
@SecurityRequirement(name = "Bearer Authentication")
public class UsuarioController {
    
    private final UsuarioService usuarioService;
    
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }
    
    /**
     * HU002 - Crear usuario (por administrador)
     * POST /api/usuarios
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Crear nuevo usuario", 
               description = "Permite a un administrador crear un nuevo usuario")
    public ResponseEntity<ApiResponse<Usuario>> crear(@Valid @RequestBody Usuario usuario) {
        Usuario usuarioCreado = usuarioService.crear(usuario);
        
        // Respuesta según HU002 - Criterio 6
        ApiResponse<Usuario> response = ApiResponse.success("Acción realizada con éxito", usuarioCreado);
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU002 - Listar todos los usuarios
     * GET /api/usuarios
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Listar todos los usuarios", 
               description = "Obtiene la lista completa de usuarios registrados")
    public ResponseEntity<ApiResponse<List<Usuario>>> obtenerTodos() {
        List<Usuario> usuarios = usuarioService.obtenerTodos();
        
        ApiResponse<List<Usuario>> response = ApiResponse.success("Usuarios obtenidos exitosamente", usuarios);
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU002 - Obtener usuario por ID
     * GET /api/usuarios/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID", 
               description = "Obtiene los datos de un usuario específico")
    public ResponseEntity<ApiResponse<Usuario>> obtenerPorId(
            @Parameter(description = "ID del usuario") @PathVariable String id) {
        Usuario usuario = usuarioService.obtenerPorId(id);
        
        ApiResponse<Usuario> response = ApiResponse.success("Usuario encontrado", usuario);
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU002 - Actualizar usuario
     * PUT /api/usuarios/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Actualizar usuario", 
               description = "Permite actualizar los datos de un usuario")
    public ResponseEntity<ApiResponse<Usuario>> actualizar(
            @Parameter(description = "ID del usuario") @PathVariable String id,
            @Valid @RequestBody Usuario usuario) {
        Usuario usuarioActualizado = usuarioService.actualizar(id, usuario);
        
        // Respuesta según HU002 - Criterio 6
        ApiResponse<Usuario> response = ApiResponse.success("Acción realizada con éxito", usuarioActualizado);
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU002 - Eliminar usuario
     * DELETE /api/usuarios/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Eliminar usuario", 
               description = "Desactiva un usuario (soft delete)")
    public ResponseEntity<ApiResponse<Void>> eliminar(
            @Parameter(description = "ID del usuario") @PathVariable String id) {
        usuarioService.eliminar(id);
        
        // Respuesta según HU002 - Criterio 6
        ApiResponse<Void> response = ApiResponse.success("Acción realizada con éxito");
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU003 - Obtener historial del usuario
     * GET /api/usuarios/{id}/historial
     */
    @GetMapping("/{id}/historial")
    @Operation(summary = "Obtener historial del usuario", 
               description = "Obtiene el historial completo de actividades del usuario")
    public ResponseEntity<ApiResponse<List<Usuario.HistorialItem>>> obtenerHistorial(
            @Parameter(description = "ID del usuario") @PathVariable String id,
            @Parameter(description = "Fecha de inicio del filtro") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin del filtro") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        
        List<Usuario.HistorialItem> historial = usuarioService.obtenerHistorialPorFechas(id, fechaInicio, fechaFin);
        
        if (historial.isEmpty()) {
            // Respuesta según HU003 - Criterio 4
            ApiResponse<List<Usuario.HistorialItem>> response = new ApiResponse<>(
                200, "No hay registros en el historial", historial);
            return ResponseEntity.ok(response);
        }
        
        ApiResponse<List<Usuario.HistorialItem>> response = ApiResponse.success(
            "Historial obtenido exitosamente", historial);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar usuarios por nombre
     * GET /api/usuarios/buscar
     */
    @GetMapping("/buscar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Buscar usuarios por nombre", 
               description = "Busca usuarios que contengan el texto especificado en el nombre")
    public ResponseEntity<ApiResponse<List<Usuario>>> buscarPorNombre(
            @Parameter(description = "Texto a buscar en el nombre") @RequestParam String nombre) {
        List<Usuario> usuarios = usuarioService.buscarPorNombre(nombre);
        
        ApiResponse<List<Usuario>> response = ApiResponse.success("Búsqueda completada", usuarios);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener usuarios sancionados
     * GET /api/usuarios/sancionados
     */
    @GetMapping("/sancionados")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener usuarios sancionados", 
               description = "Obtiene la lista de usuarios con sanciones vigentes")
    public ResponseEntity<ApiResponse<List<Usuario>>> obtenerSancionados() {
        List<Usuario> usuarios = usuarioService.obtenerSancionados();
        
        ApiResponse<List<Usuario>> response = ApiResponse.success("Usuarios sancionados obtenidos", usuarios);
        return ResponseEntity.ok(response);
    }
}
