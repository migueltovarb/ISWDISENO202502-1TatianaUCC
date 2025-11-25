package com.prestamos.equipos.model;

import com.prestamos.equipos.model.enums.TipoReporte;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Entidad Reporte según el modelo conceptual
 * Campos: id, tipoReporte, rangoFechas, fechaGeneracion
 */
@Document(collection = "reportes")
public class Reporte {
    
    @Id
    private String id;
    
    private TipoReporte tipoReporte; // Tipo de reporte generado
    
    private LocalDateTime fechaInicio; // Inicio del rango de fechas
    
    private LocalDateTime fechaFin; // Fin del rango de fechas
    
    private LocalDateTime fechaGeneracion; // Cuándo se generó el reporte
    
    // Campos adicionales para funcionalidad
    private String usuarioGeneradorId; // Quien generó el reporte
    
    private String nombreUsuarioGenerador;
    
    private String nombreArchivo; // Nombre del archivo generado
    
    private String rutaArchivo; // Ruta donde se guardó el archivo
    
    private String formatoArchivo; // PDF, EXCEL, etc.
    
    private Long tamañoArchivo; // Tamaño en bytes
    
    private Integer totalRegistros; // Cantidad de registros incluidos
    
    private Map<String, Object> parametros; // Parámetros adicionales del reporte
    
    private Map<String, Object> estadisticas; // Estadísticas calculadas
    
    private String descripcion;
    
    private Boolean disponible = true; // Si el archivo está disponible para descarga
    
    private LocalDateTime fechaExpiracion; // Cuándo expira el archivo
    
    public Reporte() {
        this.fechaGeneracion = LocalDateTime.now();
        // Los reportes expiran después de 30 días
        this.fechaExpiracion = fechaGeneracion.plusDays(30);
    }
    
    public Reporte(TipoReporte tipoReporte, LocalDateTime fechaInicio, 
                  LocalDateTime fechaFin, String usuarioGeneradorId) {
        this();
        this.tipoReporte = tipoReporte;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.usuarioGeneradorId = usuarioGeneradorId;
    }
    
    // Métodos de negocio
    public boolean estaExpirado() {
        return LocalDateTime.now().isAfter(fechaExpiracion);
    }
    
    public void marcarComoNoDisponible() {
        this.disponible = false;
    }
    
    public String getRangoFechasTexto() {
        if (fechaInicio == null || fechaFin == null) {
            return "Sin rango específico";
        }
        return String.format("Del %s al %s", 
            fechaInicio.toLocalDate(), 
            fechaFin.toLocalDate());
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public TipoReporte getTipoReporte() {
        return tipoReporte;
    }
    
    public void setTipoReporte(TipoReporte tipoReporte) {
        this.tipoReporte = tipoReporte;
    }
    
    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }
    
    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }
    
    public LocalDateTime getFechaFin() {
        return fechaFin;
    }
    
    public void setFechaFin(LocalDateTime fechaFin) {
        this.fechaFin = fechaFin;
    }
    
    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }
    
    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }
    
    public String getUsuarioGeneradorId() {
        return usuarioGeneradorId;
    }
    
    public void setUsuarioGeneradorId(String usuarioGeneradorId) {
        this.usuarioGeneradorId = usuarioGeneradorId;
    }
    
    public String getNombreUsuarioGenerador() {
        return nombreUsuarioGenerador;
    }
    
    public void setNombreUsuarioGenerador(String nombreUsuarioGenerador) {
        this.nombreUsuarioGenerador = nombreUsuarioGenerador;
    }
    
    public String getNombreArchivo() {
        return nombreArchivo;
    }
    
    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }
    
    public String getRutaArchivo() {
        return rutaArchivo;
    }
    
    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }
    
    public String getFormatoArchivo() {
        return formatoArchivo;
    }
    
    public void setFormatoArchivo(String formatoArchivo) {
        this.formatoArchivo = formatoArchivo;
    }
    
    public Long getTamañoArchivo() {
        return tamañoArchivo;
    }
    
    public void setTamañoArchivo(Long tamañoArchivo) {
        this.tamañoArchivo = tamañoArchivo;
    }
    
    public Integer getTotalRegistros() {
        return totalRegistros;
    }
    
    public void setTotalRegistros(Integer totalRegistros) {
        this.totalRegistros = totalRegistros;
    }
    
    public Map<String, Object> getParametros() {
        return parametros;
    }
    
    public void setParametros(Map<String, Object> parametros) {
        this.parametros = parametros;
    }
    
    public Map<String, Object> getEstadisticas() {
        return estadisticas;
    }
    
    public void setEstadisticas(Map<String, Object> estadisticas) {
        this.estadisticas = estadisticas;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public Boolean getDisponible() {
        return disponible;
    }
    
    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }
    
    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }
    
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }
}