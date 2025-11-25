package com.prestamos.equipos.repository;

import com.prestamos.equipos.model.Devolucion;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Devolucion
 * Incluye consultas necesarias para las HU de devoluciones
 */
@Repository
public interface DevolucionRepository extends MongoRepository<Devolucion, String> {
    
    // HU008 - Registro de devoluciones
    Optional<Devolucion> findByPrestamoId(String prestamoId);
    
    List<Devolucion> findByResponsableDevolucionId(String responsableId);
    
    // Devoluciones por fechas
    @Query("{'fechaHoraDevolucionReal': {$gte: ?0, $lte: ?1}}")
    List<Devolucion> findByFechaHoraDevolucionRealBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Devoluciones tardías
    List<Devolucion> findByDevolucionTardia(Boolean devolucionTardia);
    
    @Query("{'devolucionTardia': true, 'diasRetraso': {$gte: ?0}}")
    List<Devolucion> findDevolucionesTardiasConRetrasoMinimo(Long diasMinimos);
    
    // Devoluciones por responsable en un período
    @Query("{'responsableDevolucionId': ?0, 'fechaHoraDevolucionReal': {$gte: ?1, $lte: ?2}}")
    List<Devolucion> findByResponsableAndFechasBetween(String responsableId, LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Estadísticas para reportes
    long countByDevolucionTardia(Boolean devolucionTardia);
    
    @Query(value = "{'fechaHoraDevolucionReal': {$gte: ?0, $lte: ?1}}", count = true)
    long countByFechaHoraDevolucionRealBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    @Query(value = "{'devolucionTardia': true, 'fechaHoraDevolucionReal': {$gte: ?0, $lte: ?1}}", count = true)
    long countDevolucionesTardiasByFechasBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Promedio de días de retraso
    @Query(value = "{'devolucionTardia': true}", fields = "{'diasRetraso': 1}")
    List<Devolucion> findDevolucionesTardiasParaEstadisticas();
}