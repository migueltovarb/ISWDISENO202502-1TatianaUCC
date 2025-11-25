package com.prestamos.equipos.service;

import com.prestamos.equipos.exception.BusinessException;
import com.prestamos.equipos.exception.ResourceNotFoundException;
import com.prestamos.equipos.model.Devolucion;
import com.prestamos.equipos.model.Prestamo;
import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.model.enums.EstadoPrestamo;
import com.prestamos.equipos.repository.DevolucionRepository;
import com.prestamos.equipos.repository.PrestamoRepository;
import com.prestamos.equipos.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de devoluciones que implementa HU008
 * Registro de devoluciones de equipos
 */
@Service
public class DevolucionService {
    
    private final DevolucionRepository devolucionRepository;
    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EquipoService equipoService;
    private final SancionService sancionService;
    private final NotificacionService notificacionService;
    
    public DevolucionService(DevolucionRepository devolucionRepository,
                           PrestamoRepository prestamoRepository,
                           UsuarioRepository usuarioRepository,
                           EquipoService equipoService,
                           SancionService sancionService,
                           NotificacionService notificacionService) {
        this.devolucionRepository = devolucionRepository;
        this.prestamoRepository = prestamoRepository;
        this.usuarioRepository = usuarioRepository;
        this.equipoService = equipoService;
        this.sancionService = sancionService;
        this.notificacionService = notificacionService;
    }
    
    /**
     * HU008 - Registrar devolución de equipo
     */
    public Devolucion registrarDevolucion(String prestamoId, String responsableId, String observaciones) {
        // Validar que el préstamo existe y puede ser devuelto
        Prestamo prestamo = prestamoRepository.findById(prestamoId)
            .orElseThrow(() -> ResourceNotFoundException.prestamo(prestamoId));
        
        if (!prestamo.puedeSerDevuelto()) {
            throw new BusinessException(400, "El préstamo no puede ser devuelto en su estado actual");
        }
        
        // Verificar que no existe ya una devolución para este préstamo
        if (devolucionRepository.findByPrestamoId(prestamoId).isPresent()) {
            throw new BusinessException(400, "Ya existe una devolución registrada para este préstamo");
        }
        
        // Validar que el responsable existe
        Usuario responsable = usuarioRepository.findById(responsableId)
            .orElseThrow(() -> ResourceNotFoundException.usuario(responsableId));
        
        // Crear la devolución
        Devolucion devolucion = new Devolucion(prestamoId, responsableId);
        devolucion.setNombreResponsable(responsable.getNombre());
        devolucion.setObservaciones(observaciones);
        
        // Calcular si hubo retraso
        devolucion.calcularRetraso(prestamo.getFechaHoraDevolucionEsperada());
        
        // Guardar la devolución
        devolucion = devolucionRepository.save(devolucion);
        
        // Actualizar el estado del préstamo
        prestamo.marcarComoDevuelto();
        prestamoRepository.save(prestamo);
        
        // Aumentar la disponibilidad del equipo
        equipoService.aumentarDisponibilidad(prestamo.getEquipoId(), prestamo.getCantidad());
        
        // Actualizar contador de préstamos activos del usuario
        Usuario usuario = usuarioRepository.findById(prestamo.getUsuarioId()).orElse(null);
        if (usuario != null) {
            usuario.setPrestamosActivos(usuario.getPrestamosActivos() - 1);
            usuario.agregarAlHistorial("DEVOLUCION", 
                String.format("Devolución de equipo: %s", prestamo.getNombreEquipo()));
            usuarioRepository.save(usuario);
        }
        
        // Si hubo retraso, crear sanción automática
        if (devolucion.getDevolucionTardia()) {
            sancionService.crearSancionPorRetraso(prestamo.getUsuarioId(), prestamoId, 
                devolucion.getDiasRetraso().intValue(), responsableId);
        }
        
        // Enviar notificación de devolución registrada
        notificacionService.enviarNotificacionDevolucionRegistrada(prestamo.getUsuarioId(), 
            prestamo.getNombreEquipo(), devolucion.getDevolucionTardia());
        
        return devolucion;
    }
    
    /**
     * Obtener devolución por ID de préstamo
     */
    public Devolucion obtenerPorPrestamoId(String prestamoId) {
        return devolucionRepository.findByPrestamoId(prestamoId)
            .orElseThrow(() -> new ResourceNotFoundException("Devolución no encontrada para el préstamo: " + prestamoId));
    }
    
    /**
     * Obtener todas las devoluciones
     */
    public List<Devolucion> obtenerTodas() {
        return devolucionRepository.findAll();
    }
    
    /**
     * Obtener devoluciones por responsable
     */
    public List<Devolucion> obtenerPorResponsable(String responsableId) {
        return devolucionRepository.findByResponsableDevolucionId(responsableId);
    }
    
    /**
     * Obtener devoluciones tardías
     */
    public List<Devolucion> obtenerDevolucionesTardias() {
        return devolucionRepository.findByDevolucionTardia(true);
    }
    
    /**
     * Obtener devoluciones por rango de fechas
     */
    public List<Devolucion> obtenerPorFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return devolucionRepository.findByFechaHoraDevolucionRealBetween(fechaInicio, fechaFin);
    }
    
    /**
     * Obtener estadísticas de devoluciones
     */
    public DevolucionEstadisticas obtenerEstadisticas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        List<Devolucion> devoluciones = obtenerPorFechas(fechaInicio, fechaFin);
        
        long totalDevoluciones = devoluciones.size();
        long devolucionesTardias = devoluciones.stream()
            .mapToLong(d -> d.getDevolucionTardia() ? 1 : 0)
            .sum();
        
        double porcentajeTardias = totalDevoluciones > 0 ? 
            (double) devolucionesTardias / totalDevoluciones * 100 : 0;
        
        double promedioDiasRetraso = devoluciones.stream()
            .filter(Devolucion::getDevolucionTardia)
            .mapToLong(Devolucion::getDiasRetraso)
            .average()
            .orElse(0.0);
        
        return new DevolucionEstadisticas(totalDevoluciones, devolucionesTardias, 
            porcentajeTardias, promedioDiasRetraso);
    }
    
    /**
     * Clase para estadísticas de devoluciones
     */
    public static class DevolucionEstadisticas {
        private final long totalDevoluciones;
        private final long devolucionesTardias;
        private final double porcentajeTardias;
        private final double promedioDiasRetraso;
        
        public DevolucionEstadisticas(long totalDevoluciones, long devolucionesTardias, 
                                    double porcentajeTardias, double promedioDiasRetraso) {
            this.totalDevoluciones = totalDevoluciones;
            this.devolucionesTardias = devolucionesTardias;
            this.porcentajeTardias = porcentajeTardias;
            this.promedioDiasRetraso = promedioDiasRetraso;
        }
        
        public long getTotalDevoluciones() { return totalDevoluciones; }
        public long getDevolucionesTardias() { return devolucionesTardias; }
        public double getPorcentajeTardias() { return porcentajeTardias; }
        public double getPromedioDiasRetraso() { return promedioDiasRetraso; }
    }
}