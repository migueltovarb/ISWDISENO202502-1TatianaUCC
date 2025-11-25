package com.prestamos.equipos.dto.prestamo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public class PrestamoRequest {
    
    @NotNull(message = "El ID del usuario es obligatorio")
    private String usuarioId;
    
    private String reservaId;
    
    @NotNull(message = "La fecha de devolución esperada es obligatoria")
    private LocalDateTime fechaDevolucionEsperada;
    
    @NotEmpty(message = "Debe incluir al menos un equipo")
    private List<ItemPrestamoRequest> items;
    
    private String observaciones;
    
    public PrestamoRequest() {
    }
    
    public String getUsuarioId() {
        return usuarioId;
    }
    
    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId;
    }
    
    public String getReservaId() {
        return reservaId;
    }
    
    public void setReservaId(String reservaId) {
        this.reservaId = reservaId;
    }
    
    public LocalDateTime getFechaDevolucionEsperada() {
        return fechaDevolucionEsperada;
    }
    
    public void setFechaDevolucionEsperada(LocalDateTime fechaDevolucionEsperada) {
        this.fechaDevolucionEsperada = fechaDevolucionEsperada;
    }
    
    public List<ItemPrestamoRequest> getItems() {
        return items;
    }
    
    public void setItems(List<ItemPrestamoRequest> items) {
        this.items = items;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    public static class ItemPrestamoRequest {
        @NotNull
        private String equipoId;
        
        @NotNull
        private Integer cantidad;
        
        private String estadoAlPrestar;
        
        public ItemPrestamoRequest() {
        }
        
        public String getEquipoId() {
            return equipoId;
        }
        
        public void setEquipoId(String equipoId) {
            this.equipoId = equipoId;
        }
        
        public Integer getCantidad() {
            return cantidad;
        }
        
        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
        }
        
        public String getEstadoAlPrestar() {
            return estadoAlPrestar;
        }
        
        public void setEstadoAlPrestar(String estadoAlPrestar) {
            this.estadoAlPrestar = estadoAlPrestar;
        }
    }
}
