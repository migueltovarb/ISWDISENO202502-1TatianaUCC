package com.prestamos.equipos.model.enums;

public enum EstadoReserva {
    PENDIENTE,      // Reserva creada, esperando
    CANCELADA,      // Usuario canceló
    CONVERTIDA,     // Se convirtió en préstamo
    EXPIRADA        // Pasó la fecha sin convertirse
}
