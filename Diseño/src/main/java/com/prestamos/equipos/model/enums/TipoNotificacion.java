package com.prestamos.equipos.model.enums;

/**
 * Tipos de notificaciones del sistema
 */
public enum TipoNotificacion {
    RECORDATORIO_DEVOLUCION,    // Recordatorio antes de fecha límite
    AVISO_RETRASO,             // Notificación de retraso en devolución
    SANCION_APLICADA,          // Notificación de sanción por retraso
    RESERVA_CONFIRMADA,        // Confirmación de reserva
    RESERVA_CANCELADA,         // Cancelación de reserva
    PRESTAMO_REGISTRADO,       // Confirmación de préstamo
    DEVOLUCION_REGISTRADA,     // Confirmación de devolución
    EQUIPO_DISPONIBLE,         // Equipo vuelve a estar disponible
    MANTENIMIENTO_PROGRAMADO   // Notificación de mantenimiento
}