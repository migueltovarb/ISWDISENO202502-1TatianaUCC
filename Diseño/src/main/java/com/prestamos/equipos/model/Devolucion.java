package com.prestamos.equipos.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entidad Devolucion según el modelo conceptual
 * Campos: id, prestamo, fechaHoraDevolucionReal
 */
@Document(collection = "devoluciones")
public class Devolucion {
    
    @Id
    private String id;
    
    private String prestamoId; // Referencia al préstamo que se devuelve
    
    private LocalDateTime fechaHoraDevolucionReal; // Cuándo se realizó la devolución
    
    // Campos adicionales para funcionalidad
    private String responsableDevolucionId; // Encargado que registra la devolución
    
    private String nombreResponsable;
    
    private String estadoEquipoAlDevolver; // Estado del equipo al momento de devolución
    
    private String observaciones;
    
    private Boolean devolucionTardia = false;
    
    private Long diasRetraso = 0L;
    
    public Devolucion() {
        this.fechaHoraDevolucionReal = LocalDateTime.now();
    }
    
    public Devolucion(String prestamoId, String responsableDevolucionId) {
        this();
        this.prestamoId = prestamoId;
        this.responsableDevolucionId = responsableDevolucionId;
    }
    
    // Métodos de negocio
    public void calcularRetraso(LocalDateTime fechaEsperada) {
        if (fechaHoraDevolucionReal.isAfter(fechaEsperada)) {
            this.devolucionTardia = true;
            this.diasRetraso = java.time.Duration.between(fechaEsperada, fechaHoraDevolucionReal).toDays();
        }
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getPrestamoId() {
        return prestamoId;
    }
    
    public void setPrestamoId(String prestamoId) {
        this.prestamoId = prestamoId;
    }
    
    public LocalDateTime getFechaHoraDevolucionReal() {
        return fechaHoraDevolucionReal;
    }
    
    public void setFechaHoraDevolucionReal(LocalDateTime fechaHoraDevolucionReal) {
        this.fechaHoraDevolucionReal = fechaHoraDevolucionReal;
    }
    
    public String getResponsableDevolucionId() {
        return responsableDevolucionId;
    }
    
    public void setResponsableDevolucionId(String responsableDevolucionId) {
        this.responsableDevolucionId = responsableDevolucionId;
    }
    
    public String getNombreResponsable() {
        return nombreResponsable;
    }
    
    public void setNombreResponsable(String nombreResponsable) {
        this.nombreResponsable = nombreResponsable;
    }
    
    public String getEstadoEquipoAlDevolver() {
        return estadoEquipoAlDevolver;
    }
    
    public void setEstadoEquipoAlDevolver(String estadoEquipoAlDevolver) {
        this.estadoEquipoAlDevolver = estadoEquipoAlDevolver;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    public Boolean getDevolucionTardia() {
        return devolucionTardia;
    }
    
    public void setDevolucionTardia(Boolean devolucionTardia) {
        this.devolucionTardia = devolucionTardia;
    }
    
    public Long getDiasRetraso() {
        return diasRetraso;
    }
    
    public void setDiasRetraso(Long diasRetraso) {
        this.diasRetraso = diasRetraso;
    }
}