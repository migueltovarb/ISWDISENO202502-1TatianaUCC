package com.prestamos.equipos.repository;

import com.prestamos.equipos.model.Sancion;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para la entidad Sancion
 * Incluye consultas necesarias para las HU de sanciones
 */
@Repository
public interface SancionRepository extends MongoRepository<Sancion, String> {
    
    // HU011 - Gestión de sanciones
    List<Sancion> findByUsuarioId(String usuarioId);
    
    List<Sancion> findByResponsableId(String responsableId);
    
    List<Sancion> findByPrestamoId(String prestamoId);
    
    // Sanciones activas
    List<Sancion> findByActiva(Boolean activa);
    
    @Query("{'usuarioId': ?0, 'activa': true}")
    List<Sancion> findSancionesActivasByUsuario(String usuarioId);
    
    // Sanciones vigentes (activas y no expiradas)
    @Query("{'activa': true, 'fechaFin': {$gte: ?0}}")
    List<Sancion> findSancionesVigentes(LocalDateTime fechaActual);
    
    @Query("{'usuarioId': ?0, 'activa': true, 'fechaFin': {$gte: ?1}}")
    List<Sancion> findSancionesVigentesByUsuario(String usuarioId, LocalDateTime fechaActual);
    
    // Sanciones expiradas
    @Query("{'activa': true, 'fechaFin': {$lt: ?0}}")
    List<Sancion> findSancionesExpiradas(LocalDateTime fechaActual);
    
    // Sanciones por fechas
    @Query("{'fechaInicio': {$gte: ?0, $lte: ?1}}")
    List<Sancion> findByFechaInicioBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    @Query("{'fechaFin': {$gte: ?0, $lte: ?1}}")
    List<Sancion> findByFechaFinBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    @Query("{'fechaCreacion': {$gte: ?0, $lte: ?1}}")
    List<Sancion> findByFechaCreacionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Sanciones por motivo
    @Query("{'motivo': {$regex: ?0, $options: 'i'}}")
    List<Sancion> findByMotivoContainingIgnoreCase(String motivo);
    
    // Sanciones por duración
    @Query("{'diasSancion': {$gte: ?0}}")
    List<Sancion> findByDiasSancionGreaterThanEqual(Integer dias);
    
    // Estadísticas para reportes
    long countByActiva(Boolean activa);
    
    long countByUsuarioId(String usuarioId);
    
    @Query(value = "{'activa': true, 'fechaFin': {$gte: ?0}}", count = true)
    long countSancionesVigentes(LocalDateTime fechaActual);
    
    @Query(value = "{'fechaCreacion': {$gte: ?0, $lte: ?1}}", count = true)
    long countByFechaCreacionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Usuarios únicos sancionados
    @Query(value = "{'activa': true, 'fechaFin': {$gte: ?0}}", fields = "{'usuarioId': 1}")
    List<Sancion> findUsuariosSancionadosVigentes(LocalDateTime fechaActual);
    
    // Verificar si un usuario tiene sanciones vigentes
    @Query(value = "{'usuarioId': ?0, 'activa': true, 'fechaFin': {$gte: ?1}}", count = true)
    long countSancionesVigentesByUsuario(String usuarioId, LocalDateTime fechaActual);
}