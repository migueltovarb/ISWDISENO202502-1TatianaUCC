package com.prestamos.equipos.repository;

import com.prestamos.equipos.model.Reporte;
import com.prestamos.equipos.model.enums.TipoReporte;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para la entidad Reporte
 * Incluye consultas necesarias para las HU de reportes
 */
@Repository
public interface ReporteRepository extends MongoRepository<Reporte, String> {
    
    // HU012 - Generación de reportes
    List<Reporte> findByTipoReporte(TipoReporte tipoReporte);
    
    List<Reporte> findByUsuarioGeneradorId(String usuarioId);
    
    // Reportes por fechas de generación
    @Query("{'fechaGeneracion': {$gte: ?0, $lte: ?1}}")
    List<Reporte> findByFechaGeneracionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Reportes por rango de fechas del reporte
    @Query("{'fechaInicio': {$gte: ?0}, 'fechaFin': {$lte: ?1}}")
    List<Reporte> findByRangoFechasReporte(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Reportes disponibles
    List<Reporte> findByDisponible(Boolean disponible);
    
    @Query("{'disponible': true, 'fechaExpiracion': {$gte: ?0}}")
    List<Reporte> findReportesDisponiblesNoExpirados(LocalDateTime fechaActual);
    
    // Reportes expirados
    @Query("{'fechaExpiracion': {$lt: ?0}}")
    List<Reporte> findReportesExpirados(LocalDateTime fechaActual);
    
    @Query("{'disponible': true, 'fechaExpiracion': {$lt: ?0}}")
    List<Reporte> findReportesDisponiblesExpirados(LocalDateTime fechaActual);
    
    // Reportes por formato
    List<Reporte> findByFormatoArchivo(String formatoArchivo);
    
    // Reportes por usuario y tipo
    List<Reporte> findByUsuarioGeneradorIdAndTipoReporte(String usuarioId, TipoReporte tipoReporte);
    
    // Reportes recientes por usuario
    @Query("{'usuarioGeneradorId': ?0, 'fechaGeneracion': {$gte: ?1}}")
    List<Reporte> findReportesRecientesByUsuario(String usuarioId, LocalDateTime fechaDesde);
    
    // Reportes por tamaño
    @Query("{'tamañoArchivo': {$gte: ?0}}")
    List<Reporte> findByTamañoArchivoGreaterThanEqual(Long tamañoMinimo);
    
    // Estadísticas para administración
    long countByTipoReporte(TipoReporte tipoReporte);
    
    long countByUsuarioGeneradorId(String usuarioId);
    
    long countByFormatoArchivo(String formatoArchivo);
    
    @Query(value = "{'fechaGeneracion': {$gte: ?0, $lte: ?1}}", count = true)
    long countByFechaGeneracionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    @Query(value = "{'disponible': true}", count = true)
    long countReportesDisponibles();
    
    @Query(value = "{'fechaExpiracion': {$lt: ?0}}", count = true)
    long countReportesExpirados(LocalDateTime fechaActual);
    
    // Reportes más generados (para estadísticas)
    @Query(value = "{}", fields = "{'tipoReporte': 1}")
    List<Reporte> findAllTiposReporteParaEstadisticas();
    
    // Usuarios que más reportes generan
    @Query(value = "{}", fields = "{'usuarioGeneradorId': 1, 'nombreUsuarioGenerador': 1}")
    List<Reporte> findAllUsuariosGeneradoresParaEstadisticas();
}