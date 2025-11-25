package com.prestamos.equipos.controller;

import com.prestamos.equipos.dto.common.ApiResponse;
import com.prestamos.equipos.dto.equipo.EquipoRequest;
import com.prestamos.equipos.model.EquipoDeportivo;
import com.prestamos.equipos.model.enums.EstadoEquipo;
import com.prestamos.equipos.service.EquipoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador de equipos que implementa HU004 y HU005
 * Endpoints para gestión de equipos deportivos y consulta de disponibilidad
 */
@RestController
@RequestMapping("/equipos")
@Tag(name = "Equipos", description = "Endpoints para gestión de equipos deportivos y consulta de disponibilidad")
@SecurityRequirement(name = "Bearer Authentication")
public class EquipoController {
    
    private final EquipoService equipoService;
    
    public EquipoController(EquipoService equipoService) {
        this.equipoService = equipoService;
    }
    
    /**
     * HU004 - Crear equipo
     * POST /api/equipos
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Registrar nuevo equipo", 
               description = "Permite registrar un nuevo equipo deportivo en el sistema")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Equipo registrado exitosamente",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Error en validación o código duplicado",
            content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<EquipoData>> crear(@Valid @RequestBody EquipoRequest request) {
        EquipoDeportivo equipo = equipoService.crear(request);
        
        // Respuesta según HU004 - Criterio 5
        EquipoData equipoData = new EquipoData(
            equipo.getCodigoUnico(),
            equipo.getNombre(),
            equipo.getCantidadDisponible(),
            equipo.getEstadoEquipo().name().toLowerCase()
        );
        
        ApiResponse<EquipoData> response = ApiResponse.success("Equipo registrado", equipoData);
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU004 - Listar todos los equipos
     * GET /api/equipos
     */
    @GetMapping
    @Operation(summary = "Listar todos los equipos", 
               description = "Obtiene la lista completa de equipos registrados")
    public ResponseEntity<ApiResponse<List<EquipoDeportivo>>> obtenerTodos() {
        List<EquipoDeportivo> equipos = equipoService.obtenerTodos();
        
        ApiResponse<List<EquipoDeportivo>> response = ApiResponse.success("Equipos obtenidos exitosamente", equipos);
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU005 - Consultar equipos disponibles
     * GET /api/equipos/disponibles
     */
    @GetMapping("/disponibles")
    @Operation(summary = "Consultar equipos disponibles", 
               description = "Obtiene la lista de equipos con disponibilidad mayor a cero")
    public ResponseEntity<ApiResponse<List<EquipoData>>> obtenerDisponibles() {
        List<EquipoDeportivo> equipos = equipoService.obtenerDisponibles();
        
        if (equipos.isEmpty()) {
            // Respuesta según HU005 - Criterio 4
            ApiResponse<List<EquipoData>> response = new ApiResponse<>(
                200, "No hay equipos disponibles actualmente", List.of());
            return ResponseEntity.ok(response);
        }
        
        // Convertir a formato específico de HU005
        List<EquipoData> equiposData = equipos.stream()
            .map(e -> new EquipoData(
                e.getCodigoUnico(),
                e.getNombre(),
                e.getCantidadDisponible(),
                e.getEstadoEquipo().name().toLowerCase()
            ))
            .toList();
        
        ApiResponse<List<EquipoData>> response = ApiResponse.success("Equipos disponibles obtenidos", equiposData);
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU004 - Obtener equipo por ID
     * GET /api/equipos/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener equipo por ID", 
               description = "Obtiene los datos de un equipo específico")
    public ResponseEntity<ApiResponse<EquipoDeportivo>> obtenerPorId(
            @Parameter(description = "ID del equipo") @PathVariable String id) {
        EquipoDeportivo equipo = equipoService.obtenerPorId(id);
        
        ApiResponse<EquipoDeportivo> response = ApiResponse.success("Equipo encontrado", equipo);
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU004 - Actualizar equipo
     * PUT /api/equipos/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Actualizar equipo", 
               description = "Permite actualizar los datos de un equipo existente")
    public ResponseEntity<ApiResponse<EquipoDeportivo>> actualizar(
            @Parameter(description = "ID del equipo") @PathVariable String id,
            @Valid @RequestBody EquipoRequest request) {
        EquipoDeportivo equipo = equipoService.actualizar(id, request);
        
        // Respuesta según HU004 - Criterio 5
        ApiResponse<EquipoDeportivo> response = ApiResponse.success("Equipo actualizado", equipo);
        return ResponseEntity.ok(response);
    }
    
    /**
     * HU004 - Eliminar equipo
     * DELETE /api/equipos/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Eliminar equipo", 
               description = "Elimina un equipo del sistema (solo si no tiene préstamos activos)")
    public ResponseEntity<ApiResponse<Void>> eliminar(
            @Parameter(description = "ID del equipo") @PathVariable String id) {
        equipoService.eliminar(id);
        
        // Respuesta según HU004 - Criterio 5
        ApiResponse<Void> response = ApiResponse.success("Equipo eliminado");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar equipos por nombre
     * GET /api/equipos/buscar
     */
    @GetMapping("/buscar")
    @Operation(summary = "Buscar equipos por nombre", 
               description = "Busca equipos que contengan el texto especificado en el nombre")
    public ResponseEntity<ApiResponse<List<EquipoDeportivo>>> buscarPorNombre(
            @Parameter(description = "Texto a buscar en el nombre") @RequestParam String nombre) {
        List<EquipoDeportivo> equipos = equipoService.buscarPorNombre(nombre);
        
        ApiResponse<List<EquipoDeportivo>> response = ApiResponse.success("Búsqueda completada", equipos);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Cambiar estado de equipo
     * PATCH /api/equipos/{id}/estado
     */
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO')")
    @Operation(summary = "Cambiar estado del equipo", 
               description = "Permite cambiar el estado de un equipo (disponible, mantenimiento, baja)")
    public ResponseEntity<ApiResponse<EquipoDeportivo>> cambiarEstado(
            @Parameter(description = "ID del equipo") @PathVariable String id,
            @Parameter(description = "Nuevo estado del equipo") @RequestParam EstadoEquipo estado) {
        EquipoDeportivo equipo = equipoService.cambiarEstado(id, estado);
        
        ApiResponse<EquipoDeportivo> response = ApiResponse.success("Estado actualizado", equipo);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Clase para datos de equipo según formato de HU005
     */
    public static class EquipoData {
        private String codigo;
        private String nombre;
        private Integer cantidad;
        private String estado;
        
        public EquipoData(String codigo, String nombre, Integer cantidad, String estado) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.cantidad = cantidad;
            this.estado = estado;
        }
        
        // Getters y setters
        public String getCodigo() { return codigo; }
        public void setCodigo(String codigo) { this.codigo = codigo; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }
    }
}
