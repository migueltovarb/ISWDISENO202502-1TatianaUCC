package com.prestamos.equipos.controller;

import com.prestamos.equipos.dto.common.ApiResponse;
import com.prestamos.equipos.model.Notificacion;
import com.prestamos.equipos.model.enums.EstadoNotificacion;
import com.prestamos.equipos.model.enums.TipoNotificacion;
import com.prestamos.equipos.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador de notificaciones que implementa HU010
 * Endpoints para gestión de notificaciones del sistema
 */
@RestController
@RequestMapping("/notificaciones")
@Tag(name = "Notificaciones", description = "Endpoints para gestión de notificaciones del sistema")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificacionController {
    
    private final NotificacionService notificacionService;
    
    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }
    
    /**
     * Obtener mis notificaciones
     * GET /api/notificaciones/mis-notificaciones
     */
    @GetMapping("/mis-notificaciones")
    @Operation(summary = "Obtener mis notificaciones", 
               description = "Obtiene todas las notificaciones del usuario autenticado")
    public ResponseEntity<ApiResponse<List<Notificacion>>> obtenerMisNotificaciones(Authentication authentication) {
        String usuarioId = authentication.getName();
        List<Notificacion> notificaciones = notificacionService.obtenerPorUsuario(usuarioId);
        
        ApiResponse<List<Notificacion>> response = ApiResponse.success("Notificaciones obtenidas", notificaciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener mis notificaciones no leídas
     * GET /api/notificaciones/mis-notificaciones/no-leidas
     */
    @GetMapping("/mis-notificaciones/no-leidas")
    @Operation(summary = "Obtener notificaciones no leídas", 
               description = "Obtiene las notificaciones no leídas del usuario autenticado")
    public ResponseEntity<ApiResponse<List<Notificacion>>> obtenerMisNotificacionesNoLeidas(Authentication authentication) {
        String usuarioId = authentication.getName();
        List<Notificacion> notificaciones = notificacionService.obtenerNoLeidasPorUsuario(usuarioId);
        
        ApiResponse<List<Notificacion>> response = ApiResponse.success("Notificaciones no leídas obtenidas", notificaciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Marcar notificación como leída
     * PUT /api/notificaciones/{id}/marcar-leida
     */
    @PutMapping("/{id}/marcar-leida")
    @Operation(summary = "Marcar notificación como leída", 
               description = "Marca una notificación específica como leída")
    public ResponseEntity<ApiResponse<Void>> marcarComoLeida(
            @Parameter(description = "ID de la notificación") @PathVariable String id) {
        notificacionService.marcarComoLeida(id);
        
        ApiResponse<Void> response = ApiResponse.success("Notificación marcada como leída");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener todas las notificaciones (solo administradores)
     * GET /api/notificaciones
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener todas las notificaciones", 
               description = "Obtiene la lista completa de notificaciones del sistema")
    public ResponseEntity<ApiResponse<List<Notificacion>>> obtenerTodas() {
        List<Notificacion> notificaciones = notificacionService.obtenerTodas();
        
        ApiResponse<List<Notificacion>> response = ApiResponse.success("Notificaciones obtenidas", notificaciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener notificaciones por tipo
     * GET /api/notificaciones/tipo/{tipo}
     */
    @GetMapping("/tipo/{tipo}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener notificaciones por tipo", 
               description = "Obtiene todas las notificaciones de un tipo específico")
    public ResponseEntity<ApiResponse<List<Notificacion>>> obtenerPorTipo(
            @Parameter(description = "Tipo de notificación") @PathVariable TipoNotificacion tipo) {
        List<Notificacion> notificaciones = notificacionService.obtenerPorTipo(tipo);
        
        ApiResponse<List<Notificacion>> response = ApiResponse.success("Notificaciones por tipo obtenidas", notificaciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener notificaciones por estado
     * GET /api/notificaciones/estado/{estado}
     */
    @GetMapping("/estado/{estado}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener notificaciones por estado", 
               description = "Obtiene todas las notificaciones con un estado específico")
    public ResponseEntity<ApiResponse<List<Notificacion>>> obtenerPorEstado(
            @Parameter(description = "Estado de la notificación") @PathVariable EstadoNotificacion estado) {
        List<Notificacion> notificaciones = notificacionService.obtenerPorEstado(estado);
        
        ApiResponse<List<Notificacion>> response = ApiResponse.success("Notificaciones por estado obtenidas", notificaciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Procesar notificaciones pendientes (tarea manual)
     * POST /api/notificaciones/procesar-pendientes
     */
    @PostMapping("/procesar-pendientes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Procesar notificaciones pendientes", 
               description = "Procesa manualmente las notificaciones pendientes de envío")
    public ResponseEntity<ApiResponse<Void>> procesarNotificacionesPendientes() {
        notificacionService.procesarNotificacionesPendientes();
        
        ApiResponse<Void> response = ApiResponse.success("Notificaciones pendientes procesadas");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Reintentar notificaciones con error
     * POST /api/notificaciones/reintentar-errores
     */
    @PostMapping("/reintentar-errores")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Reintentar notificaciones con error", 
               description = "Reintenta el envío de notificaciones que fallaron anteriormente")
    public ResponseEntity<ApiResponse<Void>> reintentarNotificacionesConError() {
        notificacionService.reintentarNotificacionesConError();
        
        ApiResponse<Void> response = ApiResponse.success("Reintento de notificaciones con error iniciado");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener notificaciones por usuario (solo administradores)
     * GET /api/notificaciones/usuario/{usuarioId}
     */
    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener notificaciones por usuario", 
               description = "Obtiene todas las notificaciones de un usuario específico")
    public ResponseEntity<ApiResponse<List<Notificacion>>> obtenerPorUsuario(
            @Parameter(description = "ID del usuario") @PathVariable String usuarioId) {
        List<Notificacion> notificaciones = notificacionService.obtenerPorUsuario(usuarioId);
        
        ApiResponse<List<Notificacion>> response = ApiResponse.success("Notificaciones del usuario obtenidas", notificaciones);
        return ResponseEntity.ok(response);
    }
}