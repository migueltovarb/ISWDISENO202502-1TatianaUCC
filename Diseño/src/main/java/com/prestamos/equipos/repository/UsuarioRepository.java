package com.prestamos.equipos.repository;

import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.model.enums.RolUsuario;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Usuario
 * Incluye consultas necesarias para las HU de gestión de usuarios
 */
@Repository
public interface UsuarioRepository extends MongoRepository<Usuario, String> {
    
    // HU001 - Registro e inicio de sesión
    Optional<Usuario> findByCorreoInstitucional(String correoInstitucional);
    
    boolean existsByCorreoInstitucional(String correoInstitucional);
    
    // HU002 - Administración de usuarios
    List<Usuario> findByRol(RolUsuario rol);
    
    List<Usuario> findByEstado(Boolean estado);
    
    List<Usuario> findByRolAndEstado(RolUsuario rol, Boolean estado);
    
    // HU003 - Historial del usuario (consultas por fechas)
    @Query("{'fechaRegistro': {$gte: ?0, $lte: ?1}}")
    List<Usuario> findByFechaRegistroBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Consultas para sanciones
    List<Usuario> findBySancionado(Boolean sancionado);
    
    @Query("{'sancionado': true, 'fechaFinSancion': {$gte: ?0}}")
    List<Usuario> findUsuariosSancionadosVigentes(LocalDateTime fechaActual);
    
    @Query("{'sancionado': true, 'fechaFinSancion': {$lt: ?0}}")
    List<Usuario> findUsuariosSancionadosExpirados(LocalDateTime fechaActual);
    
    // Consultas para préstamos activos
    @Query("{'prestamosActivos': {$gte: ?0}}")
    List<Usuario> findByPrestamosActivosGreaterThanEqual(Integer cantidad);
    
    // Búsqueda por nombre (para administración)
    @Query("{'nombre': {$regex: ?0, $options: 'i'}}")
    List<Usuario> findByNombreContainingIgnoreCase(String nombre);
    
    // Usuarios activos por rol (para reportes)
    long countByRolAndEstado(RolUsuario rol, Boolean estado);
    
    // Usuarios registrados en un período
    long countByFechaRegistroBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
}
