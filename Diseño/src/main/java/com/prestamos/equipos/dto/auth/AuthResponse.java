package com.prestamos.equipos.dto.auth;

import com.prestamos.equipos.model.enums.RolUsuario;

public class AuthResponse {
    private String token;
    private String id;
    private String nombre;
    private String correoInstitucional;
    private RolUsuario rol;
    
    public AuthResponse() {
    }
    
    public AuthResponse(String token, String id, String nombre, String correoInstitucional, RolUsuario rol) {
        this.token = token;
        this.id = id;
        this.nombre = nombre;
        this.correoInstitucional = correoInstitucional;
        this.rol = rol;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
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
    
    public RolUsuario getRol() {
        return rol;
    }
    
    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }
}
