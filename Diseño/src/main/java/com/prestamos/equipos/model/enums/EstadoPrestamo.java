package com.prestamos.equipos.model.enums;

public enum EstadoPrestamo {
    ACTIVO,         // Equipo prestado, no devuelto
    DEVUELTO,       // Devuelto a tiempo
    ATRASADO        // Pasó fecha de devolución sin devolver
}
