package com.prestamos.equipos.controller;

import com.prestamos.equipos.dto.common.ApiResponse;
import com.prestamos.equipos.model.Devolucion;
import com.prestamos.equipos.service.DevolucionService;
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
 * Controlador de devoluciones que implementa HU008
 * Endpoints para registro y consulta de devoluciones
 */
@RestController
@RequestMapping("/devoluciones")
@Tag(name = "Devoluciones", description = "Endpoints para gestión de devoluciones de equipos")
@SecurityRequirement(name = "Bearer Authentication")
public class DevolucionController {
    
    private final DevolucionService devolucionService;
    
    public DevolucionController(DevolucionService devolucionService) {
        this.devolucionService = devolucionService;
    }
    
    /**
     * HU008 - Registrar devolución
     * POST /api/devoluciones
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Registrar devolución de equipo", 
               description = "Permite a un encargado registrar la devolución de un equipo prestado")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Devolución registrada exitosamente",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Error en validación o préstamo no válido",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Préstamo no encontrado",
            content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<Void>> registrarDevolucion(
            @Parameter(description = "ID del préstamo a devolver") @RequestParam String prestamoId,
            @Parameter(description = "Observaciones sobre la devolución") @RequestParam(required = false) String observaciones,
            Authentication authentication) {
        
        String responsableId = authentication.getName();
        devolucionService.registrarDevolucion(prestamoId, responsableId, observaciones);
        
        // Respuesta según HU008 - Criterio 4
        ApiResponse<Void> response = ApiResponse.success("Devolución registrada");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener todas las devoluciones
     * GET /api/devoluciones
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener todas las devoluciones", 
               description = "Obtiene la lista completa de devoluciones registradas")
    public ResponseEntity<ApiResponse<List<Devolucion>>> obtenerTodas() {
        List<Devolucion> devoluciones = devolucionService.obtenerTodas();
        
        ApiResponse<List<Devolucion>> response = ApiResponse.success("Devoluciones obtenidas", devoluciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener devoluciones por responsable
     * GET /api/devoluciones/responsable/{responsableId}
     */
    @GetMapping("/responsable/{responsableId}")
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener devoluciones por responsable", 
               description = "Obtiene las devoluciones registradas por un responsable específico")
    public ResponseEntity<ApiResponse<List<Devolucion>>> obtenerPorResponsable(
            @Parameter(description = "ID del responsable") @PathVariable String responsableId) {
        List<Devolucion> devoluciones = devolucionService.obtenerPorResponsable(responsableId);
        
        ApiResponse<List<Devolucion>> response = ApiResponse.success("Devoluciones del responsable obtenidas", devoluciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener devoluciones tardías
     * GET /api/devoluciones/tardias
     */
    @GetMapping("/tardias")
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener devoluciones tardías", 
               description = "Obtiene todas las devoluciones que fueron realizadas con retraso")
    public ResponseEntity<ApiResponse<List<Devolucion>>> obtenerDevolucionesTardias() {
        List<Devolucion> devoluciones = devolucionService.obtenerDevolucionesTardias();
        
        ApiResponse<List<Devolucion>> response = ApiResponse.success("Devoluciones tardías obtenidas", devoluciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener devoluciones por rango de fechas
     * GET /api/devoluciones/por-fechas
     */
    @GetMapping("/por-fechas")
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener devoluciones por fechas", 
               description = "Obtiene las devoluciones realizadas en un rango de fechas específico")
    public ResponseEntity<ApiResponse<List<Devolucion>>> obtenerPorFechas(
            @Parameter(description = "Fecha de inicio") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        
        List<Devolucion> devoluciones = devolucionService.obtenerPorFechas(fechaInicio, fechaFin);
        
        ApiResponse<List<Devolucion>> response = ApiResponse.success("Devoluciones por fechas obtenidas", devoluciones);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener devolución por préstamo
     * GET /api/devoluciones/prestamo/{prestamoId}
     */
    @GetMapping("/prestamo/{prestamoId}")
    @Operation(summary = "Obtener devolución por préstamo", 
               description = "Obtiene la devolución asociada a un préstamo específico")
    public ResponseEntity<ApiResponse<Devolucion>> obtenerPorPrestamoId(
            @Parameter(description = "ID del préstamo") @PathVariable String prestamoId) {
        Devolucion devolucion = devolucionService.obtenerPorPrestamoId(prestamoId);
        
        ApiResponse<Devolucion> response = ApiResponse.success("Devolución encontrada", devolucion);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener estadísticas de devoluciones
     * GET /api/devoluciones/estadisticas
     */
    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener estadísticas de devoluciones", 
               description = "Obtiene estadísticas sobre devoluciones en un período específico")
    public ResponseEntity<ApiResponse<DevolucionService.DevolucionEstadisticas>> obtenerEstadisticas(
            @Parameter(description = "Fecha de inicio") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        
        DevolucionService.DevolucionEstadisticas estadisticas = devolucionService.obtenerEstadisticas(fechaInicio, fechaFin);
        
        ApiResponse<DevolucionService.DevolucionEstadisticas> response = ApiResponse.success(
            "Estadísticas de devoluciones obtenidas", estadisticas);
        return ResponseEntity.ok(response);
    }
}