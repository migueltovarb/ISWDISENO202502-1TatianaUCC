package com.prestamos.equipos.service;

import com.prestamos.equipos.config.AppConfig;
import com.prestamos.equipos.exception.BusinessException;
import com.prestamos.equipos.exception.ResourceNotFoundException;
import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.model.enums.RolUsuario;
import com.prestamos.equipos.repository.PrestamoRepository;
import com.prestamos.equipos.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de usuarios que implementa HU002 y HU003
 * Administración de usuarios e historial
 */
@Service
public class UsuarioService {
    
    private final UsuarioRepository usuarioRepository;
    private final PrestamoRepository prestamoRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppConfig.InstitutionalProperties institutionalProperties;
    
    public UsuarioService(UsuarioRepository usuarioRepository,
                         PrestamoRepository prestamoRepository,
                         PasswordEncoder passwordEncoder,
                         AppConfig.InstitutionalProperties institutionalProperties) {
        this.usuarioRepository = usuarioRepository;
        this.prestamoRepository = prestamoRepository;
        this.passwordEncoder = passwordEncoder;
        this.institutionalProperties = institutionalProperties;
    }
    
    /**
     * HU002 - Listar todos los usuarios (solo administradores)
     */
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }
    
    /**
     * HU002 - Obtener usuario por ID
     */
    public Usuario obtenerPorId(String id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.usuario(id));
    }
    
    /**
     * HU002 - Crear usuario (por administrador)
     */
    public Usuario crear(Usuario nuevoUsuario) {
        // Validar correo institucional
        if (!nuevoUsuario.getCorreoInstitucional().endsWith(institutionalProperties.getEmailDomain())) {
            throw new BusinessException(400, "Debe ingresar un correo institucional válido");
        }
        
        // Validar que el correo no exista
        if (usuarioRepository.existsByCorreoInstitucional(nuevoUsuario.getCorreoInstitucional())) {
            throw new BusinessException(400, "Correo ya registrado");
        }
        
        // Validar contraseña si se proporciona
        if (nuevoUsuario.getContraseñaCifrada() != null && nuevoUsuario.getContraseñaCifrada().length() < 8) {
            throw new BusinessException(400, "La contraseña debe tener al menos 8 caracteres");
        }
        
        // Crear usuario con valores por defecto
        Usuario usuario = new Usuario(
            nuevoUsuario.getNombre(),
            nuevoUsuario.getCorreoInstitucional(),
            nuevoUsuario.getContraseñaCifrada() != null ? 
                passwordEncoder.encode(nuevoUsuario.getContraseñaCifrada()) : 
                passwordEncoder.encode("temporal123"), // Contraseña temporal
            nuevoUsuario.getRol() != null ? nuevoUsuario.getRol() : RolUsuario.ESTUDIANTE
        );
        
        usuario.agregarAlHistorial("CREACION", "Usuario creado por administrador");
        
        return usuarioRepository.save(usuario);
    }
    
    /**
     * HU002 - Actualizar usuario (cambiar rol, activar/desactivar)
     */
    public Usuario actualizar(String id, Usuario usuarioActualizado) {
        Usuario usuario = obtenerPorId(id);
        
        boolean cambios = false;
        
        if (usuarioActualizado.getNombre() != null && !usuarioActualizado.getNombre().equals(usuario.getNombre())) {
            usuario.setNombre(usuarioActualizado.getNombre());
            usuario.agregarAlHistorial("ACTUALIZACION", "Nombre actualizado");
            cambios = true;
        }
        
        if (usuarioActualizado.getRol() != null && !usuarioActualizado.getRol().equals(usuario.getRol())) {
            RolUsuario rolAnterior = usuario.getRol();
            usuario.setRol(usuarioActualizado.getRol());
            usuario.agregarAlHistorial("ACTUALIZACION", 
                String.format("Rol cambiado de %s a %s", rolAnterior, usuarioActualizado.getRol()));
            cambios = true;
        }
        
        if (usuarioActualizado.getEstado() != null && !usuarioActualizado.getEstado().equals(usuario.getEstado())) {
            usuario.setEstado(usuarioActualizado.getEstado());
            usuario.agregarAlHistorial("ACTUALIZACION", 
                usuarioActualizado.getEstado() ? "Usuario activado" : "Usuario desactivado");
            cambios = true;
        }
        
        if (cambios) {
            return usuarioRepository.save(usuario);
        }
        
        return usuario;
    }
    
    /**
     * HU002 - Eliminar usuario (soft delete - marcar como inactivo)
     */
    public void eliminar(String id) {
        Usuario usuario = obtenerPorId(id);
        
        // Verificar que no tenga préstamos activos
        long prestamosActivos = prestamoRepository.countPrestamosActivosByUsuario(id);
        if (prestamosActivos > 0) {
            throw new BusinessException(400, "No se puede eliminar usuario con préstamos activos");
        }
        
        usuario.setEstado(false);
        usuario.agregarAlHistorial("ELIMINACION", "Usuario eliminado por administrador");
        usuarioRepository.save(usuario);
    }
    
    /**
     * HU003 - Obtener historial del usuario
     */
    public Usuario obtenerHistorial(String usuarioId) {
        return obtenerPorId(usuarioId);
    }
    
    /**
     * HU003 - Obtener historial filtrado por fechas
     */
    public List<Usuario.HistorialItem> obtenerHistorialPorFechas(String usuarioId, 
                                                                LocalDateTime fechaInicio, 
                                                                LocalDateTime fechaFin) {
        Usuario usuario = obtenerPorId(usuarioId);
        
        if (fechaInicio == null && fechaFin == null) {
            return usuario.getHistorial();
        }
        
        return usuario.getHistorial().stream()
            .filter(item -> {
                if (fechaInicio != null && item.getFecha().isBefore(fechaInicio)) {
                    return false;
                }
                if (fechaFin != null && item.getFecha().isAfter(fechaFin)) {
                    return false;
                }
                return true;
            })
            .toList();
    }
    
    /**
     * Obtener usuarios por rol
     */
    public List<Usuario> obtenerPorRol(RolUsuario rol) {
        return usuarioRepository.findByRol(rol);
    }
    
    /**
     * Obtener usuarios activos
     */
    public List<Usuario> obtenerActivos() {
        return usuarioRepository.findByEstado(true);
    }
    
    /**
     * Obtener usuarios sancionados
     */
    public List<Usuario> obtenerSancionados() {
        return usuarioRepository.findUsuariosSancionadosVigentes(LocalDateTime.now());
    }
    
    /**
     * Buscar usuarios por nombre
     */
    public List<Usuario> buscarPorNombre(String nombre) {
        return usuarioRepository.findByNombreContainingIgnoreCase(nombre);
    }
    
    /**
     * Actualizar contador de préstamos activos
     */
    public void actualizarPrestamosActivos(String usuarioId) {
        Usuario usuario = obtenerPorId(usuarioId);
        long prestamosActivos = prestamoRepository.countPrestamosActivosByUsuario(usuarioId);
        usuario.setPrestamosActivos((int) prestamosActivos);
        usuarioRepository.save(usuario);
    }
    
    /**
     * Validar si un usuario puede realizar un préstamo
     */
    public boolean puedeRealizarPrestamo(String usuarioId, int limitePrestamos) {
        Usuario usuario = obtenerPorId(usuarioId);
        return usuario.puedeRealizarPrestamo(limitePrestamos);
    }
}
