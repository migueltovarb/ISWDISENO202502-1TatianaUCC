package com.prestamos.equipos.service;

import com.prestamos.equipos.config.AppConfig;
import com.prestamos.equipos.exception.BusinessException;
import com.prestamos.equipos.exception.ResourceNotFoundException;
import com.prestamos.equipos.model.Reporte;
import com.prestamos.equipos.model.Usuario;
import com.prestamos.equipos.model.enums.TipoReporte;
import com.prestamos.equipos.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio de reportes que implementa HU012
 * Generación de reportes en PDF y Excel
 */
@Service
public class ReporteService {
    
    private final ReporteRepository reporteRepository;
    private final UsuarioRepository usuarioRepository;
    private final EquipoRepository equipoRepository;
    private final PrestamoRepository prestamoRepository;
    private final ReservaRepository reservaRepository;
    private final SancionRepository sancionRepository;
    private final DevolucionRepository devolucionRepository;
    private final AppConfig.ReporteProperties reporteProperties;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public ReporteService(ReporteRepository reporteRepository,
                         UsuarioRepository usuarioRepository,
                         EquipoRepository equipoRepository,
                         PrestamoRepository prestamoRepository,
                         ReservaRepository reservaRepository,
                         SancionRepository sancionRepository,
                         DevolucionRepository devolucionRepository,
                         AppConfig.ReporteProperties reporteProperties) {
        this.reporteRepository = reporteRepository;
        this.usuarioRepository = usuarioRepository;
        this.equipoRepository = equipoRepository;
        this.prestamoRepository = prestamoRepository;
        this.reservaRepository = reservaRepository;
        this.sancionRepository = sancionRepository;
        this.devolucionRepository = devolucionRepository;
        this.reporteProperties = reporteProperties;
    }
    
    /**
     * HU012 - Generar reporte en Excel
     */
    public Reporte generarReporteExcel(TipoReporte tipoReporte, LocalDateTime fechaInicio, 
                                      LocalDateTime fechaFin, String usuarioGeneradorId) {
        try {
            // Validar usuario generador
            Usuario usuarioGenerador = usuarioRepository.findById(usuarioGeneradorId)
                .orElseThrow(() -> ResourceNotFoundException.usuario(usuarioGeneradorId));
            
            // Crear reporte
            Reporte reporte = new Reporte(tipoReporte, fechaInicio, fechaFin, usuarioGeneradorId);
            reporte.setNombreUsuarioGenerador(usuarioGenerador.getNombre());
            reporte.setFormatoArchivo("EXCEL");
            
            // Generar contenido según tipo
            byte[] contenidoExcel = generarContenidoExcel(tipoReporte, fechaInicio, fechaFin, reporte);
            
            // Guardar archivo
            String nombreArchivo = generarNombreArchivo(tipoReporte, "xlsx");
            Path rutaArchivo = guardarArchivo(nombreArchivo, contenidoExcel);
            
            // Completar información del reporte
            reporte.setNombreArchivo(nombreArchivo);
            reporte.setRutaArchivo(rutaArchivo.toString());
            reporte.setTamañoArchivo((long) contenidoExcel.length);
            reporte.setDescripcion(generarDescripcionReporte(tipoReporte, fechaInicio, fechaFin));
            
            return reporteRepository.save(reporte);
            
        } catch (Exception e) {
            throw new BusinessException(500, "Error al generar reporte Excel: " + e.getMessage());
        }
    }
    
    /**
     * Generar contenido Excel según tipo de reporte
     */
    private byte[] generarContenidoExcel(TipoReporte tipoReporte, LocalDateTime fechaInicio, 
                                        LocalDateTime fechaFin, Reporte reporte) throws IOException {
        
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            Sheet sheet = workbook.createSheet(tipoReporte.name());
            
            switch (tipoReporte) {
                case PRESTAMOS_ACTIVOS -> generarReportePrestamosActivos(sheet, reporte);
                case RESERVAS_PENDIENTES -> generarReporteReservasPendientes(sheet, reporte);
                case SANCIONES_VIGENTES -> generarReporteSancionesVigentes(sheet, reporte);
                case HISTORIAL_PRESTAMOS -> generarReporteHistorialPrestamos(sheet, fechaInicio, fechaFin, reporte);
                case EQUIPOS_DISPONIBLES -> generarReporteEquiposDisponibles(sheet, reporte);
                case USUARIOS_SANCIONADOS -> generarReporteUsuariosSancionados(sheet, reporte);
                case ESTADISTICAS_MENSUALES -> generarReporteEstadisticasMensuales(sheet, fechaInicio, fechaFin, reporte);
                case RETRASOS_DEVOLUCIONES -> generarReporteRetrasosDevoluciones(sheet, fechaInicio, fechaFin, reporte);
                default -> throw new BusinessException(400, "Tipo de reporte no soportado: " + tipoReporte);
            }
            
            workbook.write(out);
            return out.toByteArray();
        }
    }
    
    /**
     * Generar reporte de préstamos activos
     */
    private void generarReportePrestamosActivos(Sheet sheet, Reporte reporte) {
        var prestamos = prestamoRepository.findByEstadoPrestamo(
            com.prestamos.equipos.model.enums.EstadoPrestamo.ACTIVO);
        
        // Crear encabezados
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID Préstamo", "Usuario", "Equipo", "Fecha Préstamo", "Fecha Vencimiento", "Días Restantes"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        // Llenar datos
        int rowNum = 1;
        for (var prestamo : prestamos) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(prestamo.getId());
            row.createCell(1).setCellValue(prestamo.getNombreUsuario());
            row.createCell(2).setCellValue(prestamo.getNombreEquipo());
            row.createCell(3).setCellValue(prestamo.getFechaHoraPrestamo().format(FORMATTER));
            row.createCell(4).setCellValue(prestamo.getFechaHoraDevolucionEsperada().format(FORMATTER));
            
            long diasRestantes = java.time.Duration.between(LocalDateTime.now(), 
                prestamo.getFechaHoraDevolucionEsperada()).toDays();
            row.createCell(5).setCellValue(diasRestantes);
        }
        
        reporte.setTotalRegistros(prestamos.size());
        
        // Estadísticas
        Map<String, Object> estadisticas = new HashMap<>();
        estadisticas.put("totalPrestamosActivos", prestamos.size());
        estadisticas.put("prestamosProximosAVencer", prestamos.stream()
            .mapToLong(p -> java.time.Duration.between(LocalDateTime.now(), 
                p.getFechaHoraDevolucionEsperada()).toDays() <= 1 ? 1 : 0)
            .sum());
        reporte.setEstadisticas(estadisticas);
    }
    
    /**
     * Generar reporte de reservas pendientes
     */
    private void generarReporteReservasPendientes(Sheet sheet, Reporte reporte) {
        var reservas = reservaRepository.findByEstadoReserva(
            com.prestamos.equipos.model.enums.EstadoReserva.PENDIENTE);
        
        // Crear encabezados
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID Reserva", "Usuario", "Equipo", "Fecha Reserva", "Fecha Retiro", "Estado"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        // Llenar datos
        int rowNum = 1;
        for (var reserva : reservas) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(reserva.getId());
            row.createCell(1).setCellValue(reserva.getNombreUsuario());
            row.createCell(2).setCellValue(reserva.getNombreEquipo());
            row.createCell(3).setCellValue(reserva.getFechaReserva().format(FORMATTER));
            row.createCell(4).setCellValue(reserva.getFechaRetiro().format(FORMATTER));
            row.createCell(5).setCellValue(reserva.getEstadoReserva().name());
        }
        
        reporte.setTotalRegistros(reservas.size());
    }
    
    /**
     * Generar reporte de sanciones vigentes
     */
    private void generarReporteSancionesVigentes(Sheet sheet, Reporte reporte) {
        var sanciones = sancionRepository.findSancionesVigentes(LocalDateTime.now());
        
        // Crear encabezados
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID Sanción", "Usuario", "Motivo", "Fecha Inicio", "Fecha Fin", "Días Restantes"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        // Llenar datos
        int rowNum = 1;
        for (var sancion : sanciones) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(sancion.getId());
            row.createCell(1).setCellValue(sancion.getNombreUsuario());
            row.createCell(2).setCellValue(sancion.getMotivo());
            row.createCell(3).setCellValue(sancion.getFechaInicio().format(FORMATTER));
            row.createCell(4).setCellValue(sancion.getFechaFin().format(FORMATTER));
            row.createCell(5).setCellValue(sancion.getDiasRestantes());
        }
        
        reporte.setTotalRegistros(sanciones.size());
    }
    
    /**
     * Generar reporte de historial de préstamos
     */
    private void generarReporteHistorialPrestamos(Sheet sheet, LocalDateTime fechaInicio, 
                                                 LocalDateTime fechaFin, Reporte reporte) {
        var prestamos = prestamoRepository.findByFechaHoraPrestamoBetween(fechaInicio, fechaFin);
        
        // Crear encabezados
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID Préstamo", "Usuario", "Equipo", "Fecha Préstamo", "Fecha Devolución Esperada", 
                           "Estado", "Responsable"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        // Llenar datos
        int rowNum = 1;
        for (var prestamo : prestamos) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(prestamo.getId());
            row.createCell(1).setCellValue(prestamo.getNombreUsuario());
            row.createCell(2).setCellValue(prestamo.getNombreEquipo());
            row.createCell(3).setCellValue(prestamo.getFechaHoraPrestamo().format(FORMATTER));
            row.createCell(4).setCellValue(prestamo.getFechaHoraDevolucionEsperada().format(FORMATTER));
            row.createCell(5).setCellValue(prestamo.getEstadoPrestamo().name());
            row.createCell(6).setCellValue(prestamo.getNombreResponsable());
        }
        
        reporte.setTotalRegistros(prestamos.size());
    }
    
    /**
     * Generar reporte de equipos disponibles
     */
    private void generarReporteEquiposDisponibles(Sheet sheet, Reporte reporte) {
        var equipos = equipoRepository.findAllDisponibles();
        
        // Crear encabezados
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Código", "Nombre", "Descripción", "Categoría", "Cantidad Total", 
                           "Cantidad Disponible", "Estado", "Ubicación"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        // Llenar datos
        int rowNum = 1;
        for (var equipo : equipos) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(equipo.getCodigoUnico());
            row.createCell(1).setCellValue(equipo.getNombre());
            row.createCell(2).setCellValue(equipo.getDescripcion());
            row.createCell(3).setCellValue(equipo.getCategoria());
            row.createCell(4).setCellValue(equipo.getCantidadTotal());
            row.createCell(5).setCellValue(equipo.getCantidadDisponible());
            row.createCell(6).setCellValue(equipo.getEstadoEquipo().name());
            row.createCell(7).setCellValue(equipo.getUbicacion());
        }
        
        reporte.setTotalRegistros(equipos.size());
    }
    
    /**
     * Generar reporte de usuarios sancionados
     */
    private void generarReporteUsuariosSancionados(Sheet sheet, Reporte reporte) {
        var usuarios = usuarioRepository.findUsuariosSancionadosVigentes(LocalDateTime.now());
        
        // Crear encabezados
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID Usuario", "Nombre", "Correo", "Fecha Fin Sanción", "Días Restantes"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        // Llenar datos
        int rowNum = 1;
        for (var usuario : usuarios) {
            if (usuario.estaSancionado()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(usuario.getId());
                row.createCell(1).setCellValue(usuario.getNombre());
                row.createCell(2).setCellValue(usuario.getCorreoInstitucional());
                row.createCell(3).setCellValue(usuario.getFechaFinSancion().format(FORMATTER));
                
                long diasRestantes = java.time.Duration.between(LocalDateTime.now(), 
                    usuario.getFechaFinSancion()).toDays();
                row.createCell(4).setCellValue(diasRestantes);
            }
        }
        
        reporte.setTotalRegistros(rowNum - 1);
    }
    
    /**
     * Generar reporte de estadísticas mensuales
     */
    private void generarReporteEstadisticasMensuales(Sheet sheet, LocalDateTime fechaInicio, 
                                                    LocalDateTime fechaFin, Reporte reporte) {
        // Calcular estadísticas
        long totalPrestamos = prestamoRepository.countByFechaHoraPrestamoBetween(fechaInicio, fechaFin);
        long totalReservas = reservaRepository.countByFechaReservaBetween(fechaInicio, fechaFin);
        long totalDevoluciones = devolucionRepository.countByFechaHoraDevolucionRealBetween(fechaInicio, fechaFin);
        long totalSanciones = sancionRepository.countByFechaCreacionBetween(fechaInicio, fechaFin);
        
        // Crear encabezados
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Métrica");
        headerRow.createCell(1).setCellValue("Cantidad");
        
        // Llenar datos
        int rowNum = 1;
        Row row1 = sheet.createRow(rowNum++);
        row1.createCell(0).setCellValue("Total Préstamos");
        row1.createCell(1).setCellValue(totalPrestamos);
        
        Row row2 = sheet.createRow(rowNum++);
        row2.createCell(0).setCellValue("Total Reservas");
        row2.createCell(1).setCellValue(totalReservas);
        
        Row row3 = sheet.createRow(rowNum++);
        row3.createCell(0).setCellValue("Total Devoluciones");
        row3.createCell(1).setCellValue(totalDevoluciones);
        
        Row row4 = sheet.createRow(rowNum++);
        row4.createCell(0).setCellValue("Total Sanciones");
        row4.createCell(1).setCellValue(totalSanciones);
        
        reporte.setTotalRegistros(4);
        
        // Estadísticas adicionales
        Map<String, Object> estadisticas = new HashMap<>();
        estadisticas.put("totalPrestamos", totalPrestamos);
        estadisticas.put("totalReservas", totalReservas);
        estadisticas.put("totalDevoluciones", totalDevoluciones);
        estadisticas.put("totalSanciones", totalSanciones);
        reporte.setEstadisticas(estadisticas);
    }
    
    /**
     * Generar reporte de retrasos en devoluciones
     */
    private void generarReporteRetrasosDevoluciones(Sheet sheet, LocalDateTime fechaInicio, 
                                                   LocalDateTime fechaFin, Reporte reporte) {
        var devoluciones = devolucionRepository.findByFechaHoraDevolucionRealBetween(fechaInicio, fechaFin);
        var devolucionesTardias = devoluciones.stream().filter(d -> d.getDevolucionTardia()).toList();
        
        // Crear encabezados
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID Devolución", "Préstamo ID", "Fecha Devolución", "Días Retraso", "Responsable"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        // Llenar datos
        int rowNum = 1;
        for (var devolucion : devolucionesTardias) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(devolucion.getId());
            row.createCell(1).setCellValue(devolucion.getPrestamoId());
            row.createCell(2).setCellValue(devolucion.getFechaHoraDevolucionReal().format(FORMATTER));
            row.createCell(3).setCellValue(devolucion.getDiasRetraso());
            row.createCell(4).setCellValue(devolucion.getNombreResponsable());
        }
        
        reporte.setTotalRegistros(devolucionesTardias.size());
    }
    
    /**
     * Generar nombre de archivo único
     */
    private String generarNombreArchivo(TipoReporte tipoReporte, String extension) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return String.format("%s_%s.%s", tipoReporte.name().toLowerCase(), timestamp, extension);
    }
    
    /**
     * Guardar archivo en el sistema
     */
    private Path guardarArchivo(String nombreArchivo, byte[] contenido) throws IOException {
        Path directorioReportes = Paths.get(reporteProperties.getDirectorioTemporal());
        
        // Crear directorio si no existe
        if (!Files.exists(directorioReportes)) {
            Files.createDirectories(directorioReportes);
        }
        
        Path rutaArchivo = directorioReportes.resolve(nombreArchivo);
        Files.write(rutaArchivo, contenido);
        
        return rutaArchivo;
    }
    
    /**
     * Generar descripción del reporte
     */
    private String generarDescripcionReporte(TipoReporte tipoReporte, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        String rangoFechas = "";
        if (fechaInicio != null && fechaFin != null) {
            rangoFechas = String.format(" del %s al %s", 
                fechaInicio.format(FORMATTER), fechaFin.format(FORMATTER));
        }
        
        return switch (tipoReporte) {
            case PRESTAMOS_ACTIVOS -> "Reporte de préstamos activos" + rangoFechas;
            case RESERVAS_PENDIENTES -> "Reporte de reservas pendientes" + rangoFechas;
            case SANCIONES_VIGENTES -> "Reporte de sanciones vigentes" + rangoFechas;
            case HISTORIAL_PRESTAMOS -> "Historial de préstamos" + rangoFechas;
            case EQUIPOS_DISPONIBLES -> "Reporte de equipos disponibles" + rangoFechas;
            case USUARIOS_SANCIONADOS -> "Reporte de usuarios sancionados" + rangoFechas;
            case ESTADISTICAS_MENSUALES -> "Estadísticas mensuales" + rangoFechas;
            case RETRASOS_DEVOLUCIONES -> "Reporte de retrasos en devoluciones" + rangoFechas;
            default -> "Reporte " + tipoReporte.name() + rangoFechas;
        };
    }
    
    /**
     * Obtener reporte por ID
     */
    public Reporte obtenerPorId(String id) {
        return reporteRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reporte no encontrado: " + id));
    }
    
    /**
     * Obtener todos los reportes
     */
    public List<Reporte> obtenerTodos() {
        return reporteRepository.findAll();
    }
    
    /**
     * Obtener reportes por usuario
     */
    public List<Reporte> obtenerPorUsuario(String usuarioId) {
        return reporteRepository.findByUsuarioGeneradorId(usuarioId);
    }
    
    /**
     * Obtener reportes disponibles
     */
    public List<Reporte> obtenerDisponibles() {
        return reporteRepository.findReportesDisponiblesNoExpirados(LocalDateTime.now());
    }
    
    /**
     * Descargar archivo de reporte
     */
    public Resource descargarReporte(String reporteId) {
        Reporte reporte = obtenerPorId(reporteId);
        
        if (!reporte.getDisponible() || reporte.estaExpirado()) {
            throw new BusinessException(404, "Reporte no disponible o expirado");
        }
        
        try {
            Path rutaArchivo = Paths.get(reporte.getRutaArchivo());
            byte[] contenido = Files.readAllBytes(rutaArchivo);
            return new ByteArrayResource(contenido);
        } catch (IOException e) {
            throw new BusinessException(500, "Error al leer archivo de reporte: " + e.getMessage());
        }
    }
    
    /**
     * Limpiar reportes expirados (tarea automática)
     */
    public void limpiarReportesExpirados() {
        List<Reporte> reportesExpirados = reporteRepository.findReportesExpirados(LocalDateTime.now());
        
        for (Reporte reporte : reportesExpirados) {
            try {
                // Eliminar archivo físico
                Path rutaArchivo = Paths.get(reporte.getRutaArchivo());
                if (Files.exists(rutaArchivo)) {
                    Files.delete(rutaArchivo);
                }
                
                // Marcar como no disponible
                reporte.marcarComoNoDisponible();
                reporteRepository.save(reporte);
                
            } catch (IOException e) {
                // Log error pero continuar con otros reportes
                System.err.println("Error al eliminar archivo de reporte: " + e.getMessage());
            }
        }
    }
}