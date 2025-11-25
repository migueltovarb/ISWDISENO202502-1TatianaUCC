package com.prestamos.equipos.model.enums;

/**
 * Tipos de reportes disponibles en el sistema
 */
public enum TipoReporte {
    PRESTAMOS_ACTIVOS,          // Préstamos que están activos
    RESERVAS_PENDIENTES,        // Reservas que están pendientes
    SANCIONES_VIGENTES,         // Sanciones actualmente vigentes
    HISTORIAL_PRESTAMOS,        // Historial completo de préstamos
    EQUIPOS_DISPONIBLES,        // Estado actual de equipos disponibles
    USUARIOS_SANCIONADOS,       // Usuarios con sanciones
    ESTADISTICAS_MENSUALES,     // Estadísticas del mes
    EQUIPOS_MANTENIMIENTO,      // Equipos en mantenimiento
    RETRASOS_DEVOLUCIONES      // Análisis de retrasos
}