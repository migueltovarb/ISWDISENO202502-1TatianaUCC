package com.prestamos.equipos.model;

import com.prestamos.equipos.model.enums.EstadoEquipo;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entidad EquipoDeportivo según el modelo conceptual
 * Campos: id, codigoUnico, nombre, descripcion, estadoEquipo, cantidadTotal, cantidadDisponible
 */
@Document(collection = "equipos")
public class EquipoDeportivo {
    
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String codigoUnico; // Campo principal según modelo conceptual (HU004)
    
    private String nombre;
    
    private String descripcion;
    
    private EstadoEquipo estadoEquipo; // Renombrado según modelo conceptual
    
    private Integer cantidadTotal;
    
    private Integer cantidadDisponible;
    
    // Campos adicionales para funcionalidad
    private String categoria;
    
    private String ubicacion;
    
    private String imagenUrl;
    
    private LocalDateTime fechaRegistro;
    
    private LocalDateTime fechaUltimaActualizacion;
    
    public EquipoDeportivo() {
        this.fechaRegistro = LocalDateTime.now();
        this.fechaUltimaActualizacion = LocalDateTime.now();
        this.estadoEquipo = EstadoEquipo.DISPONIBLE;
    }
    
    public EquipoDeportivo(String codigoUnico, String nombre, String descripcion, 
                          Integer cantidadTotal) {
        this();
        this.codigoUnico = codigoUnico;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.cantidadTotal = cantidadTotal;
        this.cantidadDisponible = cantidadTotal;
    }
    
    // Métodos de negocio
    public boolean estaDisponible() {
        return estadoEquipo == EstadoEquipo.DISPONIBLE && cantidadDisponible > 0;
    }
    
    public boolean puedePrestar(int cantidad) {
        return estaDisponible() && cantidadDisponible >= cantidad;
    }
    
    public void prestar(int cantidad) {
        if (!puedePrestar(cantidad)) {
            throw new IllegalStateException("No se puede prestar la cantidad solicitada");
        }
        this.cantidadDisponible -= cantidad;
        this.fechaUltimaActualizacion = LocalDateTime.now();
        
        if (this.cantidadDisponible == 0) {
            this.estadoEquipo = EstadoEquipo.PRESTADO;
        }
    }
    
    public void devolver(int cantidad) {
        this.cantidadDisponible += cantidad;
        this.fechaUltimaActualizacion = LocalDateTime.now();
        
        if (this.cantidadDisponible > 0 && this.estadoEquipo == EstadoEquipo.PRESTADO) {
            this.estadoEquipo = EstadoEquipo.DISPONIBLE;
        }
        
        // Validar que no exceda el total
        if (this.cantidadDisponible > this.cantidadTotal) {
            this.cantidadDisponible = this.cantidadTotal;
        }
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getCodigoUnico() {
        return codigoUnico;
    }
    
    public void setCodigoUnico(String codigoUnico) {
        this.codigoUnico = codigoUnico;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public EstadoEquipo getEstadoEquipo() {
        return estadoEquipo;
    }
    
    public void setEstadoEquipo(EstadoEquipo estadoEquipo) {
        this.estadoEquipo = estadoEquipo;
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }
    
    public Integer getCantidadTotal() {
        return cantidadTotal;
    }
    
    public void setCantidadTotal(Integer cantidadTotal) {
        this.cantidadTotal = cantidadTotal;
    }
    
    public Integer getCantidadDisponible() {
        return cantidadDisponible;
    }
    
    public void setCantidadDisponible(Integer cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }
    
    public String getCategoria() {
        return categoria;
    }
    
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
    
    public String getUbicacion() {
        return ubicacion;
    }
    
    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }
    
    public String getImagenUrl() {
        return imagenUrl;
    }
    
    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
    
    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
    
    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
    
    public LocalDateTime getFechaUltimaActualizacion() {
        return fechaUltimaActualizacion;
    }
    
    public void setFechaUltimaActualizacion(LocalDateTime fechaUltimaActualizacion) {
        this.fechaUltimaActualizacion = fechaUltimaActualizacion;
    }
}
