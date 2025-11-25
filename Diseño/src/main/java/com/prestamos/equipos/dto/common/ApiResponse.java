package com.prestamos.equipos.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO estándar para todas las respuestas de la API
 * Coincide exactamente con los mensajes JSON especificados en las HU
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Respuesta estándar de la API")
public class ApiResponse<T> {
    
    @Schema(description = "Código de estado HTTP", example = "200")
    private int status;
    
    @Schema(description = "Mensaje descriptivo", example = "Operación exitosa")
    private String message;
    
    @Schema(description = "Datos de respuesta (opcional)")
    private T data;
    
    // Constructores
    public ApiResponse() {}
    
    public ApiResponse(int status, String message) {
        this.status = status;
        this.message = message;
    }
    
    public ApiResponse(int status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }
    
    // Métodos estáticos para respuestas comunes
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(200, message);
    }
    
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(200, message, data);
    }
    
    public static <T> ApiResponse<T> error(int status, String message) {
        return new ApiResponse<>(status, message);
    }
    
    public static <T> ApiResponse<T> badRequest(String message) {
        return new ApiResponse<>(400, message);
    }
    
    public static <T> ApiResponse<T> unauthorized(String message) {
        return new ApiResponse<>(401, message);
    }
    
    public static <T> ApiResponse<T> forbidden(String message) {
        return new ApiResponse<>(403, message);
    }
    
    public static <T> ApiResponse<T> notFound(String message) {
        return new ApiResponse<>(404, message);
    }
    
    // Getters y Setters
    public int getStatus() {
        return status;
    }
    
    public void setStatus(int status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
}