package com.prestamos.equipos.controller;

import com.prestamos.equipos.dto.common.ApiResponse;
import com.prestamos.equipos.model.Prestamo;
import com.prestamos.equipos.service.PrestamoService;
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
 * Controlador de préstamos que implementa HU007 y HU008
 * Endpoints para registro de préstamos y devoluciones
 */
@RestController
@RequestMapping("/prestamos")
@Tag(name = "Préstamos", description = "Endpoints para gestión de préstamos y devoluciones de equipos")
@SecurityRequirement(name = "Bearer Authentication")
public class PrestamoController {
    
    private final PrestamoService prestamoService;
    
    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }
    
    /**
     * HU007 - Registrar préstamo
     * POST /api/prestamos
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Registrar nuevo préstamo", 
               description = "Permite a un encargado registrar un préstamo de equipo")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Préstamo registrado exitosamente",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Error en validación o límite alcanzado",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Usuario o equipo no encontrado",
            content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<PrestamoData>> crear(
            @Parameter(description = "ID del usuario que recibe el préstamo") @RequestParam String usuarioId,
            @Parameter(description = "ID del equipo a prestar") @RequestParam String equipoId,
            @Parameter(description = "Fecha límite de devolución") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaDevolucionEsperada,
            @Parameter(description = "ID de reserva (si aplica)") @RequestParam(required = false) String reservaId,
            @Parameter(description = "Cantidad de equipos") @RequestParam(defaultValue = "1") Integer cantidad,
            Authentication authentication) {
        
        String responsableId = authentication.getName();
        Prestamo prestamo = prestamoService.crear(usuarioId, equipoId, responsableId, 
            fechaDevolucionEsperada, reservaId, cantidad);
        
        // Respuesta según HU007 - Criterio 7
        PrestamoData prestamoData = new PrestamoData(prestamo.getId());
        ApiResponse<PrestamoData> response = ApiResponse.success("Préstamo registrado", prestamoData);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener mis préstamos (historial del estudiante)
     * GET /api/prestamos/mis-prestamos
     */
    @GetMapping("/mis-prestamos")
    @Operation(summary = "Obtener mis préstamos", 
               description = "Obtiene el historial de préstamos del usuario autenticado")
    public ResponseEntity<ApiResponse<List<Prestamo>>> obtenerMisPrestamos(
            @Parameter(description = "Fecha de inicio del filtro") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin del filtro") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            Authentication authentication) {
        
        String usuarioId = authentication.getName();
        List<Prestamo> prestamos = prestamoService.obtenerHistorialPorUsuario(usuarioId, fechaInicio, fechaFin);
        
        ApiResponse<List<Prestamo>> response = ApiResponse.success("Historial de préstamos obtenido", prestamos);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener préstamos activos del usuario
     * GET /api/prestamos/mis-prestamos/activos
     */
    @GetMapping("/mis-prestamos/activos")
    @Operation(summary = "Obtener mis préstamos activos", 
               description = "Obtiene los préstamos activos del usuario autenticado")
    public ResponseEntity<ApiResponse<List<Prestamo>>> obtenerMisPrestamosActivos(Authentication authentication) {
        String usuarioId = authentication.getName();
        List<Prestamo> prestamos = prestamoService.obtenerPrestamosActivosPorUsuario(usuarioId);
        
        ApiResponse<List<Prestamo>> response = ApiResponse.success("Préstamos activos obtenidos", prestamos);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Listar todos los préstamos (solo encargados y administradores)
     * GET /api/prestamos
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener todos los préstamos", 
               description = "Obtiene la lista completa de préstamos")
    public ResponseEntity<ApiResponse<List<Prestamo>>> obtenerTodos() {
        List<Prestamo> prestamos = prestamoService.obtenerTodos();
        
        ApiResponse<List<Prestamo>> response = ApiResponse.success("Préstamos obtenidos", prestamos);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener préstamos activos
     * GET /api/prestamos/activos
     */
    @GetMapping("/activos")
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener préstamos activos", 
               description = "Obtiene todos los préstamos con estado activo")
    public ResponseEntity<ApiResponse<List<Prestamo>>> obtenerPrestamosActivos() {
        List<Prestamo> prestamos = prestamoService.obtenerPrestamosActivos();
        
        ApiResponse<List<Prestamo>> response = ApiResponse.success("Préstamos activos obtenidos", prestamos);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener préstamos atrasados
     * GET /api/prestamos/atrasados
     */
    @GetMapping("/atrasados")
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener préstamos atrasados", 
               description = "Obtiene todos los préstamos con retraso en devolución")
    public ResponseEntity<ApiResponse<List<Prestamo>>> obtenerPrestamosAtrasados() {
        List<Prestamo> prestamos = prestamoService.obtenerPrestamosAtrasados();
        
        ApiResponse<List<Prestamo>> response = ApiResponse.success("Préstamos atrasados obtenidos", prestamos);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener préstamos próximos a vencer
     * GET /api/prestamos/proximos-vencer
     */
    @GetMapping("/proximos-vencer")
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener préstamos próximos a vencer", 
               description = "Obtiene préstamos que vencen en los próximos días")
    public ResponseEntity<ApiResponse<List<Prestamo>>> obtenerPrestamosProximosAVencer(
            @Parameter(description = "Días de anticipación") @RequestParam(defaultValue = "3") int dias) {
        List<Prestamo> prestamos = prestamoService.obtenerPrestamosProximosAVencer(dias);
        
        ApiResponse<List<Prestamo>> response = ApiResponse.success("Préstamos próximos a vencer obtenidos", prestamos);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener préstamo por ID
     * GET /api/prestamos/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener préstamo por ID", 
               description = "Obtiene los datos de un préstamo específico")
    public ResponseEntity<ApiResponse<Prestamo>> obtenerPorId(
            @Parameter(description = "ID del préstamo") @PathVariable String id) {
        Prestamo prestamo = prestamoService.obtenerPorId(id);
        
        ApiResponse<Prestamo> response = ApiResponse.success("Préstamo encontrado", prestamo);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener préstamos por responsable
     * GET /api/prestamos/responsable/{responsableId}
     */
    @GetMapping("/responsable/{responsableId}")
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Obtener préstamos por responsable", 
               description = "Obtiene todos los préstamos registrados por un responsable específico")
    public ResponseEntity<ApiResponse<List<Prestamo>>> obtenerPorResponsable(
            @Parameter(description = "ID del responsable") @PathVariable String responsableId) {
        List<Prestamo> prestamos = prestamoService.obtenerPorResponsable(responsableId);
        
        ApiResponse<List<Prestamo>> response = ApiResponse.success("Préstamos del responsable obtenidos", prestamos);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verificar si un usuario puede realizar préstamo
     * GET /api/prestamos/verificar-limite/{usuarioId}
     */
    @GetMapping("/verificar-limite/{usuarioId}")
    @PreAuthorize("hasAnyRole('ENCARGADO', 'ADMINISTRADOR')")
    @Operation(summary = "Verificar límite de préstamos", 
               description = "Verifica si un usuario puede realizar un nuevo préstamo")
    public ResponseEntity<ApiResponse<LimiteData>> verificarLimitePrestamos(
            @Parameter(description = "ID del usuario") @PathVariable String usuarioId) {
        boolean puedePrestar = prestamoService.usuarioPuedeRealizarPrestamo(usuarioId);
        
        LimiteData data = new LimiteData(puedePrestar);
        ApiResponse<LimiteData> response = ApiResponse.success(
            puedePrestar ? "Usuario puede realizar préstamo" : "Usuario ha alcanzado el límite de préstamos", 
            data);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Clase para datos de préstamo según HU007
     */
    public static class PrestamoData {
        private String idPrestamo;
        
        public PrestamoData(String idPrestamo) {
            this.idPrestamo = idPrestamo;
        }
        
        public String getIdPrestamo() { return idPrestamo; }
        public void setIdPrestamo(String idPrestamo) { this.idPrestamo = idPrestamo; }
    }
    
    /**
     * Clase para datos de límite
     */
    public static class LimiteData {
        private boolean puedePrestar;
        
        public LimiteData(boolean puedePrestar) {
            this.puedePrestar = puedePrestar;
        }
        
        public boolean isPuedePrestar() { return puedePrestar; }
        public void setPuedePrestar(boolean puedePrestar) { this.puedePrestar = puedePrestar; }
    }
}