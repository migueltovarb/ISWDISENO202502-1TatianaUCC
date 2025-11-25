package com.prestamos.equipos.repository;

import com.prestamos.equipos.model.Reserva;
import com.prestamos.equipos.model.enums.EstadoReserva;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para la entidad Reserva
 * Incluye consultas necesarias para las HU de reservas
 */
@Repository
public interface ReservaRepository extends MongoRepository<Reserva, String> {
    
    // HU006 - Reserva anticipada de equipos
    List<Reserva> findByUsuarioId(String usuarioId);
    
    List<Reserva> findByEquipoId(String equipoId);
    
    List<Reserva> findByUsuarioIdAndEstadoReserva(String usuarioId, EstadoReserva estadoReserva);
    
    List<Reserva> findByEquipoIdAndEstadoReserva(String equipoId, EstadoReserva estadoReserva);
    
    // HU009 - Cancelación de reservas
    List<Reserva> findByEstadoReserva(EstadoReserva estadoReserva);
    
    @Query("{'estadoReserva': 'PENDIENTE', 'usuarioId': ?0}")
    List<Reserva> findReservasPendientesByUsuario(String usuarioId);
    
    // Consultas por fechas
    @Query("{'fechaReserva': {$gte: ?0, $lte: ?1}}")
    List<Reserva> findByFechaReservaBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    @Query("{'fechaRetiro': {$gte: ?0, $lte: ?1}}")
    List<Reserva> findByFechaRetiroBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Reservas que expiran pronto
    @Query("{'estadoReserva': 'PENDIENTE', 'fechaExpiracion': {$lte: ?0}}")
    List<Reserva> findReservasProximasAExpirar(LocalDateTime fechaLimite);
    
    @Query("{'estadoReserva': 'PENDIENTE', 'fechaExpiracion': {$lt: ?0}}")
    List<Reserva> findReservasExpiradas(LocalDateTime fechaActual);
    
    // Reservas por equipo en un período
    @Query("{'equipoId': ?0, 'fechaRetiro': {$gte: ?1, $lte: ?2}}")
    List<Reserva> findByEquipoIdAndFechaRetiroBetween(String equipoId, LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Estadísticas para reportes
    long countByEstadoReserva(EstadoReserva estadoReserva);
    
    long countByUsuarioIdAndEstadoReserva(String usuarioId, EstadoReserva estadoReserva);
    
    @Query(value = "{'fechaReserva': {$gte: ?0, $lte: ?1}}", count = true)
    long countByFechaReservaBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Reservas activas por usuario (para validar límites)
    @Query(value = "{'usuarioId': ?0, 'estadoReserva': 'PENDIENTE'}", count = true)
    long countReservasActivasByUsuario(String usuarioId);
}
