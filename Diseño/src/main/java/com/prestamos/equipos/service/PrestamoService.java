package com.prestamos.equipos.service;

import com.prestamos.equipos.config.AppConfig;
import com.prestamos.equipos.exception.BusinessException;
import com.prestamos.equipos.exception.ResourceNotFoundException;
import com.prestamos.equipos.model.EquipoDeportivo;
import com.prestamos.equipos.model.Prestamo;
import com.prestamos.equipos.model.Reserva;
import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.model.enums.EstadoPrestamo;
import com.prestamos.equipos.repository.PrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de préstamos que implementa HU007 y HU008
 * Registro de préstamos y devoluciones
 */
@Service
public class PrestamoService {
    
    private final PrestamoRepository prestamoRepository;
    private final EquipoService equipoService;
    private final UsuarioService usuarioService;
    private final ReservaService reservaService;
    private final DevolucionService devolucionService;
    private final NotificacionService notificacionService;
    private final AppConfig.PrestamoProperties prestamoProperties;
    
    public PrestamoService(PrestamoRepository prestamoRepository, 
                          EquipoService equipoService, 
                          UsuarioService usuarioService, 
                          ReservaService reservaService,
                          DevolucionService devolucionService,
                          NotificacionService notificacionService,
                          AppConfig.PrestamoProperties prestamoProperties) {
        this.prestamoRepository = prestamoRepository;
        this.equipoService = equipoService;
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
        this.devolucionService = devolucionService;
        this.notificacionService = notificacionService;
        this.prestamoProperties = prestamoProperties;
    }
    
    /**
     * HU007 - Registrar préstamo con todas las validaciones
     */
    @Transactional
    public Prestamo crear(String usuarioId, String equipoId, String responsableId, 
                         LocalDateTime fechaDevolucionEsperada, String reservaId, Integer cantidad) {
        
        // Validar que el usuario existe (HU007 - Si estudiante no existe → 404)
        Usuario usuario = usuarioService.obtenerPorId(usuarioId);
        
        // Validar que el equipo existe (HU007 - Si el equipo no existe → 404)
        EquipoDeportivo equipo = equipoService.obtenerPorId(equipoId);
        
        // Validar que el responsable existe
        Usuario responsable = usuarioService.obtenerPorId(responsableId);
        
        // Validar que el usuario no esté sancionado
        if (usuario.estaSancionado()) {
            throw new BusinessException(403, "Usuario sancionado, no puede recibir préstamos");
        }
        
        // Validar límite de préstamos por usuario (HU007 - Criterio 4)
        long prestamosActivos = prestamoRepository.countPrestamosActivosByUsuario(usuarioId);
        if (prestamosActivos >= prestamoProperties.getLimitePorUsuario()) {
            throw new BusinessException(400, "Límite de préstamos alcanzado");
        }
        
        // Validar disponibilidad del equipo (HU007 - Si el equipo no está disponible)
        int cantidadSolicitada = cantidad != null ? cantidad : 1;
        if (!equipoService.verificarDisponibilidad(equipoId, cantidadSolicitada)) {
            throw new BusinessException(400, "Equipo sin disponibilidad");
        }
        
        // Si viene de una reserva, validarla y marcarla como convertida
        if (reservaId != null) {
            Reserva reserva = reservaService.obtenerPorId(reservaId);
            
            if (!reserva.puedeConvertirseEnPrestamo()) {
                throw new BusinessException(400, "La reserva no puede convertirse en préstamo");
            }
            
            if (!reserva.getUsuarioId().equals(usuarioId)) {
                throw new BusinessException(400, "La reserva no pertenece al usuario");
            }
            
            reservaService.marcarComoConvertida(reservaId);
        }
        
        // Calcular fecha de devolución si no se proporciona
        if (fechaDevolucionEsperada == null) {
            fechaDevolucionEsperada = LocalDateTime.now().plusDays(prestamoProperties.getDiasPrestamoDefault());
        }
        
        // Crear préstamo
        Prestamo prestamo = new Prestamo(usuarioId, equipoId, responsableId, fechaDevolucionEsperada);
        prestamo.setReservaId(reservaId);
        prestamo.setCantidad(cantidadSolicitada);
        prestamo.setNombreEquipo(equipo.getNombre());
        prestamo.setNombreUsuario(usuario.getNombre());
        prestamo.setNombreResponsable(responsable.getNombre());
        
        // Reducir disponibilidad del equipo
        equipoService.reducirDisponibilidad(equipoId, cantidadSolicitada);
        
        // Guardar préstamo
        prestamo = prestamoRepository.save(prestamo);
        
        // Actualizar contador de préstamos activos del usuario
        usuario.setPrestamosActivos(usuario.getPrestamosActivos() + 1);
        usuario.agregarAlHistorial("PRESTAMO", 
            String.format("Préstamo registrado: %s", equipo.getNombre()));
        usuarioService.actualizar(usuarioId, usuario);
        
        // Enviar notificación de préstamo registrado
        notificacionService.enviarNotificacionPrestamoRegistrado(usuarioId, 
            equipo.getNombre(), fechaDevolucionEsperada);
        
        return prestamo;
    }
    
    /**
     * HU008 - Registrar devolución (delegado a DevolucionService)
     */
    @Transactional
    public void registrarDevolucion(String prestamoId, String responsableId, String observaciones) {
        // Delegar al servicio de devoluciones que maneja toda la lógica
        devolucionService.registrarDevolucion(prestamoId, responsableId, observaciones);
    }
    
    /**
     * Obtener préstamo por ID
     */
    public Prestamo obtenerPorId(String id) {
        return prestamoRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.prestamo(id));
    }
    
    /**
     * Obtener préstamos por usuario
     */
    public List<Prestamo> obtenerPorUsuario(String usuarioId) {
        return prestamoRepository.findByUsuarioId(usuarioId);
    }
    
    /**
     * Obtener préstamos activos por usuario
     */
    public List<Prestamo> obtenerPrestamosActivosPorUsuario(String usuarioId) {
        return prestamoRepository.findPrestamosActivosByUsuario(usuarioId);
    }
    
    /**
     * Obtener todos los préstamos
     */
    public List<Prestamo> obtenerTodos() {
        return prestamoRepository.findAll();
    }
    
    /**
     * Obtener préstamos por estado
     */
    public List<Prestamo> obtenerPorEstado(EstadoPrestamo estado) {
        return prestamoRepository.findByEstadoPrestamo(estado);
    }
    
    /**
     * Obtener préstamos activos
     */
    public List<Prestamo> obtenerPrestamosActivos() {
        return prestamoRepository.findByEstadoPrestamo(EstadoPrestamo.ACTIVO);
    }
    
    /**
     * Obtener préstamos atrasados
     */
    public List<Prestamo> obtenerPrestamosAtrasados() {
        return prestamoRepository.findPrestamosAtrasados(LocalDateTime.now());
    }
    
    /**
     * Obtener préstamos próximos a vencer
     */
    public List<Prestamo> obtenerPrestamosProximosAVencer(int diasAntes) {
        LocalDateTime fechaInicio = LocalDateTime.now();
        LocalDateTime fechaFin = fechaInicio.plusDays(diasAntes);
        return prestamoRepository.findPrestamosProximosAVencer(fechaInicio, fechaFin);
    }
    
    /**
     * Obtener préstamos por responsable
     */
    public List<Prestamo> obtenerPorResponsable(String responsableId) {
        return prestamoRepository.findByResponsableId(responsableId);
    }
    
    /**
     * Obtener préstamos por equipo
     */
    public List<Prestamo> obtenerPorEquipo(String equipoId) {
        return prestamoRepository.findByEquipoId(equipoId);
    }
    
    /**
     * Obtener historial de préstamos por usuario con filtro de fechas
     */
    public List<Prestamo> obtenerHistorialPorUsuario(String usuarioId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        if (fechaInicio != null && fechaFin != null) {
            return prestamoRepository.findHistorialByUsuarioAndFechas(usuarioId, fechaInicio, fechaFin);
        }
        return prestamoRepository.findHistorialByUsuario(usuarioId);
    }
    
    /**
     * Procesar préstamos atrasados (tarea automática)
     */
    @Transactional
    public void procesarPrestamosAtrasados() {
        List<Prestamo> prestamosAtrasados = obtenerPrestamosAtrasados();
        
        for (Prestamo prestamo : prestamosAtrasados) {
            // Marcar como atrasado si aún está activo
            if (prestamo.getEstadoPrestamo() == EstadoPrestamo.ACTIVO) {
                prestamo.marcarComoAtrasado();
                prestamoRepository.save(prestamo);
                
                // Enviar notificación de retraso
                notificacionService.enviarAvisoRetraso(prestamo.getUsuarioId(), 
                    prestamo.getNombreEquipo(), prestamo.getDiasRetraso());
            }
        }
    }
    
    /**
     * Enviar recordatorios de devolución
     */
    public void enviarRecordatoriosDevoluciones() {
        List<Prestamo> prestamosProximosAVencer = obtenerPrestamosProximosAVencer(
            prestamoProperties.getDiasRecordatorio());
        
        for (Prestamo prestamo : prestamosProximosAVencer) {
            notificacionService.enviarRecordatorioDevolucion(prestamo.getUsuarioId(), 
                prestamo.getNombreEquipo(), prestamo.getFechaHoraDevolucionEsperada());
        }
    }
    
    /**
     * Verificar si un usuario puede realizar un préstamo
     */
    public boolean usuarioPuedeRealizarPrestamo(String usuarioId) {
        return usuarioService.puedeRealizarPrestamo(usuarioId, prestamoProperties.getLimitePorUsuario());
    }
    
    /**
     * Obtener estadísticas de préstamos
     */
    public PrestamoEstadisticas obtenerEstadisticas() {
        long totalPrestamos = prestamoRepository.count();
        long prestamosActivos = prestamoRepository.countByEstadoPrestamo(EstadoPrestamo.ACTIVO);
        long prestamosDevueltos = prestamoRepository.countByEstadoPrestamo(EstadoPrestamo.DEVUELTO);
        long prestamosAtrasados = prestamoRepository.countByEstadoPrestamo(EstadoPrestamo.ATRASADO);
        
        return new PrestamoEstadisticas(totalPrestamos, prestamosActivos, prestamosDevueltos, prestamosAtrasados);
    }
    
    /**
     * Clase para estadísticas de préstamos
     */
    public static class PrestamoEstadisticas {
        private final long totalPrestamos;
        private final long prestamosActivos;
        private final long prestamosDevueltos;
        private final long prestamosAtrasados;
        
        public PrestamoEstadisticas(long totalPrestamos, long prestamosActivos, 
                                   long prestamosDevueltos, long prestamosAtrasados) {
            this.totalPrestamos = totalPrestamos;
            this.prestamosActivos = prestamosActivos;
            this.prestamosDevueltos = prestamosDevueltos;
            this.prestamosAtrasados = prestamosAtrasados;
        }
        
        public long getTotalPrestamos() { return totalPrestamos; }
        public long getPrestamosActivos() { return prestamosActivos; }
        public long getPrestamosDevueltos() { return prestamosDevueltos; }
        public long getPrestamosAtrasados() { return prestamosAtrasados; }
    }
}
