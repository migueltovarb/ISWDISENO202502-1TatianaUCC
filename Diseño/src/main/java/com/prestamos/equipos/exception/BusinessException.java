package com.prestamos.equipos.exception;

/**
 * Excepción para errores de lógica de negocio
 */
public class BusinessException extends RuntimeException {
    
    private final int status;
    
    public BusinessException(String message) {
        super(message);
        this.status = 400; // Bad Request por defecto
    }
    
    public BusinessException(int status, String message) {
        super(message);
        this.status = status;
    }
    
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.status = 400;
    }
    
    public BusinessException(int status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
    
    public int getStatus() {
        return status;
    }
}