package com.prestamos.equipos.exception;

/**
 * Excepción para recursos no encontrados (404)
 */
public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static ResourceNotFoundException usuario(String id) {
        return new ResourceNotFoundException("Usuario no encontrado con ID: " + id);
    }
    
    public static ResourceNotFoundException equipo(String id) {
        return new ResourceNotFoundException("Equipo no encontrado con ID: " + id);
    }
    
    public static ResourceNotFoundException prestamo(String id) {
        return new ResourceNotFoundException("Préstamo no encontrado con ID: " + id);
    }
    
    public static ResourceNotFoundException reserva(String id) {
        return new ResourceNotFoundException("Reserva no encontrada con ID: " + id);
    }
    
    public static ResourceNotFoundException sancion(String id) {
        return new ResourceNotFoundException("Sanción no encontrada con ID: " + id);
    }
}