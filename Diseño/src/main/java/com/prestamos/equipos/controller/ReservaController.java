package com.prestamos.equipos.controller;

import com.prestamos.equipos.dto.common.ApiResponse;
import com.prestamos.equipos.model.Reserva;
import com.prestamos.equipos.service.ReservaService;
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
 * Controlador de reservas que implementa HU006 y HU009
 * Endpoints para reservas anticipadas y cancelación de reservas
 */
@RestController
@RequestMapping("/reservas")
@Tag(name = "Reservas", description = "Endpoints para gestión de reservas anticipadas de equipos")
@SecurityRequirement(name = "Bearer Authentication")
public class ReservaController {
    
    private final ReservaService reservaService;
    
    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }
    
    /**
     * HU006 - Crear reserva anticipada
     * POST /api/reservas
     */
    @PostMapping
    @Operation(summary = "Crear reserva anticipada", 
               description = "Permite a un estudiante reservar un equipo con anticipación")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Reserva realizada exitosamente",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Equipo no disponible o error en validación",
            content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<ReservaData>> crear(
            @Parameter(description = "ID del equipo a reservar") @RequestParam String equipoId,
            @Parameter(description = "Fecha y hora de retiro del equipo") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaRetiro,
            @Parameter(description = "Cantidad de equipos a reservar") @RequestParam(defaultValue = "1") Integer cantidad,
            Authentication authentication) {
        
        String usuarioId = authentication.getName();
        Reserva reserva = reservaService.crear(usuarioId, equipoId, fechaRetiro, cantidad);
        
        // Respuesta según HU006 - Criterio 5
        ReservaData reservaData = new ReservaData(reserva.getId());
        ApiResponse<ReservaData> response = ApiResponse.success("Reserva realizada", reservaData);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU009 - Cancelar reserva
     * DELETE /api/reservas/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar reserva", 
               description = "Permite cancelar una reserva antes del retiro del equipo")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Reserva cancelada exitosamente",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "No se puede cancelar, el equipo ya fue retirado",
            content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<Void>> cancelar(
            @Parameter(description = "ID de la reserva") @PathVariable String id,
            Authentication authentication) {
        
        String usuarioId = authentication.getName();
        reservaService.cancelar(id, usuarioId);
        
        // Respuesta según HU009 - Criterio 3
        ApiResponse<Void> response = ApiResponse.success("Reserva cancelada");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener reservas del usuario autenticado
     * GET /api/reservas/mis-reservas
     */
    @GetMapping("/mis-reservas")
    @Operation(summary = "Obtener mis reservas", 
               description = "Obtiene todas las reservas del usuario autenticado")
    public ResponseEntity<ApiResponse<List<Reserva>>> obtenerMisReservas(Authentication authentication) {
        String usuarioId = authentication.getName();
        List<Reserva> reservas = reservaService.obtenerPorUsuario(usuarioId);
        
        ApiResponse<List<Reserva>> response = ApiResponse.success("Reservas obtenidas", reservas);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener reservas pendientes del usuario
     * GET /api/reservas/mis-reservas/pendientes
     */
    @GetMapping("/mis-reservas/pendientes")
    @Operation(summary = "Obtener mis reservas pendientes", 
               description = "Obtiene las reservas pendientes del usuario autenticado")
    public ResponseEntity<ApiResponse<List<Reserva>>> obtenerMisReservasPendientes(Authentication authentication) {
        String usuarioId = authentication.getName();
        List<Reserva> reservas = reservaService.obtenerReservasPendientesPorUsuario(usuarioId);
        
        ApiResponse<List<Reserva>> response = ApiResponse.success("Reservas pendientes obtenidas", reservas);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener todas las reservas (solo administradores y encargados)
     * GET /api/reservas
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Obtener todas las reservas", 
               description = "Obtiene la lista completa de reservas (solo administradores)")
    public ResponseEntity<ApiResponse<List<Reserva>>> obtenerTodas() {
        List<Reserva> reservas = reservaService.obtenerTodas();
        
        ApiResponse<List<Reserva>> response = ApiResponse.success("Reservas obtenidas", reservas);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener reservas pendientes (solo administradores y encargados)
     * GET /api/reservas/pendientes
     */
    @GetMapping("/pendientes")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Obtener reservas pendientes", 
               description = "Obtiene todas las reservas con estado pendiente")
    public ResponseEntity<ApiResponse<List<Reserva>>> obtenerReservasPendientes() {
        List<Reserva> reservas = reservaService.obtenerReservasPendientes();
        
        ApiResponse<List<Reserva>> response = ApiResponse.success("Reservas pendientes obtenidas", reservas);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener reserva por ID
     * GET /api/reservas/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener reserva por ID", 
               description = "Obtiene los datos de una reserva específica")
    public ResponseEntity<ApiResponse<Reserva>> obtenerPorId(
            @Parameter(description = "ID de la reserva") @PathVariable String id) {
        Reserva reserva = reservaService.obtenerPorId(id);
        
        ApiResponse<Reserva> response = ApiResponse.success("Reserva encontrada", reserva);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verificar disponibilidad para reserva
     * GET /api/reservas/verificar-disponibilidad
     */
    @GetMapping("/verificar-disponibilidad")
    @Operation(summary = "Verificar disponibilidad para reserva", 
               description = "Verifica si un equipo está disponible para reservar en una fecha específica")
    public ResponseEntity<ApiResponse<DisponibilidadData>> verificarDisponibilidad(
            @Parameter(description = "ID del equipo") @RequestParam String equipoId,
            @Parameter(description = "Fecha de retiro") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaRetiro,
            @Parameter(description = "Cantidad solicitada") @RequestParam(defaultValue = "1") Integer cantidad) {
        
        boolean disponible = reservaService.verificarDisponibilidadParaReserva(equipoId, fechaRetiro, cantidad);
        
        DisponibilidadData data = new DisponibilidadData(disponible);
        ApiResponse<DisponibilidadData> response = ApiResponse.success(
            disponible ? "Equipo disponible para reserva" : "Equipo no disponible para la fecha solicitada", 
            data);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Clase para datos de reserva según HU006
     */
    public static class ReservaData {
        private String idReserva;
        
        public ReservaData(String idReserva) {
            this.idReserva = idReserva;
        }
        
        public String getIdReserva() { return idReserva; }
        public void setIdReserva(String idReserva) { this.idReserva = idReserva; }
    }
    
    /**
     * Clase para datos de disponibilidad
     */
    public static class DisponibilidadData {
        private boolean disponible;
        
        public DisponibilidadData(boolean disponible) {
            this.disponible = disponible;
        }
        
        public boolean isDisponible() { return disponible; }
        public void setDisponible(boolean disponible) { this.disponible = disponible; }
    }
}