package com.prestamos.equipos.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
    
    @NotBlank(message = "El correo institucional es obligatorio")
    @Email(message = "Correo institucional inválido")
    private String correoInstitucional;
    
    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
    
    public LoginRequest() {
    }
    
    public LoginRequest(String correoInstitucional, String password) {
        this.correoInstitucional = correoInstitucional;
        this.password = password;
    }
    
    public String getCorreoInstitucional() {
        return correoInstitucional;
    }
    
    public void setCorreoInstitucional(String correoInstitucional) {
        this.correoInstitucional = correoInstitucional;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
}
