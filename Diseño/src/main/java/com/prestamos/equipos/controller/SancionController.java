package com.prestamos.equipos.controller;

import com.prestamos.equipos.dto.common.ApiResponse;
import com.prestamos.equipos.model.Sancion;
import com.prestamos.equipos.service.SancionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador de sanciones que implementa HU011
 * Endpoints para gestión de sanciones por retrasos
 */
@RestController
@RequestMapping("/sanciones")
@Tag(name = "Sanciones", description = "Endpoints para gestión de sanciones por retrasos en devoluciones")
@SecurityRequirement(name = "Bearer Authentication")
public class SancionController {
    
    private final SancionService sancionService;
    
    public SancionController(SancionService sancionService) {
        this.sancionService = sancionService;
    }
    
    /**
     * HU011 - Crear sanción manual
     * POST /api/sanciones
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Aplicar sanción manual", 
               description = "Permite a un administrador aplicar una sanción manual a un usuario")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Sanción registrada exitosamente",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Error en validación o sanción ya existe",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Usuario no encontrado",
            content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<Void>> crearSancion(
            @Parameter(description = "ID del usuario a sancionar") @RequestParam String usuarioId,
            @Parameter(description = "Motivo de la sanción") @RequestParam String motivo,
            @Parameter(description = "Días de duración de la sanción") @RequestParam Integer diasSancion,
            Authentication authentication) {
        
        String responsableId = authentication.getName();
        sancionService.crearSancion(usuarioId, motivo, diasSancion, responsableId);
        
        // Respuesta según HU011 - Criterio 4
        ApiResponse<Void> response = ApiResponse.success("Sanción registrada");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener todas las sanciones
     * GET /api/sanciones
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Obtener todas las sanciones", 
               description = "Obtiene la lista completa de sanciones registradas")
    public ResponseEntity<ApiResponse<List<Sancion>>> obtenerTodas() {
        List<Sancion> sanciones = sancionService.obtenerTodas();
        
        ApiResponse<List<Sancion>> response = ApiResponse.success("Sanciones obtenidas", sanciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener sanciones vigentes
     * GET /api/sanciones/vigentes
     */
    @GetMapping("/vigentes")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Obtener sanciones vigentes", 
               description = "Obtiene todas las sanciones que están actualmente vigentes")
    public ResponseEntity<ApiResponse<List<Sancion>>> obtenerSancionesVigentes() {
        List<Sancion> sanciones = sancionService.obtenerSancionesVigentes();
        
        ApiResponse<List<Sancion>> response = ApiResponse.success("Sanciones vigentes obtenidas", sanciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener sanciones por usuario
     * GET /api/sanciones/usuario/{usuarioId}
     */
    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Obtener sanciones por usuario", 
               description = "Obtiene todas las sanciones de un usuario específico")
    public ResponseEntity<ApiResponse<List<Sancion>>> obtenerPorUsuario(
            @Parameter(description = "ID del usuario") @PathVariable String usuarioId) {
        List<Sancion> sanciones = sancionService.obtenerPorUsuario(usuarioId);
        
        ApiResponse<List<Sancion>> response = ApiResponse.success("Sanciones del usuario obtenidas", sanciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener sanciones vigentes por usuario
     * GET /api/sanciones/usuario/{usuarioId}/vigentes
     */
    @GetMapping("/usuario/{usuarioId}/vigentes")
    @Operation(summary = "Obtener sanciones vigentes por usuario", 
               description = "Obtiene las sanciones vigentes de un usuario específico")
    public ResponseEntity<ApiResponse<List<Sancion>>> obtenerSancionesVigentesPorUsuario(
            @Parameter(description = "ID del usuario") @PathVariable String usuarioId) {
        List<Sancion> sanciones = sancionService.obtenerSancionesVigentesByUsuario(usuarioId);
        
        ApiResponse<List<Sancion>> response = ApiResponse.success("Sanciones vigentes del usuario obtenidas", sanciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verificar si un usuario tiene sanciones vigentes
     * GET /api/sanciones/usuario/{usuarioId}/verificar
     */
    @GetMapping("/usuario/{usuarioId}/verificar")
    @Operation(summary = "Verificar sanciones vigentes", 
               description = "Verifica si un usuario tiene sanciones vigentes")
    public ResponseEntity<ApiResponse<SancionData>> verificarSancionVigente(
            @Parameter(description = "ID del usuario") @PathVariable String usuarioId) {
        boolean tieneSancion = sancionService.usuarioTieneSancionVigente(usuarioId);
        
        SancionData data = new SancionData(tieneSancion);
        ApiResponse<SancionData> response = ApiResponse.success(
            tieneSancion ? "Usuario tiene sanciones vigentes" : "Usuario sin sanciones vigentes", 
            data);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener sanción por ID
     * GET /api/sanciones/{id}
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Obtener sanción por ID", 
               description = "Obtiene los datos de una sanción específica")
    public ResponseEntity<ApiResponse<Sancion>> obtenerPorId(
            @Parameter(description = "ID de la sanción") @PathVariable String id) {
        Sancion sancion = sancionService.obtenerPorId(id);
        
        ApiResponse<Sancion> response = ApiResponse.success("Sanción encontrada", sancion);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Finalizar sanción manualmente
     * PUT /api/sanciones/{id}/finalizar
     */
    @PutMapping("/{id}/finalizar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Finalizar sanción", 
               description = "Permite finalizar una sanción antes de su fecha de vencimiento")
    public ResponseEntity<ApiResponse<Sancion>> finalizarSancion(
            @Parameter(description = "ID de la sanción") @PathVariable String id,
            Authentication authentication) {
        
        String responsableId = authentication.getName();
        Sancion sancion = sancionService.finalizarSancion(id, responsableId);
        
        ApiResponse<Sancion> response = ApiResponse.success("Sanción finalizada", sancion);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Extender sanción
     * PUT /api/sanciones/{id}/extender
     */
    @PutMapping("/{id}/extender")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Extender sanción", 
               description = "Permite extender la duración de una sanción vigente")
    public ResponseEntity<ApiResponse<Sancion>> extenderSancion(
            @Parameter(description = "ID de la sanción") @PathVariable String id,
            @Parameter(description = "Días adicionales de sanción") @RequestParam Integer diasAdicionales,
            Authentication authentication) {
        
        String responsableId = authentication.getName();
        Sancion sancion = sancionService.extenderSancion(id, diasAdicionales, responsableId);
        
        ApiResponse<Sancion> response = ApiResponse.success("Sanción extendida", sancion);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener sanciones por rango de fechas
     * GET /api/sanciones/por-fechas
     */
    @GetMapping("/por-fechas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Obtener sanciones por fechas", 
               description = "Obtiene las sanciones creadas en un rango de fechas específico")
    public ResponseEntity<ApiResponse<List<Sancion>>> obtenerPorFechas(
            @Parameter(description = "Fecha de inicio") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        
        List<Sancion> sanciones = sancionService.obtenerPorFechas(fechaInicio, fechaFin);
        
        ApiResponse<List<Sancion>> response = ApiResponse.success("Sanciones por fechas obtenidas", sanciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener estadísticas de sanciones
     * GET /api/sanciones/estadisticas
     */
    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Obtener estadísticas de sanciones", 
               description = "Obtiene estadísticas generales sobre las sanciones")
    public ResponseEntity<ApiResponse<SancionService.SancionEstadisticas>> obtenerEstadisticas() {
        SancionService.SancionEstadisticas estadisticas = sancionService.obtenerEstadisticas();
        
        ApiResponse<SancionService.SancionEstadisticas> response = ApiResponse.success(
            "Estadísticas de sanciones obtenidas", estadisticas);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Clase para datos de sanción
     */
    public static class SancionData {
        private boolean tieneSancionVigente;
        
        public SancionData(boolean tieneSancionVigente) {
            this.tieneSancionVigente = tieneSancionVigente;
        }
        
        public boolean isTieneSancionVigente() { return tieneSancionVigente; }
        public void setTieneSancionVigente(boolean tieneSancionVigente) { this.tieneSancionVigente = tieneSancionVigente; }
    }
}