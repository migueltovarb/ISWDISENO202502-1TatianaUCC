package com.prestamos.equipos.controller;

import com.prestamos.equipos.dto.common.ApiResponse;
import com.prestamos.equipos.model.Reporte;
import com.prestamos.equipos.model.enums.TipoReporte;
import com.prestamos.equipos.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador de reportes que implementa HU012
 * Endpoints para generación y descarga de reportes
 */
@RestController
@RequestMapping("/reportes")
@Tag(name = "Reportes", description = "Endpoints para generación de reportes en PDF y Excel")
@SecurityRequirement(name = "Bearer Authentication")
public class ReporteController {
    
    private final ReporteService reporteService;
    
    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }
    
    /**
     * HU012 - Generar reporte en Excel
     * POST /api/reportes/generar-excel
     */
    @PostMapping("/generar-excel")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Generar reporte en Excel", 
               description = "Genera un reporte en formato Excel según el tipo y rango de fechas especificado")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Reporte generado exitosamente",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Error en parámetros o tipo de reporte no soportado",
            content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<ReporteData>> generarReporteExcel(
            @Parameter(description = "Tipo de reporte a generar") @RequestParam TipoReporte tipoReporte,
            @Parameter(description = "Fecha de inicio del rango (opcional)") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin del rango (opcional)") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            Authentication authentication) {
        
        String usuarioGeneradorId = authentication.getName();
        Reporte reporte = reporteService.generarReporteExcel(tipoReporte, fechaInicio, fechaFin, usuarioGeneradorId);
        
        // Respuesta según HU012 - Criterio 6
        ReporteData reporteData = new ReporteData(reporte.getId(), reporte.getNombreArchivo());
        ApiResponse<ReporteData> response = ApiResponse.success("Reporte generado exitosamente", reporteData);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Descargar reporte
     * GET /api/reportes/{id}/descargar
     */
    @GetMapping("/{id}/descargar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Descargar reporte", 
               description = "Descarga un reporte previamente generado")
    public ResponseEntity<Resource> descargarReporte(
            @Parameter(description = "ID del reporte") @PathVariable String id) {
        
        Reporte reporte = reporteService.obtenerPorId(id);
        Resource archivo = reporteService.descargarReporte(id);
        
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                "attachment; filename=\"" + reporte.getNombreArchivo() + "\"")
            .body(archivo);
    }
    
    /**
     * Obtener todos los reportes
     * GET /api/reportes
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener todos los reportes", 
               description = "Obtiene la lista completa de reportes generados")
    public ResponseEntity<ApiResponse<List<Reporte>>> obtenerTodos() {
        List<Reporte> reportes = reporteService.obtenerTodos();
        
        ApiResponse<List<Reporte>> response = ApiResponse.success("Reportes obtenidos", reportes);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener reportes disponibles
     * GET /api/reportes/disponibles
     */
    @GetMapping("/disponibles")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener reportes disponibles", 
               description = "Obtiene los reportes que están disponibles para descarga")
    public ResponseEntity<ApiResponse<List<Reporte>>> obtenerDisponibles() {
        List<Reporte> reportes = reporteService.obtenerDisponibles();
        
        ApiResponse<List<Reporte>> response = ApiResponse.success("Reportes disponibles obtenidos", reportes);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener mis reportes
     * GET /api/reportes/mis-reportes
     */
    @GetMapping("/mis-reportes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener mis reportes", 
               description = "Obtiene los reportes generados por el usuario autenticado")
    public ResponseEntity<ApiResponse<List<Reporte>>> obtenerMisReportes(Authentication authentication) {
        String usuarioId = authentication.getName();
        List<Reporte> reportes = reporteService.obtenerPorUsuario(usuarioId);
        
        ApiResponse<List<Reporte>> response = ApiResponse.success("Mis reportes obtenidos", reportes);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener reporte por ID
     * GET /api/reportes/{id}
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener reporte por ID", 
               description = "Obtiene los datos de un reporte específico")
    public ResponseEntity<ApiResponse<Reporte>> obtenerPorId(
            @Parameter(description = "ID del reporte") @PathVariable String id) {
        Reporte reporte = reporteService.obtenerPorId(id);
        
        ApiResponse<Reporte> response = ApiResponse.success("Reporte encontrado", reporte);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Limpiar reportes expirados (tarea manual)
     * POST /api/reportes/limpiar-expirados
     */
    @PostMapping("/limpiar-expirados")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Limpiar reportes expirados", 
               description = "Elimina los archivos de reportes que han expirado")
    public ResponseEntity<ApiResponse<Void>> limpiarReportesExpirados() {
        reporteService.limpiarReportesExpirados();
        
        ApiResponse<Void> response = ApiResponse.success("Reportes expirados limpiados");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Generar reporte de préstamos activos
     * POST /api/reportes/prestamos-activos
     */
    @PostMapping("/prestamos-activos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Generar reporte de préstamos activos", 
               description = "Genera un reporte específico de préstamos activos")
    public ResponseEntity<ApiResponse<ReporteData>> generarReportePrestamosActivos(Authentication authentication) {
        String usuarioGeneradorId = authentication.getName();
        Reporte reporte = reporteService.generarReporteExcel(TipoReporte.PRESTAMOS_ACTIVOS, null, null, usuarioGeneradorId);
        
        ReporteData reporteData = new ReporteData(reporte.getId(), reporte.getNombreArchivo());
        ApiResponse<ReporteData> response = ApiResponse.success("Reporte generado exitosamente", reporteData);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Generar reporte de reservas pendientes
     * POST /api/reportes/reservas-pendientes
     */
    @PostMapping("/reservas-pendientes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Generar reporte de reservas pendientes", 
               description = "Genera un reporte específico de reservas pendientes")
    public ResponseEntity<ApiResponse<ReporteData>> generarReporteReservasPendientes(Authentication authentication) {
        String usuarioGeneradorId = authentication.getName();
        Reporte reporte = reporteService.generarReporteExcel(TipoReporte.RESERVAS_PENDIENTES, null, null, usuarioGeneradorId);
        
        ReporteData reporteData = new ReporteData(reporte.getId(), reporte.getNombreArchivo());
        ApiResponse<ReporteData> response = ApiResponse.success("Reporte generado exitosamente", reporteData);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Generar reporte de sanciones vigentes
     * POST /api/reportes/sanciones-vigentes
     */
    @PostMapping("/sanciones-vigentes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Generar reporte de sanciones vigentes", 
               description = "Genera un reporte específico de sanciones vigentes")
    public ResponseEntity<ApiResponse<ReporteData>> generarReporteSancionesVigentes(Authentication authentication) {
        String usuarioGeneradorId = authentication.getName();
        Reporte reporte = reporteService.generarReporteExcel(TipoReporte.SANCIONES_VIGENTES, null, null, usuarioGeneradorId);
        
        ReporteData reporteData = new ReporteData(reporte.getId(), reporte.getNombreArchivo());
        ApiResponse<ReporteData> response = ApiResponse.success("Reporte generado exitosamente", reporteData);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Generar reporte de estadísticas mensuales
     * POST /api/reportes/estadisticas-mensuales
     */
    @PostMapping("/estadisticas-mensuales")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Generar reporte de estadísticas mensuales", 
               description = "Genera un reporte de estadísticas para un período específico")
    public ResponseEntity<ApiResponse<ReporteData>> generarReporteEstadisticasMensuales(
            @Parameter(description = "Fecha de inicio del período") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin del período") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            Authentication authentication) {
        
        String usuarioGeneradorId = authentication.getName();
        Reporte reporte = reporteService.generarReporteExcel(TipoReporte.ESTADISTICAS_MENSUALES, fechaInicio, fechaFin, usuarioGeneradorId);
        
        ReporteData reporteData = new ReporteData(reporte.getId(), reporte.getNombreArchivo());
        ApiResponse<ReporteData> response = ApiResponse.success("Reporte generado exitosamente", reporteData);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Clase para datos de reporte según HU012
     */
    public static class ReporteData {
        private String idReporte;
        private String nombreArchivo;
        
        public ReporteData(String idReporte, String nombreArchivo) {
            this.idReporte = idReporte;
            this.nombreArchivo = nombreArchivo;
        }
        
        public String getIdReporte() { return idReporte; }
        public void setIdReporte(String idReporte) { this.idReporte = idReporte; }
        public String getNombreArchivo() { return nombreArchivo; }
        public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    }
}