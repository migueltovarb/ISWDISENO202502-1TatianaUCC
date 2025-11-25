package com.prestamos.equipos.model;

import com.prestamos.equipos.model.enums.EstadoReserva;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entidad Reserva según el modelo conceptual
 * Campos: id, usuario, equipo, fechaReserva, fechaRetiro, estadoReserva
 */
@Document(collection = "reservas")
public class Reserva {
    
    @Id
    private String id;
    
    private String usuarioId; // Referencia al usuario que hace la reserva
    
    private String equipoId; // Referencia al equipo reservado
    
    private LocalDateTime fechaReserva; // Cuándo se hizo la reserva
    
    private LocalDateTime fechaRetiro; // Cuándo planea retirar el equipo
    
    private EstadoReserva estadoReserva; // Estado actual de la reserva
    
    // Campos adicionales para funcionalidad
    private Integer cantidad = 1;
    
    private String nombreEquipo; // Para facilitar consultas
    
    private String nombreUsuario; // Para facilitar consultas
    
    private LocalDateTime fechaExpiracion; // Cuándo expira la reserva
    
    private String observaciones;
    
    public Reserva() {
        this.fechaReserva = LocalDateTime.now();
        this.estadoReserva = EstadoReserva.PENDIENTE;
    }
    
    public Reserva(String usuarioId, String equipoId, LocalDateTime fechaRetiro) {
        this();
        this.usuarioId = usuarioId;
        this.equipoId = equipoId;
        this.fechaRetiro = fechaRetiro;
        // La reserva expira 24 horas después de la fecha de retiro planificada
        this.fechaExpiracion = fechaRetiro.plusDays(1);
    }
    
    // Métodos de negocio
    public boolean puedeSerCancelada() {
        return estadoReserva == EstadoReserva.PENDIENTE;
    }
    
    public boolean estaExpirada() {
        return LocalDateTime.now().isAfter(fechaExpiracion) && 
               estadoReserva == EstadoReserva.PENDIENTE;
    }
    
    public boolean puedeConvertirseEnPrestamo() {
        return estadoReserva == EstadoReserva.PENDIENTE && !estaExpirada();
    }
    
    public void cancelar() {
        if (!puedeSerCancelada()) {
            throw new IllegalStateException("No se puede cancelar, el equipo ya fue retirado");
        }
        this.estadoReserva = EstadoReserva.CANCELADA;
    }
    
    public void convertirEnPrestamo() {
        if (!puedeConvertirseEnPrestamo()) {
            throw new IllegalStateException("La reserva no puede convertirse en préstamo");
        }
        this.estadoReserva = EstadoReserva.CONVERTIDA;
    }
    
    public void marcarComoExpirada() {
        if (estaExpirada()) {
            this.estadoReserva = EstadoReserva.EXPIRADA;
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
    
    public String getEquipoId() {
        return equipoId;
    }
    
    public void setEquipoId(String equipoId) {
        this.equipoId = equipoId;
    }
    
    public LocalDateTime getFechaReserva() {
        return fechaReserva;
    }
    
    public void setFechaReserva(LocalDateTime fechaReserva) {
        this.fechaReserva = fechaReserva;
    }
    
    public LocalDateTime getFechaRetiro() {
        return fechaRetiro;
    }
    
    public void setFechaRetiro(LocalDateTime fechaRetiro) {
        this.fechaRetiro = fechaRetiro;
    }
    
    public EstadoReserva getEstadoReserva() {
        return estadoReserva;
    }
    
    public void setEstadoReserva(EstadoReserva estadoReserva) {
        this.estadoReserva = estadoReserva;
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
    
    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }
    
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
