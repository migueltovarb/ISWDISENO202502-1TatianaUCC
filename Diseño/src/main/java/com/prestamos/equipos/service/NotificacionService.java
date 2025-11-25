package com.prestamos.equipos.service;

import com.prestamos.equipos.model.Notificacion;
import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.model.enums.EstadoNotificacion;
import com.prestamos.equipos.model.enums.TipoNotificacion;
import com.prestamos.equipos.repository.NotificacionRepository;
import com.prestamos.equipos.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Servicio de notificaciones que implementa HU010
 * Envío de notificaciones por email y gestión interna
 */
@Service
public class NotificacionService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificacionService.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final JavaMailSender mailSender;
    
    public NotificacionService(NotificacionRepository notificacionRepository,
                              UsuarioRepository usuarioRepository,
                              JavaMailSender mailSender) {
        this.notificacionRepository = notificacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.mailSender = mailSender;
    }
    
    /**
     * HU010 - Enviar notificación de recordatorio de devolución
     */
    @Async
    public void enviarRecordatorioDevolucion(String usuarioId, String nombreEquipo, LocalDateTime fechaVencimiento) {
        String asunto = "Recordatorio: Devolución de equipo deportivo";
        String mensaje = String.format(
            "Estimado/a estudiante,\n\n" +
            "Le recordamos que debe devolver el equipo '%s' antes del %s.\n\n" +
            "Por favor, acérquese al área deportiva para realizar la devolución.\n\n" +
            "Saludos cordiales,\n" +
            "Área Deportiva",
            nombreEquipo, fechaVencimiento.format(FORMATTER)
        );
        
        crearYEnviarNotificacion(usuarioId, TipoNotificacion.RECORDATORIO_DEVOLUCION, asunto, mensaje);
    }
    
    /**
     * HU010 - Enviar notificación de retraso en devolución
     */
    @Async
    public void enviarAvisoRetraso(String usuarioId, String nombreEquipo, long diasRetraso) {
        String asunto = "URGENTE: Retraso en devolución de equipo";
        String mensaje = String.format(
            "Estimado/a estudiante,\n\n" +
            "Su devolución del equipo '%s' tiene un retraso de %d días.\n\n" +
            "Debe devolver el equipo INMEDIATAMENTE para evitar sanciones adicionales.\n\n" +
            "Saludos cordiales,\n" +
            "Área Deportiva",
            nombreEquipo, diasRetraso
        );
        
        crearYEnviarNotificacion(usuarioId, TipoNotificacion.AVISO_RETRASO, asunto, mensaje);
    }
    
    /**
     * HU010 - Enviar notificación de sanción aplicada
     */
    @Async
    public void enviarNotificacionSancionAplicada(String usuarioId, String motivo, int diasSancion) {
        String asunto = "Sanción aplicada - Sistema de Préstamos";
        String mensaje = String.format(
            "Estimado/a estudiante,\n\n" +
            "Se le ha aplicado una sanción por el siguiente motivo: %s\n\n" +
            "Duración de la sanción: %d días\n" +
            "Durante este período no podrá realizar nuevos préstamos.\n\n" +
            "Para más información, contacte al área deportiva.\n\n" +
            "Saludos cordiales,\n" +
            "Área Deportiva",
            motivo, diasSancion
        );
        
        crearYEnviarNotificacion(usuarioId, TipoNotificacion.SANCION_APLICADA, asunto, mensaje);
    }
    
    /**
     * Enviar notificación de reserva confirmada
     */
    @Async
    public void enviarNotificacionReservaConfirmada(String usuarioId, String nombreEquipo, LocalDateTime fechaRetiro) {
        String asunto = "Reserva confirmada - Equipo deportivo";
        String mensaje = String.format(
            "Estimado/a estudiante,\n\n" +
            "Su reserva del equipo '%s' ha sido confirmada.\n\n" +
            "Fecha de retiro programada: %s\n" +
            "Recuerde acercarse al área deportiva en la fecha indicada.\n\n" +
            "Saludos cordiales,\n" +
            "Área Deportiva",
            nombreEquipo, fechaRetiro.format(FORMATTER)
        );
        
        crearYEnviarNotificacion(usuarioId, TipoNotificacion.RESERVA_CONFIRMADA, asunto, mensaje);
    }
    
    /**
     * Enviar notificación de reserva cancelada
     */
    @Async
    public void enviarNotificacionReservaCancelada(String usuarioId, String nombreEquipo) {
        String asunto = "Reserva cancelada - Equipo deportivo";
        String mensaje = String.format(
            "Estimado/a estudiante,\n\n" +
            "Su reserva del equipo '%s' ha sido cancelada exitosamente.\n\n" +
            "El equipo vuelve a estar disponible para otros usuarios.\n\n" +
            "Saludos cordiales,\n" +
            "Área Deportiva",
            nombreEquipo
        );
        
        crearYEnviarNotificacion(usuarioId, TipoNotificacion.RESERVA_CANCELADA, asunto, mensaje);
    }
    
    /**
     * Enviar notificación de préstamo registrado
     */
    @Async
    public void enviarNotificacionPrestamoRegistrado(String usuarioId, String nombreEquipo, LocalDateTime fechaDevolucion) {
        String asunto = "Préstamo registrado - Equipo deportivo";
        String mensaje = String.format(
            "Estimado/a estudiante,\n\n" +
            "Se ha registrado exitosamente el préstamo del equipo '%s'.\n\n" +
            "Fecha límite de devolución: %s\n" +
            "Recuerde devolver el equipo en buen estado y a tiempo.\n\n" +
            "Saludos cordiales,\n" +
            "Área Deportiva",
            nombreEquipo, fechaDevolucion.format(FORMATTER)
        );
        
        crearYEnviarNotificacion(usuarioId, TipoNotificacion.PRESTAMO_REGISTRADO, asunto, mensaje);
    }
    
    /**
     * Enviar notificación de devolución registrada
     */
    @Async
    public void enviarNotificacionDevolucionRegistrada(String usuarioId, String nombreEquipo, boolean fueTardia) {
        String asunto = "Devolución registrada - Equipo deportivo";
        String mensaje = String.format(
            "Estimado/a estudiante,\n\n" +
            "Se ha registrado exitosamente la devolución del equipo '%s'.\n\n" +
            "%s\n\n" +
            "Gracias por utilizar nuestros servicios.\n\n" +
            "Saludos cordiales,\n" +
            "Área Deportiva",
            nombreEquipo,
            fueTardia ? "NOTA: La devolución fue realizada con retraso." : "La devolución fue realizada a tiempo."
        );
        
        crearYEnviarNotificacion(usuarioId, TipoNotificacion.DEVOLUCION_REGISTRADA, asunto, mensaje);
    }
    
    /**
     * Crear y enviar notificación
     */
    private void crearYEnviarNotificacion(String usuarioId, TipoNotificacion tipo, String asunto, String mensaje) {
        try {
            // Obtener datos del usuario
            Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
            if (usuario == null) {
                logger.error("Usuario no encontrado para notificación: {}", usuarioId);
                return;
            }
            
            // Crear notificación
            Notificacion notificacion = new Notificacion(usuarioId, tipo, asunto, mensaje);
            notificacion.setCorreoDestino(usuario.getCorreoInstitucional());
            notificacion.setNombreDestino(usuario.getNombre());
            
            notificacion = notificacionRepository.save(notificacion);
            
            // Enviar por email
            enviarEmail(notificacion);
            
        } catch (Exception e) {
            logger.error("Error al crear/enviar notificación para usuario {}: {}", usuarioId, e.getMessage());
        }
    }
    
    /**
     * Enviar email
     */
    private void enviarEmail(Notificacion notificacion) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(notificacion.getCorreoDestino());
            message.setSubject(notificacion.getAsunto());
            message.setText(notificacion.getMensaje());
            message.setFrom("equipos.deportivos@institucion.edu.co");
            
            mailSender.send(message);
            
            // Marcar como enviada
            notificacion.marcarComoEnviada();
            notificacionRepository.save(notificacion);
            
            logger.info("Notificación enviada exitosamente a: {}", notificacion.getCorreoDestino());
            
        } catch (Exception e) {
            logger.error("Error al enviar email a {}: {}", notificacion.getCorreoDestino(), e.getMessage());
            
            // Marcar como error
            notificacion.incrementarIntentos();
            notificacion.marcarComoError(e.getMessage());
            notificacionRepository.save(notificacion);
        }
    }
    
    /**
     * Obtener notificaciones por usuario
     */
    public List<Notificacion> obtenerPorUsuario(String usuarioId) {
        return notificacionRepository.findByUsuarioDestinoId(usuarioId);
    }
    
    /**
     * Obtener notificaciones no leídas por usuario
     */
    public List<Notificacion> obtenerNoLeidasPorUsuario(String usuarioId) {
        return notificacionRepository.findNotificacionesNoLeidasByUsuario(usuarioId);
    }
    
    /**
     * Marcar notificación como leída
     */
    public void marcarComoLeida(String notificacionId) {
        Notificacion notificacion = notificacionRepository.findById(notificacionId).orElse(null);
        if (notificacion != null) {
            notificacion.marcarComoLeida();
            notificacionRepository.save(notificacion);
        }
    }
    
    /**
     * Procesar notificaciones pendientes (tarea automática)
     */
    public void procesarNotificacionesPendientes() {
        List<Notificacion> pendientes = notificacionRepository.findNotificacionesPendientes();
        
        for (Notificacion notificacion : pendientes) {
            enviarEmail(notificacion);
        }
    }
    
    /**
     * Reintentar notificaciones con error
     */
    public void reintentarNotificacionesConError() {
        List<Notificacion> paraReintentar = notificacionRepository.findNotificacionesParaReintentar();
        
        for (Notificacion notificacion : paraReintentar) {
            enviarEmail(notificacion);
        }
    }
    
    /**
     * Obtener todas las notificaciones
     */
    public List<Notificacion> obtenerTodas() {
        return notificacionRepository.findAll();
    }
    
    /**
     * Obtener notificaciones por tipo
     */
    public List<Notificacion> obtenerPorTipo(TipoNotificacion tipo) {
        return notificacionRepository.findByTipoNotificacion(tipo);
    }
    
    /**
     * Obtener notificaciones por estado
     */
    public List<Notificacion> obtenerPorEstado(EstadoNotificacion estado) {
        return notificacionRepository.findByEstado(estado);
    }
}