package com.prestamos.equipos.dto.prestamo;

import java.util.List;

public class DevolucionRequest {
    
    private String observaciones;
    private List<ItemDevolucion> items;
    
    public DevolucionRequest() {
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    public List<ItemDevolucion> getItems() {
        return items;
    }
    
    public void setItems(List<ItemDevolucion> items) {
        this.items = items;
    }
    
    public static class ItemDevolucion {
        private String equipoId;
        private String estadoAlDevolver;
        
        public ItemDevolucion() {
        }
        
        public String getEquipoId() {
            return equipoId;
        }
        
        public void setEquipoId(String equipoId) {
            this.equipoId = equipoId;
        }
        
        public String getEstadoAlDevolver() {
            return estadoAlDevolver;
        }
        
        public void setEstadoAlDevolver(String estadoAlDevolver) {
            this.estadoAlDevolver = estadoAlDevolver;
        }
    }
}
