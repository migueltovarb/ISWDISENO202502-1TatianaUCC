package com.prestamos.equipos.repository;

import com.prestamos.equipos.model.EquipoDeportivo;
import com.prestamos.equipos.model.enums.EstadoEquipo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad EquipoDeportivo
 * Incluye consultas necesarias para las HU de gestión de equipos
 */
@Repository
public interface EquipoRepository extends MongoRepository<EquipoDeportivo, String> {
    
    // HU004 - Gestión de equipos deportivos
    Optional<EquipoDeportivo> findByCodigoUnico(String codigoUnico);
    
    boolean existsByCodigoUnico(String codigoUnico);
    
    // HU005 - Consulta y control de disponibilidad
    List<EquipoDeportivo> findByEstadoEquipo(EstadoEquipo estadoEquipo);
    
    @Query("{'estadoEquipo': ?0, 'cantidadDisponible': {$gt: 0}}")
    List<EquipoDeportivo> findEquiposDisponibles(EstadoEquipo estadoEquipo);
    
    @Query("{'cantidadDisponible': {$gt: 0}}")
    List<EquipoDeportivo> findAllDisponibles();
    
    List<EquipoDeportivo> findByEstadoEquipoAndCantidadDisponibleGreaterThan(EstadoEquipo estadoEquipo, Integer cantidad);
    
    // Consultas por categoría
    List<EquipoDeportivo> findByCategoria(String categoria);
    
    List<EquipoDeportivo> findByCategoriaAndEstadoEquipo(String categoria, EstadoEquipo estadoEquipo);
    
    // Búsqueda por nombre (para administración)
    @Query("{'nombre': {$regex: ?0, $options: 'i'}}")
    List<EquipoDeportivo> findByNombreContainingIgnoreCase(String nombre);
    
    // Equipos con cantidad específica
    @Query("{'cantidadDisponible': {$gte: ?0}}")
    List<EquipoDeportivo> findByCantidadDisponibleGreaterThanEqual(Integer cantidad);
    
    // Equipos registrados en un período (para reportes)
    @Query("{'fechaRegistro': {$gte: ?0, $lte: ?1}}")
    List<EquipoDeportivo> findByFechaRegistroBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Estadísticas para reportes
    long countByEstadoEquipo(EstadoEquipo estadoEquipo);
    
    long countByCategoria(String categoria);
    
    @Query(value = "{}", count = true)
    long countTotalEquipos();
    
    @Query(value = "{'cantidadDisponible': {$gt: 0}}", count = true)
    long countEquiposDisponibles();
}
