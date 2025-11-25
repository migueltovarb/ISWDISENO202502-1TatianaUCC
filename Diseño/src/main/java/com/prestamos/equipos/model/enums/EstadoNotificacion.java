package com.prestamos.equipos.model.enums;

/**
 * Estados de las notificaciones
 */
public enum EstadoNotificacion {
    PENDIENTE,      // Notificación creada, no enviada
    ENVIADA,        // Notificación enviada exitosamente
    LEIDA,          // Usuario ha leído la notificación
    ERROR           // Error al enviar la notificación
}