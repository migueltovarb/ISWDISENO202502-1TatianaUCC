package com.prestamos.equipos.model;

import com.prestamos.equipos.model.enums.EstadoNotificacion;
import com.prestamos.equipos.model.enums.TipoNotificacion;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entidad Notificacion según el modelo conceptual
 * Campos: id, usuarioDestino, tipoNotificacion, mensaje, fechaEnvio, estado
 */
@Document(collection = "notificaciones")
public class Notificacion {
    
    @Id
    private String id;
    
    private String usuarioDestinoId; // Usuario que recibe la notificación
    
    private TipoNotificacion tipoNotificacion; // Tipo de notificación
    
    private String mensaje; // Contenido del mensaje
    
    private LocalDateTime fechaEnvio; // Cuándo se envió
    
    private EstadoNotificacion estado; // Estado actual
    
    // Campos adicionales para funcionalidad
    private String asunto; // Asunto del email/notificación
    
    private String correoDestino; // Email del destinatario
    
    private String nombreDestino; // Nombre del destinatario
    
    private String referenciaId; // ID del objeto relacionado (préstamo, reserva, etc.)
    
    private String tipoReferencia; // Tipo del objeto relacionado
    
    private LocalDateTime fechaCreacion;
    
    private LocalDateTime fechaLectura;
    
    private Integer intentosEnvio = 0;
    
    private String errorEnvio;
    
    public Notificacion() {
        this.fechaCreacion = LocalDateTime.now();
        this.estado = EstadoNotificacion.PENDIENTE;
    }
    
    public Notificacion(String usuarioDestinoId, TipoNotificacion tipoNotificacion, 
                       String asunto, String mensaje) {
        this();
        this.usuarioDestinoId = usuarioDestinoId;
        this.tipoNotificacion = tipoNotificacion;
        this.asunto = asunto;
        this.mensaje = mensaje;
    }
    
    // Métodos de negocio
    public void marcarComoEnviada() {
        this.estado = EstadoNotificacion.ENVIADA;
        this.fechaEnvio = LocalDateTime.now();
    }
    
    public void marcarComoLeida() {
        if (this.estado == EstadoNotificacion.ENVIADA) {
            this.estado = EstadoNotificacion.LEIDA;
            this.fechaLectura = LocalDateTime.now();
        }
    }
    
    public void marcarComoError(String error) {
        this.estado = EstadoNotificacion.ERROR;
        this.errorEnvio = error;
    }
    
    public void incrementarIntentos() {
        this.intentosEnvio++;
    }
    
    public boolean puedeReintentarse() {
        return estado == EstadoNotificacion.ERROR && intentosEnvio < 3;
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUsuarioDestinoId() {
        return usuarioDestinoId;
    }
    
    public void setUsuarioDestinoId(String usuarioDestinoId) {
        this.usuarioDestinoId = usuarioDestinoId;
    }
    
    public TipoNotificacion getTipoNotificacion() {
        return tipoNotificacion;
    }
    
    public void setTipoNotificacion(TipoNotificacion tipoNotificacion) {
        this.tipoNotificacion = tipoNotificacion;
    }
    
    public String getMensaje() {
        return mensaje;
    }
    
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
    
    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }
    
    public void setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }
    
    public EstadoNotificacion getEstado() {
        return estado;
    }
    
    public void setEstado(EstadoNotificacion estado) {
        this.estado = estado;
    }
    
    public String getAsunto() {
        return asunto;
    }
    
    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }
    
    public String getCorreoDestino() {
        return correoDestino;
    }
    
    public void setCorreoDestino(String correoDestino) {
        this.correoDestino = correoDestino;
    }
    
    public String getNombreDestino() {
        return nombreDestino;
    }
    
    public void setNombreDestino(String nombreDestino) {
        this.nombreDestino = nombreDestino;
    }
    
    public String getReferenciaId() {
        return referenciaId;
    }
    
    public void setReferenciaId(String referenciaId) {
        this.referenciaId = referenciaId;
    }
    
    public String getTipoReferencia() {
        return tipoReferencia;
    }
    
    public void setTipoReferencia(String tipoReferencia) {
        this.tipoReferencia = tipoReferencia;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public LocalDateTime getFechaLectura() {
        return fechaLectura;
    }
    
    public void setFechaLectura(LocalDateTime fechaLectura) {
        this.fechaLectura = fechaLectura;
    }
    
    public Integer getIntentosEnvio() {
        return intentosEnvio;
    }
    
    public void setIntentosEnvio(Integer intentosEnvio) {
        this.intentosEnvio = intentosEnvio;
    }
    
    public String getErrorEnvio() {
        return errorEnvio;
    }
    
    public void setErrorEnvio(String errorEnvio) {
        this.errorEnvio = errorEnvio;
    }
}