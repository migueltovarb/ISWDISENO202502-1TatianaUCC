package com.prestamos.equipos.service;

import com.prestamos.equipos.dto.equipo.EquipoRequest;
import com.prestamos.equipos.exception.BusinessException;
import com.prestamos.equipos.exception.ResourceNotFoundException;
import com.prestamos.equipos.model.EquipoDeportivo;
import com.prestamos.equipos.model.enums.EstadoEquipo;
import com.prestamos.equipos.repository.EquipoRepository;
import com.prestamos.equipos.repository.PrestamoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de equipos que implementa HU004 y HU005
 * Gestión de equipos deportivos y control de disponibilidad
 */
@Service
public class EquipoService {
    
    private final EquipoRepository equipoRepository;
    private final PrestamoRepository prestamoRepository;
    
    public EquipoService(EquipoRepository equipoRepository, PrestamoRepository prestamoRepository) {
        this.equipoRepository = equipoRepository;
        this.prestamoRepository = prestamoRepository;
    }
    
    /**
     * HU004 - Crear equipo con validaciones específicas
     */
    public EquipoDeportivo crear(EquipoRequest request) {
        // Validar que el código único no exista (HU004 - Criterio 3)
        if (equipoRepository.existsByCodigoUnico(request.getCodigoUnico())) {
            throw new BusinessException(400, "El código ya está registrado");
        }
        
        // Validar campos obligatorios (HU004 - Criterio 2)
        if (request.getCodigoUnico() == null || request.getCodigoUnico().trim().isEmpty()) {
            throw new BusinessException(400, "El código es obligatorio");
        }
        if (request.getNombre() == null || request.getNombre().trim().isEmpty()) {
            throw new BusinessException(400, "El nombre es obligatorio");
        }
        if (request.getDescripcion() == null || request.getDescripcion().trim().isEmpty()) {
            throw new BusinessException(400, "La descripción es obligatoria");
        }
        if (request.getCantidadTotal() == null || request.getCantidadTotal() <= 0) {
            throw new BusinessException(400, "La cantidad debe ser mayor a cero");
        }
        
        EquipoDeportivo equipo = new EquipoDeportivo(
            request.getCodigoUnico(),
            request.getNombre(),
            request.getDescripcion(),
            request.getCantidadTotal()
        );
        
        // Campos opcionales
        if (request.getCategoria() != null) {
            equipo.setCategoria(request.getCategoria());
        }
        if (request.getUbicacion() != null) {
            equipo.setUbicacion(request.getUbicacion());
        }
        if (request.getImagenUrl() != null) {
            equipo.setImagenUrl(request.getImagenUrl());
        }
        
        return equipoRepository.save(equipo);
    }
    
    /**
     * HU004 - Listar todos los equipos
     */
    public List<EquipoDeportivo> obtenerTodos() {
        return equipoRepository.findAll();
    }
    
    /**
     * HU005 - Consultar equipos disponibles
     */
    public List<EquipoDeportivo> obtenerDisponibles() {
        return equipoRepository.findEquiposDisponibles(EstadoEquipo.DISPONIBLE);
    }
    
    /**
     * HU004 - Obtener equipo por ID
     */
    public EquipoDeportivo obtenerPorId(String id) {
        return equipoRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.equipo(id));
    }
    
    /**
     * Obtener equipo por código único
     */
    public EquipoDeportivo obtenerPorCodigoUnico(String codigoUnico) {
        return equipoRepository.findByCodigoUnico(codigoUnico)
            .orElseThrow(() -> new ResourceNotFoundException("Equipo no encontrado con código: " + codigoUnico));
    }
    
    /**
     * HU004 - Actualizar equipo
     */
    public EquipoDeportivo actualizar(String id, EquipoRequest request) {
        EquipoDeportivo equipo = obtenerPorId(id);
        
        // Validar código único si cambió
        if (request.getCodigoUnico() != null && 
            !request.getCodigoUnico().equals(equipo.getCodigoUnico()) &&
            equipoRepository.existsByCodigoUnico(request.getCodigoUnico())) {
            throw new BusinessException(400, "El código ya está registrado");
        }
        
        // Actualizar campos
        if (request.getCodigoUnico() != null) {
            equipo.setCodigoUnico(request.getCodigoUnico());
        }
        if (request.getNombre() != null) {
            equipo.setNombre(request.getNombre());
        }
        if (request.getDescripcion() != null) {
            equipo.setDescripcion(request.getDescripcion());
        }
        if (request.getCategoria() != null) {
            equipo.setCategoria(request.getCategoria());
        }
        if (request.getUbicacion() != null) {
            equipo.setUbicacion(request.getUbicacion());
        }
        if (request.getImagenUrl() != null) {
            equipo.setImagenUrl(request.getImagenUrl());
        }
        
        // Actualizar cantidad total si cambió
        if (request.getCantidadTotal() != null && !request.getCantidadTotal().equals(equipo.getCantidadTotal())) {
            int diferencia = request.getCantidadTotal() - equipo.getCantidadTotal();
            equipo.setCantidadTotal(request.getCantidadTotal());
            
            // Ajustar cantidad disponible
            int nuevaDisponible = equipo.getCantidadDisponible() + diferencia;
            if (nuevaDisponible < 0) {
                throw new BusinessException(400, "No se puede reducir la cantidad total por debajo de los préstamos activos");
            }
            equipo.setCantidadDisponible(nuevaDisponible);
            
            // Actualizar estado según disponibilidad
            if (equipo.getCantidadDisponible() > 0) {
                equipo.setEstadoEquipo(EstadoEquipo.DISPONIBLE);
            } else {
                equipo.setEstadoEquipo(EstadoEquipo.PRESTADO);
            }
        }
        
        return equipoRepository.save(equipo);
    }
    
    /**
     * HU004 - Eliminar equipo
     */
    public void eliminar(String id) {
        EquipoDeportivo equipo = obtenerPorId(id);
        
        // Validar que no tenga préstamos activos
        long prestamosActivos = prestamoRepository.findByEquipoIdAndEstadoPrestamo(
            id, com.prestamos.equipos.model.enums.EstadoPrestamo.ACTIVO).size();
        
        if (prestamosActivos > 0) {
            throw new BusinessException(400, "No se puede eliminar un equipo con préstamos activos");
        }
        
        equipoRepository.deleteById(id);
    }
    
    /**
     * HU005 - Verificar disponibilidad de equipo
     */
    public boolean verificarDisponibilidad(String equipoId, int cantidadSolicitada) {
        EquipoDeportivo equipo = obtenerPorId(equipoId);
        return equipo.puedePrestar(cantidadSolicitada);
    }
    
    /**
     * Reducir disponibilidad al realizar préstamo
     */
    public void reducirDisponibilidad(String equipoId, int cantidad) {
        EquipoDeportivo equipo = obtenerPorId(equipoId);
        
        if (!equipo.puedePrestar(cantidad)) {
            throw new BusinessException(400, "Equipo sin disponibilidad");
        }
        
        equipo.prestar(cantidad);
        equipoRepository.save(equipo);
    }
    
    /**
     * Aumentar disponibilidad al realizar devolución
     */
    public void aumentarDisponibilidad(String equipoId, int cantidad) {
        EquipoDeportivo equipo = obtenerPorId(equipoId);
        equipo.devolver(cantidad);
        equipoRepository.save(equipo);
    }
    
    /**
     * Obtener equipos por categoría
     */
    public List<EquipoDeportivo> obtenerPorCategoria(String categoria) {
        return equipoRepository.findByCategoria(categoria);
    }
    
    /**
     * Buscar equipos por nombre
     */
    public List<EquipoDeportivo> buscarPorNombre(String nombre) {
        return equipoRepository.findByNombreContainingIgnoreCase(nombre);
    }
    
    /**
     * Obtener equipos por estado
     */
    public List<EquipoDeportivo> obtenerPorEstado(EstadoEquipo estado) {
        return equipoRepository.findByEstadoEquipo(estado);
    }
    
    /**
     * Cambiar estado de equipo (mantenimiento, baja, etc.)
     */
    public EquipoDeportivo cambiarEstado(String equipoId, EstadoEquipo nuevoEstado) {
        EquipoDeportivo equipo = obtenerPorId(equipoId);
        
        // Validar que no tenga préstamos activos si se va a mantenimiento o baja
        if ((nuevoEstado == EstadoEquipo.EN_MANTENIMIENTO || nuevoEstado == EstadoEquipo.DADO_DE_BAJA) &&
            equipo.getCantidadDisponible() < equipo.getCantidadTotal()) {
            throw new BusinessException(400, "No se puede cambiar el estado de un equipo con préstamos activos");
        }
        
        equipo.setEstadoEquipo(nuevoEstado);
        return equipoRepository.save(equipo);
    }
}
