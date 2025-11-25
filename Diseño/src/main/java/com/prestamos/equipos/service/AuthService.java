package com.prestamos.equipos.service;

import com.prestamos.equipos.config.AppConfig;
import com.prestamos.equipos.dto.auth.AuthResponse;
import com.prestamos.equipos.dto.auth.LoginRequest;
import com.prestamos.equipos.dto.auth.RegisterRequest;
import com.prestamos.equipos.exception.BusinessException;
import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.model.enums.RolUsuario;
import com.prestamos.equipos.repository.UsuarioRepository;
import com.prestamos.equipos.security.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
public class AuthService {
    
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AppConfig.InstitutionalProperties institutionalProperties;
    
    public AuthService(UsuarioRepository usuarioRepository, 
                      PasswordEncoder passwordEncoder, 
                      JwtUtil jwtUtil,
                      AppConfig.InstitutionalProperties institutionalProperties) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.institutionalProperties = institutionalProperties;
    }
    
    public AuthResponse register(RegisterRequest request) {
        if (!request.getCorreoInstitucional().endsWith(institutionalProperties.getEmailDomain())) {
            throw new BusinessException(400, "Debe ingresar un correo institucional válido");
        }
        
        if (usuarioRepository.existsByCorreoInstitucional(request.getCorreoInstitucional())) {
            throw new BusinessException(400, "Usuario ya registrado");
        }
        
        // Validación de contraseña (HU001 - Criterio 3)
        if (request.getPassword().length() < 8) {
            throw new BusinessException(400, "La contraseña debe tener al menos 8 caracteres");
        }
        
        // Crear usuario
        Usuario usuario = new Usuario(
            request.getNombre(),
            request.getCorreoInstitucional(),
            passwordEncoder.encode(request.getPassword()), // Cifrado de contraseña
            request.getRol() != null ? request.getRol() : RolUsuario.ESTUDIANTE
        );
        
        // Agregar al historial
        usuario.agregarAlHistorial("REGISTRO", "Usuario registrado en el sistema");
        
        usuario = usuarioRepository.save(usuario);
        
        // Generar token JWT
        String token = jwtUtil.generateToken(
            usuario.getId(), 
            usuario.getCorreoInstitucional(), 
            usuario.getRol().name()
        );
        
        return new AuthResponse(
            token,
            usuario.getId(),
            usuario.getNombre(),
            usuario.getCorreoInstitucional(),
            usuario.getRol()
        );
    }
    
    /**
     * HU001 - Inicio de sesión con validaciones específicas
     */
    public AuthResponse login(LoginRequest request) {
        // Buscar usuario por correo institucional
        Usuario usuario = usuarioRepository.findByCorreoInstitucional(request.getCorreoInstitucional())
            .orElseThrow(() -> new BadCredentialsException("Credenciales incorrectas"));
        
        // Validar contraseña
        if (!passwordEncoder.matches(request.getPassword(), usuario.getContraseñaCifrada())) {
            throw new BadCredentialsException("Credenciales incorrectas");
        }
        
        // Validar que el usuario esté activo
        if (!usuario.getEstado()) {
            throw new BusinessException(403, "Usuario inactivo");
        }
        
        // Actualizar último acceso
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuario.agregarAlHistorial("LOGIN", "Inicio de sesión exitoso");
        usuarioRepository.save(usuario);
        
        // Generar token JWT
        String token = jwtUtil.generateToken(
            usuario.getId(),
            usuario.getCorreoInstitucional(),
            usuario.getRol().name()
        );
        
        return new AuthResponse(
            token,
            usuario.getId(),
            usuario.getNombre(),
            usuario.getCorreoInstitucional(),
            usuario.getRol()
        );
    }
    
    /**
     * Validar si un usuario puede realizar operaciones (no sancionado)
     */
    public void validarUsuarioActivo(String usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new BusinessException(404, "Usuario no encontrado"));
        
        if (!usuario.getEstado()) {
            throw new BusinessException(403, "Usuario inactivo");
        }
        
        if (usuario.estaSancionado()) {
            throw new BusinessException(403, "Usuario sancionado hasta: " + usuario.getFechaFinSancion());
        }
    }
}
