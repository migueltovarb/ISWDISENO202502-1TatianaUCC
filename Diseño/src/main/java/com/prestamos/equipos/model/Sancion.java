package com.prestamos.equipos.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entidad Sancion según el modelo conceptual
 * Campos: id, usuario, motivo, fechaInicio, fechaFin
 */
@Document(collection = "sanciones")
public class Sancion {
    
    @Id
    private String id;
    
    private String usuarioId; // Usuario sancionado
    
    private String motivo; // Motivo de la sanción
    
    private LocalDateTime fechaInicio; // Cuándo inicia la sanción
    
    private LocalDateTime fechaFin; // Cuándo termina la sanción
    
    // Campos adicionales para funcionalidad
    private String prestamoId; // Préstamo que originó la sanción (si aplica)
    
    private String responsableId; // Quien aplicó la sanción
    
    private String nombreUsuario;
    
    private String nombreResponsable;
    
    private Boolean activa = true;
    
    private Integer diasSancion;
    
    private String observaciones;
    
    private LocalDateTime fechaCreacion;
    
    public Sancion() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaInicio = LocalDateTime.now();
        this.activa = true;
    }
    
    public Sancion(String usuarioId, String motivo, Integer diasSancion, String responsableId) {
        this();
        this.usuarioId = usuarioId;
        this.motivo = motivo;
        this.diasSancion = diasSancion;
        this.responsableId = responsableId;
        this.fechaFin = fechaInicio.plusDays(diasSancion);
    }
    
    // Métodos de negocio
    public boolean estaVigente() {
        return activa && LocalDateTime.now().isBefore(fechaFin);
    }
    
    public boolean haExpirado() {
        return LocalDateTime.now().isAfter(fechaFin);
    }
    
    public long getDiasRestantes() {
        if (!estaVigente()) return 0;
        return java.time.Duration.between(LocalDateTime.now(), fechaFin).toDays();
    }
    
    public void finalizar() {
        this.activa = false;
        this.fechaFin = LocalDateTime.now();
    }
    
    public void extender(int diasAdicionales) {
        if (estaVigente()) {
            this.fechaFin = this.fechaFin.plusDays(diasAdicionales);
            this.diasSancion += diasAdicionales;
        }
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUsuarioId() {
        return usuarioId;
    }
    
    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId;
    }
    
    public String getMotivo() {
        return motivo;
    }
    
    public void setMotivo(String motivo) {
        this.motivo = motivo;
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
    
    public String getPrestamoId() {
        return prestamoId;
    }
    
    public void setPrestamoId(String prestamoId) {
        this.prestamoId = prestamoId;
    }
    
    public String getResponsableId() {
        return responsableId;
    }
    
    public void setResponsableId(String responsableId) {
        this.responsableId = responsableId;
    }
    
    public String getNombreUsuario() {
        return nombreUsuario;
    }
    
    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }
    
    public String getNombreResponsable() {
        return nombreResponsable;
    }
    
    public void setNombreResponsable(String nombreResponsable) {
        this.nombreResponsable = nombreResponsable;
    }
    
    public Boolean getActiva() {
        return activa;
    }
    
    public void setActiva(Boolean activa) {
        this.activa = activa;
    }
    
    public Integer getDiasSancion() {
        return diasSancion;
    }
    
    public void setDiasSancion(Integer diasSancion) {
        this.diasSancion = diasSancion;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}