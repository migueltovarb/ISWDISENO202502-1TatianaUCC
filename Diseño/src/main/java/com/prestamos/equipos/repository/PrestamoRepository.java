package com.prestamos.equipos.repository;

import com.prestamos.equipos.model.Prestamo;
import com.prestamos.equipos.model.enums.EstadoPrestamo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para la entidad Prestamo
 * Incluye consultas necesarias para las HU de préstamos
 */
@Repository
public interface PrestamoRepository extends MongoRepository<Prestamo, String> {
    
    // HU007 - Registro de préstamos
    List<Prestamo> findByUsuarioId(String usuarioId);
    
    List<Prestamo> findByEquipoId(String equipoId);
    
    List<Prestamo> findByResponsableId(String responsableId);
    
    // HU008 - Registro de devoluciones
    List<Prestamo> findByEstadoPrestamo(EstadoPrestamo estadoPrestamo);
    
    List<Prestamo> findByUsuarioIdAndEstadoPrestamo(String usuarioId, EstadoPrestamo estadoPrestamo);
    
    List<Prestamo> findByEquipoIdAndEstadoPrestamo(String equipoId, EstadoPrestamo estadoPrestamo);
    
    // Préstamos activos (para validar límites)
    @Query("{'usuarioId': ?0, 'estadoPrestamo': {$in: ['ACTIVO', 'ATRASADO']}}")
    List<Prestamo> findPrestamosActivosByUsuario(String usuarioId);
    
    @Query(value = "{'usuarioId': ?0, 'estadoPrestamo': {$in: ['ACTIVO', 'ATRASADO']}}", count = true)
    long countPrestamosActivosByUsuario(String usuarioId);
    
    // Préstamos por fechas
    @Query("{'fechaHoraPrestamo': {$gte: ?0, $lte: ?1}}")
    List<Prestamo> findByFechaHoraPrestamoBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    @Query("{'fechaHoraDevolucionEsperada': {$gte: ?0, $lte: ?1}}")
    List<Prestamo> findByFechaHoraDevolucionEsperadaBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Préstamos atrasados
    @Query("{'estadoPrestamo': 'ACTIVO', 'fechaHoraDevolucionEsperada': {$lt: ?0}}")
    List<Prestamo> findPrestamosAtrasados(LocalDateTime fechaActual);
    
    // Préstamos que vencen pronto (para notificaciones)
    @Query("{'estadoPrestamo': 'ACTIVO', 'fechaHoraDevolucionEsperada': {$gte: ?0, $lte: ?1}}")
    List<Prestamo> findPrestamosProximosAVencer(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Préstamos de una reserva específica
    List<Prestamo> findByReservaId(String reservaId);
    
    // Historial de préstamos por usuario (HU003)
    @Query("{'usuarioId': ?0}")
    List<Prestamo> findHistorialByUsuario(String usuarioId);
    
    @Query("{'usuarioId': ?0, 'fechaHoraPrestamo': {$gte: ?1, $lte: ?2}}")
    List<Prestamo> findHistorialByUsuarioAndFechas(String usuarioId, LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Estadísticas para reportes
    long countByEstadoPrestamo(EstadoPrestamo estadoPrestamo);
    
    long countByResponsableId(String responsableId);
    
    @Query(value = "{'fechaHoraPrestamo': {$gte: ?0, $lte: ?1}}", count = true)
    long countByFechaHoraPrestamoBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Préstamos por equipo en un período
    @Query("{'equipoId': ?0, 'fechaHoraPrestamo': {$gte: ?1, $lte: ?2}}")
    List<Prestamo> findByEquipoIdAndFechaHoraPrestamoBetween(String equipoId, LocalDateTime fechaInicio, LocalDateTime fechaFin);
}
