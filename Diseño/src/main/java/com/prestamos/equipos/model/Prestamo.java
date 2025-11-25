package com.prestamos.equipos.model;

import com.prestamos.equipos.model.enums.EstadoPrestamo;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entidad Prestamo según el modelo conceptual
 * Campos: id, usuario, equipo, fechaHoraPrestamo, fechaHoraDevolucionEsperada, responsable, estadoPrestamo
 */
@Document(collection = "prestamos")
public class Prestamo {
    
    @Id
    private String id;
    
    private String usuarioId; // Referencia al usuario que recibe el préstamo
    
    private String equipoId; // Referencia al equipo prestado
    
    private LocalDateTime fechaHoraPrestamo; // Cuándo se realizó el préstamo
    
    private LocalDateTime fechaHoraDevolucionEsperada; // Cuándo debe devolverse
    
    private String responsableId; // ID del encargado que registra el préstamo
    
    private EstadoPrestamo estadoPrestamo; // Estado actual del préstamo
    
    // Campos adicionales para funcionalidad
    private String reservaId; // Si viene de una reserva
    
    private Integer cantidad = 1;
    
    private String nombreEquipo; // Para facilitar consultas
    
    private String nombreUsuario; // Para facilitar consultas
    
    private String nombreResponsable; // Para facilitar consultas
    
    private String observaciones;
    
    private LocalDateTime fechaUltimaActualizacion;
    
    public Prestamo() {
        this.fechaHoraPrestamo = LocalDateTime.now();
        this.estadoPrestamo = EstadoPrestamo.ACTIVO;
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }
    
    public Prestamo(String usuarioId, String equipoId, String responsableId, 
                   LocalDateTime fechaDevolucionEsperada) {
        this();
        this.usuarioId = usuarioId;
        this.equipoId = equipoId;
        this.responsableId = responsableId;
        this.fechaHoraDevolucionEsperada = fechaDevolucionEsperada;
    }
    
    // Métodos de negocio
    public boolean estaAtrasado() {
        return estadoPrestamo == EstadoPrestamo.ACTIVO && 
               LocalDateTime.now().isAfter(fechaHoraDevolucionEsperada);
    }
    
    public boolean puedeSerDevuelto() {
        return estadoPrestamo == EstadoPrestamo.ACTIVO || estadoPrestamo == EstadoPrestamo.ATRASADO;
    }
    
    public long getDiasRetraso() {
        if (!estaAtrasado()) return 0;
        return java.time.Duration.between(fechaHoraDevolucionEsperada, LocalDateTime.now()).toDays();
    }
    
    public void marcarComoAtrasado() {
        if (estaAtrasado() && estadoPrestamo == EstadoPrestamo.ACTIVO) {
            this.estadoPrestamo = EstadoPrestamo.ATRASADO;
            this.fechaUltimaActualizacion = LocalDateTime.now();
        }
    }
    
    public void marcarComoDevuelto() {
        if (!puedeSerDevuelto()) {
            throw new IllegalStateException("El préstamo no puede ser devuelto en su estado actual");
        }
        this.estadoPrestamo = EstadoPrestamo.DEVUELTO;
        this.fechaUltimaActualizacion = LocalDateTime.now();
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
    
    public String getEquipoId() {
        return equipoId;
    }
    
    public void setEquipoId(String equipoId) {
        this.equipoId = equipoId;
    }
    
    public LocalDateTime getFechaHoraPrestamo() {
        return fechaHoraPrestamo;
    }
    
    public void setFechaHoraPrestamo(LocalDateTime fechaHoraPrestamo) {
        this.fechaHoraPrestamo = fechaHoraPrestamo;
    }
    
    public LocalDateTime getFechaHoraDevolucionEsperada() {
        return fechaHoraDevolucionEsperada;
    }
    
    public void setFechaHoraDevolucionEsperada(LocalDateTime fechaHoraDevolucionEsperada) {
        this.fechaHoraDevolucionEsperada = fechaHoraDevolucionEsperada;
    }
    
    public String getResponsableId() {
        return responsableId;
    }
    
    public void setResponsableId(String responsableId) {
        this.responsableId = responsableId;
    }
    
    public EstadoPrestamo getEstadoPrestamo() {
        return estadoPrestamo;
    }
    
    public void setEstadoPrestamo(EstadoPrestamo estadoPrestamo) {
        this.estadoPrestamo = estadoPrestamo;
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }
    
    public String getReservaId() {
        return reservaId;
    }
    
    public void setReservaId(String reservaId) {
        this.reservaId = reservaId;
    }
    
    public Integer getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
    
    public String getNombreEquipo() {
        return nombreEquipo;
    }
    
    public void setNombreEquipo(String nombreEquipo) {
        this.nombreEquipo = nombreEquipo;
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
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    public LocalDateTime getFechaUltimaActualizacion() {
        return fechaUltimaActualizacion;
    }
    
    public void setFechaUltimaActualizacion(LocalDateTime fechaUltimaActualizacion) {
        this.fechaUltimaActualizacion = fechaUltimaActualizacion;
    }
}
