package com.prestamos.equipos.dto.auth;

import com.prestamos.equipos.model.enums.RolUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    
    @NotBlank(message = "El correo institucional es obligatorio")
    @Email(message = "Correo institucional inválido")
    private String correoInstitucional;
    
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;
    
    // Campo opcional para especificar el rol (por defecto ESTUDIANTE)
    private RolUsuario rol;
    
    public RegisterRequest() {
    }
    
    public RegisterRequest(String nombre, String correoInstitucional, String password) {
        this.nombre = nombre;
        this.correoInstitucional = correoInstitucional;
        this.password = password;
    }
    
    public RegisterRequest(String nombre, String correoInstitucional, String password, RolUsuario rol) {
        this.nombre = nombre;
        this.correoInstitucional = correoInstitucional;
        this.password = password;
        this.rol = rol;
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
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public RolUsuario getRol() {
        return rol;
    }
    
    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }
}
