package com.prestamos.equipos.service;

import com.prestamos.equipos.config.AppConfig;
import com.prestamos.equipos.exception.BusinessException;
import com.prestamos.equipos.exception.ResourceNotFoundException;
import com.prestamos.equipos.model.Sancion;
import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.repository.SancionRepository;
import com.prestamos.equipos.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de sanciones que implementa HU011
 * Gestión automática y manual de sanciones
 */
@Service
public class SancionService {
    
    private final SancionRepository sancionRepository;
    private final UsuarioRepository usuarioRepository;
    private final AppConfig.SancionProperties sancionProperties;
    private final NotificacionService notificacionService;
    
    public SancionService(SancionRepository sancionRepository,
                         UsuarioRepository usuarioRepository,
                         AppConfig.SancionProperties sancionProperties,
                         NotificacionService notificacionService) {
        this.sancionRepository = sancionRepository;
        this.usuarioRepository = usuarioRepository;
        this.sancionProperties = sancionProperties;
        this.notificacionService = notificacionService;
    }
    
    /**
     * HU011 - Crear sanción manual
     */
    public Sancion crearSancion(String usuarioId, String motivo, Integer diasSancion, String responsableId) {
        // Validar que el usuario existe
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> ResourceNotFoundException.usuario(usuarioId));
        
        // Validar que el responsable existe
        Usuario responsable = usuarioRepository.findById(responsableId)
            .orElseThrow(() -> ResourceNotFoundException.usuario(responsableId));
        
        // Verificar si ya tiene una sanción vigente
        List<Sancion> sancionesVigentes = sancionRepository.findSancionesVigentesByUsuario(
            usuarioId, LocalDateTime.now());
        
        if (!sancionesVigentes.isEmpty()) {
            throw new BusinessException(400, "El usuario ya tiene una sanción vigente");
        }
        
        // Crear la sanción
        Sancion sancion = new Sancion(usuarioId, motivo, diasSancion, responsableId);
        sancion.setNombreUsuario(usuario.getNombre());
        sancion.setNombreResponsable(responsable.getNombre());
        
        sancion = sancionRepository.save(sancion);
        
        // Actualizar estado del usuario
        usuario.setSancionado(true);
        usuario.setFechaFinSancion(sancion.getFechaFin());
        usuario.agregarAlHistorial("SANCION", 
            String.format("Sanción aplicada: %s (%d días)", motivo, diasSancion));
        usuarioRepository.save(usuario);
        
        // Enviar notificación
        notificacionService.enviarNotificacionSancionAplicada(usuarioId, motivo, diasSancion);
        
        return sancion;
    }
    
    /**
     * HU011 - Crear sanción automática por retraso en devolución
     */
    public Sancion crearSancionPorRetraso(String usuarioId, String prestamoId, int diasRetraso, String responsableId) {
        // Calcular días de sanción según configuración
        int diasSancion = Math.min(diasRetraso * sancionProperties.getDiasPorRetraso(), 
                                  sancionProperties.getSancionMaximaDias());
        
        String motivo = String.format("Retraso en devolución de %d días", diasRetraso);
        
        return crearSancion(usuarioId, motivo, diasSancion, responsableId);
    }
    
    /**
     * Obtener sanción por ID
     */
    public Sancion obtenerPorId(String id) {
        return sancionRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.sancion(id));
    }
    
    /**
     * Obtener todas las sanciones
     */
    public List<Sancion> obtenerTodas() {
        return sancionRepository.findAll();
    }
    
    /**
     * Obtener sanciones por usuario
     */
    public List<Sancion> obtenerPorUsuario(String usuarioId) {
        return sancionRepository.findByUsuarioId(usuarioId);
    }
    
    /**
     * Obtener sanciones vigentes
     */
    public List<Sancion> obtenerSancionesVigentes() {
        return sancionRepository.findSancionesVigentes(LocalDateTime.now());
    }
    
    /**
     * Obtener sanciones vigentes por usuario
     */
    public List<Sancion> obtenerSancionesVigentesByUsuario(String usuarioId) {
        return sancionRepository.findSancionesVigentesByUsuario(usuarioId, LocalDateTime.now());
    }
    
    /**
     * Verificar si un usuario tiene sanciones vigentes
     */
    public boolean usuarioTieneSancionVigente(String usuarioId) {
        return sancionRepository.countSancionesVigentesByUsuario(usuarioId, LocalDateTime.now()) > 0;
    }
    
    /**
     * Finalizar sanción manualmente
     */
    public Sancion finalizarSancion(String sancionId, String responsableId) {
        Sancion sancion = obtenerPorId(sancionId);
        
        if (!sancion.estaVigente()) {
            throw new BusinessException(400, "La sanción ya no está vigente");
        }
        
        // Validar responsable
        Usuario responsable = usuarioRepository.findById(responsableId)
            .orElseThrow(() -> ResourceNotFoundException.usuario(responsableId));
        
        // Finalizar sanción
        sancion.finalizar();
        sancion.setObservaciones("Sanción finalizada manualmente por: " + responsable.getNombre());
        sancion = sancionRepository.save(sancion);
        
        // Actualizar usuario si no tiene más sanciones vigentes
        actualizarEstadoSancionUsuario(sancion.getUsuarioId());
        
        // Agregar al historial del usuario
        Usuario usuario = usuarioRepository.findById(sancion.getUsuarioId()).orElse(null);
        if (usuario != null) {
            usuario.agregarAlHistorial("SANCION_FINALIZADA", "Sanción finalizada manualmente");
            usuarioRepository.save(usuario);
        }
        
        return sancion;
    }
    
    /**
     * Extender sanción
     */
    public Sancion extenderSancion(String sancionId, int diasAdicionales, String responsableId) {
        Sancion sancion = obtenerPorId(sancionId);
        
        if (!sancion.estaVigente()) {
            throw new BusinessException(400, "La sanción ya no está vigente");
        }
        
        // Validar responsable
        Usuario responsable = usuarioRepository.findById(responsableId)
            .orElseThrow(() -> ResourceNotFoundException.usuario(responsableId));
        
        // Extender sanción
        sancion.extender(diasAdicionales);
        sancion.setObservaciones(String.format("Sanción extendida %d días por: %s", 
            diasAdicionales, responsable.getNombre()));
        sancion = sancionRepository.save(sancion);
        
        // Actualizar fecha fin en usuario
        Usuario usuario = usuarioRepository.findById(sancion.getUsuarioId()).orElse(null);
        if (usuario != null) {
            usuario.setFechaFinSancion(sancion.getFechaFin());
            usuario.agregarAlHistorial("SANCION_EXTENDIDA", 
                String.format("Sanción extendida %d días", diasAdicionales));
            usuarioRepository.save(usuario);
        }
        
        return sancion;
    }
    
    /**
     * Procesar sanciones expiradas (tarea automática)
     */
    public void procesarSancionesExpiradas() {
        List<Sancion> sancionesExpiradas = sancionRepository.findSancionesExpiradas(LocalDateTime.now());
        
        for (Sancion sancion : sancionesExpiradas) {
            sancion.finalizar();
            sancionRepository.save(sancion);
            
            // Actualizar estado del usuario
            actualizarEstadoSancionUsuario(sancion.getUsuarioId());
        }
    }
    
    /**
     * Actualizar estado de sanción del usuario
     */
    private void actualizarEstadoSancionUsuario(String usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario == null) return;
        
        // Verificar si tiene sanciones vigentes
        boolean tieneSancionVigente = usuarioTieneSancionVigente(usuarioId);
        
        usuario.setSancionado(tieneSancionVigente);
        if (!tieneSancionVigente) {
            usuario.setFechaFinSancion(null);
            usuario.agregarAlHistorial("SANCION_EXPIRADA", "Sanción expirada automáticamente");
        }
        
        usuarioRepository.save(usuario);
    }
    
    /**
     * Obtener sanciones por rango de fechas
     */
    public List<Sancion> obtenerPorFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return sancionRepository.findByFechaCreacionBetween(fechaInicio, fechaFin);
    }
    
    /**
     * Obtener estadísticas de sanciones
     */
    public SancionEstadisticas obtenerEstadisticas() {
        long totalSanciones = sancionRepository.count();
        long sancionesVigentes = sancionRepository.countSancionesVigentes(LocalDateTime.now());
        long sancionesFinalizadas = totalSanciones - sancionesVigentes;
        
        return new SancionEstadisticas(totalSanciones, sancionesVigentes, sancionesFinalizadas);
    }
    
    /**
     * Clase para estadísticas de sanciones
     */
    public static class SancionEstadisticas {
        private final long totalSanciones;
        private final long sancionesVigentes;
        private final long sancionesFinalizadas;
        
        public SancionEstadisticas(long totalSanciones, long sancionesVigentes, long sancionesFinalizadas) {
            this.totalSanciones = totalSanciones;
            this.sancionesVigentes = sancionesVigentes;
            this.sancionesFinalizadas = sancionesFinalizadas;
        }
        
        public long getTotalSanciones() { return totalSanciones; }
        public long getSancionesVigentes() { return sancionesVigentes; }
        public long getSancionesFinalizadas() { return sancionesFinalizadas; }
    }
}