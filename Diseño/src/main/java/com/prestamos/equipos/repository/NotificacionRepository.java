package com.prestamos.equipos.repository;

import com.prestamos.equipos.model.Notificacion;
import com.prestamos.equipos.model.enums.EstadoNotificacion;
import com.prestamos.equipos.model.enums.TipoNotificacion;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para la entidad Notificacion
 * Incluye consultas necesarias para las HU de notificaciones
 */
@Repository
public interface NotificacionRepository extends MongoRepository<Notificacion, String> {
    
    // HU010 - Notificaciones de devolución y sanciones
    List<Notificacion> findByUsuarioDestinoId(String usuarioId);
    
    List<Notificacion> findByTipoNotificacion(TipoNotificacion tipoNotificacion);
    
    List<Notificacion> findByEstado(EstadoNotificacion estado);
    
    // Notificaciones por usuario y estado
    List<Notificacion> findByUsuarioDestinoIdAndEstado(String usuarioId, EstadoNotificacion estado);
    
    List<Notificacion> findByUsuarioDestinoIdAndTipoNotificacion(String usuarioId, TipoNotificacion tipoNotificacion);
    
    // Notificaciones pendientes de envío
    @Query("{'estado': 'PENDIENTE'}")
    List<Notificacion> findNotificacionesPendientes();
    
    @Query("{'estado': 'ERROR', 'intentosEnvio': {$lt: 3}}")
    List<Notificacion> findNotificacionesParaReintentar();
    
    // Notificaciones por fechas
    @Query("{'fechaCreacion': {$gte: ?0, $lte: ?1}}")
    List<Notificacion> findByFechaCreacionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    @Query("{'fechaEnvio': {$gte: ?0, $lte: ?1}}")
    List<Notificacion> findByFechaEnvioBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Notificaciones no leídas por usuario
    @Query("{'usuarioDestinoId': ?0, 'estado': {$in: ['ENVIADA']}}")
    List<Notificacion> findNotificacionesNoLeidasByUsuario(String usuarioId);
    
    @Query(value = "{'usuarioDestinoId': ?0, 'estado': {$in: ['ENVIADA']}}", count = true)
    long countNotificacionesNoLeidasByUsuario(String usuarioId);
    
    // Notificaciones por referencia (préstamo, reserva, etc.)
    List<Notificacion> findByReferenciaId(String referenciaId);
    
    List<Notificacion> findByReferenciaIdAndTipoReferencia(String referenciaId, String tipoReferencia);
    
    // Notificaciones por tipo y estado
    List<Notificacion> findByTipoNotificacionAndEstado(TipoNotificacion tipoNotificacion, EstadoNotificacion estado);
    
    // Estadísticas para reportes
    long countByEstado(EstadoNotificacion estado);
    
    long countByTipoNotificacion(TipoNotificacion tipoNotificacion);
    
    long countByUsuarioDestinoId(String usuarioId);
    
    @Query(value = "{'fechaCreacion': {$gte: ?0, $lte: ?1}}", count = true)
    long countByFechaCreacionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    @Query(value = "{'estado': 'ENVIADA', 'fechaEnvio': {$gte: ?0, $lte: ?1}}", count = true)
    long countNotificacionesEnviadasByFechasBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    // Notificaciones con errores
    @Query("{'estado': 'ERROR'}")
    List<Notificacion> findNotificacionesConError();
    
    @Query(value = "{'estado': 'ERROR'}", count = true)
    long countNotificacionesConError();
}