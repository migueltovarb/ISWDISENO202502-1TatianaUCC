package com.prestamos.equipos.service;

import com.prestamos.equipos.dto.reserva.ReservaRequest;
import com.prestamos.equipos.exception.BusinessException;
import com.prestamos.equipos.exception.ResourceNotFoundException;
import com.prestamos.equipos.model.EquipoDeportivo;
import com.prestamos.equipos.model.Reserva;
import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.model.enums.EstadoReserva;
import com.prestamos.equipos.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de reservas que implementa HU006 y HU009
 * Reserva anticipada y cancelación de reservas
 */
@Service
public class ReservaService {
    
    private final ReservaRepository reservaRepository;
    private final EquipoService equipoService;
    private final UsuarioService usuarioService;
    private final NotificacionService notificacionService;
    
    public ReservaService(ReservaRepository reservaRepository, 
                         EquipoService equipoService, 
                         UsuarioService usuarioService,
                         NotificacionService notificacionService) {
        this.reservaRepository = reservaRepository;
        this.equipoService = equipoService;
        this.usuarioService = usuarioService;
        this.notificacionService = notificacionService;
    }
    
    /**
     * HU006 - Crear reserva anticipada
     */
    @Transactional
    public Reserva crear(String usuarioId, String equipoId, LocalDateTime fechaRetiro, Integer cantidad) {
        // Validar usuario y que no esté sancionado
        Usuario usuario = usuarioService.obtenerPorId(usuarioId);
        if (usuario.estaSancionado()) {
            throw new BusinessException(403, "Usuario sancionado, no puede hacer reservas");
        }
        
        // Validar equipo y disponibilidad
        EquipoDeportivo equipo = equipoService.obtenerPorId(equipoId);
        if (!equipo.estaDisponible()) {
            throw new BusinessException(400, "Equipo no disponible");
        }
        
        if (!equipoService.verificarDisponibilidad(equipoId, cantidad != null ? cantidad : 1)) {
            throw new BusinessException(400, "Equipo no disponible");
        }
        
        // Validar fecha de retiro
        if (fechaRetiro.isBefore(LocalDateTime.now().plusHours(1))) {
            throw new BusinessException(400, "La fecha de retiro debe ser al menos 1 hora en el futuro");
        }
        
        // Verificar límite de reservas activas por usuario
        long reservasActivas = reservaRepository.countReservasActivasByUsuario(usuarioId);
        if (reservasActivas >= 3) { // Límite configurable
            throw new BusinessException(400, "Límite de reservas activas alcanzado");
        }
        
        // Crear reserva
        Reserva reserva = new Reserva(usuarioId, equipoId, fechaRetiro);
        reserva.setCantidad(cantidad != null ? cantidad : 1);
        reserva.setNombreEquipo(equipo.getNombre());
        reserva.setNombreUsuario(usuario.getNombre());
        
        reserva = reservaRepository.save(reserva);
        
        // Agregar al historial del usuario
        usuario.agregarAlHistorial("RESERVA", 
            String.format("Reserva creada para equipo: %s", equipo.getNombre()));
        usuarioService.actualizar(usuarioId, usuario);
        
        // Enviar notificación de confirmación
        notificacionService.enviarNotificacionReservaConfirmada(usuarioId, equipo.getNombre(), fechaRetiro);
        
        return reserva;
    }
    
    /**
     * HU009 - Cancelar reserva
     */
    @Transactional
    public void cancelar(String reservaId, String usuarioId) {
        Reserva reserva = reservaRepository.findById(reservaId)
            .orElseThrow(() -> ResourceNotFoundException.reserva(reservaId));
        
        // Validar que sea del usuario (estudiantes solo pueden cancelar sus propias reservas)
        if (!reserva.getUsuarioId().equals(usuarioId)) {
            throw new BusinessException(403, "No tienes permiso para cancelar esta reserva");
        }
        
        // Validar que se pueda cancelar (HU009 - Criterio 1)
        if (!reserva.puedeSerCancelada()) {
            throw new BusinessException(400, "No se puede cancelar, el equipo ya fue retirado");
        }
        
        // Cancelar reserva
        reserva.cancelar();
        reservaRepository.save(reserva);
        
        // Agregar al historial del usuario
        Usuario usuario = usuarioService.obtenerPorId(usuarioId);
        usuario.agregarAlHistorial("RESERVA_CANCELADA", 
            String.format("Reserva cancelada para equipo: %s", reserva.getNombreEquipo()));
        usuarioService.actualizar(usuarioId, usuario);
        
        // Enviar notificación de cancelación
        notificacionService.enviarNotificacionReservaCancelada(usuarioId, reserva.getNombreEquipo());
    }
    
    /**
     * Obtener reserva por ID
     */
    public Reserva obtenerPorId(String id) {
        return reservaRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.reserva(id));
    }
    
    /**
     * Obtener reservas por usuario
     */
    public List<Reserva> obtenerPorUsuario(String usuarioId) {
        return reservaRepository.findByUsuarioId(usuarioId);
    }
    
    /**
     * Obtener reservas pendientes por usuario
     */
    public List<Reserva> obtenerReservasPendientesPorUsuario(String usuarioId) {
        return reservaRepository.findReservasPendientesByUsuario(usuarioId);
    }
    
    /**
     * Obtener todas las reservas
     */
    public List<Reserva> obtenerTodas() {
        return reservaRepository.findAll();
    }
    
    /**
     * Obtener reservas por estado
     */
    public List<Reserva> obtenerPorEstado(EstadoReserva estado) {
        return reservaRepository.findByEstadoReserva(estado);
    }
    
    /**
     * Obtener reservas pendientes
     */
    public List<Reserva> obtenerReservasPendientes() {
        return reservaRepository.findByEstadoReserva(EstadoReserva.PENDIENTE);
    }
    
    /**
     * Marcar reserva como convertida a préstamo
     */
    @Transactional
    public void marcarComoConvertida(String reservaId) {
        Reserva reserva = obtenerPorId(reservaId);
        
        if (!reserva.puedeConvertirseEnPrestamo()) {
            throw new BusinessException(400, "La reserva no puede convertirse en préstamo");
        }
        
        reserva.convertirEnPrestamo();
        reservaRepository.save(reserva);
    }
    
    /**
     * Procesar reservas expiradas (tarea automática)
     */
    @Transactional
    public void procesarReservasExpiradas() {
        List<Reserva> reservasExpiradas = reservaRepository.findReservasExpiradas(LocalDateTime.now());
        
        for (Reserva reserva : reservasExpiradas) {
            reserva.marcarComoExpirada();
            reservaRepository.save(reserva);
            
            // Agregar al historial del usuario
            Usuario usuario = usuarioService.obtenerPorId(reserva.getUsuarioId());
            usuario.agregarAlHistorial("RESERVA_EXPIRADA", 
                String.format("Reserva expirada para equipo: %s", reserva.getNombreEquipo()));
            usuarioService.actualizar(reserva.getUsuarioId(), usuario);
        }
    }
    
    /**
     * Obtener reservas próximas a expirar (para notificaciones)
     */
    public List<Reserva> obtenerReservasProximasAExpirar(int horasAntes) {
        LocalDateTime fechaLimite = LocalDateTime.now().plusHours(horasAntes);
        return reservaRepository.findReservasProximasAExpirar(fechaLimite);
    }
    
    /**
     * Obtener reservas por equipo en un período
     */
    public List<Reserva> obtenerReservasPorEquipoYFechas(String equipoId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return reservaRepository.findByEquipoIdAndFechaRetiroBetween(equipoId, fechaInicio, fechaFin);
    }
    
    /**
     * Verificar disponibilidad para reserva en una fecha específica
     */
    public boolean verificarDisponibilidadParaReserva(String equipoId, LocalDateTime fechaRetiro, Integer cantidad) {
        // Verificar disponibilidad actual del equipo
        if (!equipoService.verificarDisponibilidad(equipoId, cantidad)) {
            return false;
        }
        
        // Verificar reservas existentes para esa fecha
        LocalDateTime inicioVentana = fechaRetiro.minusHours(2);
        LocalDateTime finVentana = fechaRetiro.plusHours(2);
        
        List<Reserva> reservasEnVentana = reservaRepository.findByEquipoIdAndFechaRetiroBetween(
            equipoId, inicioVentana, finVentana);
        
        int cantidadReservada = reservasEnVentana.stream()
            .filter(r -> r.getEstadoReserva() == EstadoReserva.PENDIENTE)
            .mapToInt(Reserva::getCantidad)
            .sum();
        
        EquipoDeportivo equipo = equipoService.obtenerPorId(equipoId);
        return (cantidadReservada + cantidad) <= equipo.getCantidadDisponible();
    }
    
    /**
     * Obtener estadísticas de reservas
     */
    public ReservaEstadisticas obtenerEstadisticas() {
        long totalReservas = reservaRepository.count();
        long reservasPendientes = reservaRepository.countByEstadoReserva(EstadoReserva.PENDIENTE);
        long reservasCanceladas = reservaRepository.countByEstadoReserva(EstadoReserva.CANCELADA);
        long reservasConvertidas = reservaRepository.countByEstadoReserva(EstadoReserva.CONVERTIDA);
        long reservasExpiradas = reservaRepository.countByEstadoReserva(EstadoReserva.EXPIRADA);
        
        return new ReservaEstadisticas(totalReservas, reservasPendientes, reservasCanceladas, 
            reservasConvertidas, reservasExpiradas);
    }
    
    /**
     * Clase para estadísticas de reservas
     */
    public static class ReservaEstadisticas {
        private final long totalReservas;
        private final long reservasPendientes;
        private final long reservasCanceladas;
        private final long reservasConvertidas;
        private final long reservasExpiradas;
        
        public ReservaEstadisticas(long totalReservas, long reservasPendientes, long reservasCanceladas, 
                                  long reservasConvertidas, long reservasExpiradas) {
            this.totalReservas = totalReservas;
            this.reservasPendientes = reservasPendientes;
            this.reservasCanceladas = reservasCanceladas;
            this.reservasConvertidas = reservasConvertidas;
            this.reservasExpiradas = reservasExpiradas;
        }
        
        public long getTotalReservas() { return totalReservas; }
        public long getReservasPendientes() { return reservasPendientes; }
        public long getReservasCanceladas() { return reservasCanceladas; }
        public long getReservasConvertidas() { return reservasConvertidas; }
        public long getReservasExpiradas() { return reservasExpiradas; }
    }
}
