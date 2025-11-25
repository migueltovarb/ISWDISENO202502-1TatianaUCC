package com.prestamos.equipos.model;

import com.prestamos.equipos.model.enums.RolUsuario;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Usuario según el modelo conceptual
 * Campos: id, nombre, correoInstitucional, contraseñaCifrada, rol, estado, historial
 */
@Document(collection = "usuarios")
public class Usuario {
    
    @Id
    private String id;
    
    private String nombre;
    
    @Indexed(unique = true)
    private String correoInstitucional;
    
    private String contraseñaCifrada;
    
    private RolUsuario rol;
    
    private Boolean estado; // true = activo, false = inactivo
    
    private LocalDateTime fechaRegistro;
    
    private LocalDateTime ultimoAcceso;
    
    // Historial de actividades del usuario (según modelo conceptual)
    private List<HistorialItem> historial = new ArrayList<>();
    
    // Campos adicionales para funcionalidad
    private Boolean sancionado = false;
    
    private LocalDateTime fechaFinSancion;
    
    private Integer prestamosActivos = 0;
    
    public Usuario() {
        this.estado = true;
        this.fechaRegistro = LocalDateTime.now();
        this.historial = new ArrayList<>();
    }
    
    public Usuario(String nombre, String correoInstitucional, String contraseñaCifrada, RolUsuario rol) {
        this();
        this.nombre = nombre;
        this.correoInstitucional = correoInstitucional;
        this.contraseñaCifrada = contraseñaCifrada;
        this.rol = rol;
    }
    
    // Métodos de negocio
    public boolean estaSancionado() {
        if (!sancionado) return false;
        if (fechaFinSancion == null) return true;
        return LocalDateTime.now().isBefore(fechaFinSancion);
    }
    
    public boolean puedeRealizarPrestamo(int limitePrestamos) {
        return estado && !estaSancionado() && prestamosActivos < limitePrestamos;
    }
    
    public void agregarAlHistorial(String accion, String detalle) {
        historial.add(new HistorialItem(accion, detalle, LocalDateTime.now()));
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getCorreoInstitucional() {
        return correoInstitucional;
    }
    
    public void setCorreoInstitucional(String correoInstitucional) {
        this.correoInstitucional = correoInstitucional;
    }
    
    public String getContraseñaCifrada() {
        return contraseñaCifrada;
    }
    
    public void setContraseñaCifrada(String contraseñaCifrada) {
        this.contraseñaCifrada = contraseñaCifrada;
    }
    
    public RolUsuario getRol() {
        return rol;
    }
    
    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }
    
    public Boolean getEstado() {
        return estado;
    }
    
    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
    
    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
    
    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
    
    public LocalDateTime getUltimoAcceso() {
        return ultimoAcceso;
    }
    
    public void setUltimoAcceso(LocalDateTime ultimoAcceso) {
        this.ultimoAcceso = ultimoAcceso;
    }
    
    public List<HistorialItem> getHistorial() {
        return historial;
    }
    
    public void setHistorial(List<HistorialItem> historial) {
        this.historial = historial;
    }
    
    public Boolean getSancionado() {
        return sancionado;
    }
    
    public void setSancionado(Boolean sancionado) {
        this.sancionado = sancionado;
    }
    
    public LocalDateTime getFechaFinSancion() {
        return fechaFinSancion;
    }
    
    public void setFechaFinSancion(LocalDateTime fechaFinSancion) {
        this.fechaFinSancion = fechaFinSancion;
    }
    
    public Integer getPrestamosActivos() {
        return prestamosActivos;
    }
    
    public void setPrestamosActivos(Integer prestamosActivos) {
        this.prestamosActivos = prestamosActivos;
    }
    
    /**
     * Clase interna para items del historial del usuario
     */
    public static class HistorialItem {
        private String accion;
        private String detalle;
        private LocalDateTime fecha;
        
        public HistorialItem() {}
        
        public HistorialItem(String accion, String detalle, LocalDateTime fecha) {
            this.accion = accion;
            this.detalle = detalle;
            this.fecha = fecha;
        }
        
        public String getAccion() {
            return accion;
        }
        
        public void setAccion(String accion) {
            this.accion = accion;
        }
        
        public String getDetalle() {
            return detalle;
        }
        
        public void setDetalle(String detalle) {
            this.detalle = detalle;
        }
        
        public LocalDateTime getFecha() {
            return fecha;
        }
        
        public void setFecha(LocalDateTime fecha) {
            this.fecha = fecha;
        }
    }
}
