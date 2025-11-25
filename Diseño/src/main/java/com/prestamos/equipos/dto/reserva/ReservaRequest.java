package com.prestamos.equipos.dto.reserva;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public class ReservaRequest {
    
    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDateTime fechaInicioPrestamo;
    
    @NotNull(message = "La fecha de fin es obligatoria")
    private LocalDateTime fechaFinPrestamo;
    
    @NotEmpty(message = "Debe incluir al menos un equipo")
    private List<ItemReservaRequest> items;
    
    public ReservaRequest() {
    }
    
    public LocalDateTime getFechaInicioPrestamo() {
        return fechaInicioPrestamo;
    }
    
    public void setFechaInicioPrestamo(LocalDateTime fechaInicioPrestamo) {
        this.fechaInicioPrestamo = fechaInicioPrestamo;
    }
    
    public LocalDateTime getFechaFinPrestamo() {
        return fechaFinPrestamo;
    }
    
    public void setFechaFinPrestamo(LocalDateTime fechaFinPrestamo) {
        this.fechaFinPrestamo = fechaFinPrestamo;
    }
    
    public List<ItemReservaRequest> getItems() {
        return items;
    }
    
    public void setItems(List<ItemReservaRequest> items) {
        this.items = items;
    }
    
    public static class ItemReservaRequest {
        @NotNull(message = "El ID del equipo es obligatorio")
        private String equipoId;
        
        @NotNull(message = "La cantidad es obligatoria")
        private Integer cantidad;
        
        public ItemReservaRequest() {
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
    }
}
