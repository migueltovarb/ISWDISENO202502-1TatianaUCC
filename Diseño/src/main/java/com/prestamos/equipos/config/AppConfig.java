package com.prestamos.equipos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuración general de la aplicación
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AppConfig {

    /**
     * Configuración del pool de threads para tareas asíncronas
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("EquiposDeportivos-");
        executor.initialize();
        return executor;
    }

    /**
     * Configuración de propiedades institucionales
     */
    @Bean
    @ConfigurationProperties(prefix = "app.institutional")
    public InstitutionalProperties institutionalProperties() {
        return new InstitutionalProperties();
    }

    /**
     * Configuración de propiedades de préstamos
     */
    @Bean
    @ConfigurationProperties(prefix = "app.prestamos")
    public PrestamoProperties prestamoProperties() {
        return new PrestamoProperties();
    }

    /**
     * Configuración de propiedades de sanciones
     */
    @Bean
    @ConfigurationProperties(prefix = "app.sanciones")
    public SancionProperties sancionProperties() {
        return new SancionProperties();
    }

    /**
     * Configuración de propiedades de reportes
     */
    @Bean
    @ConfigurationProperties(prefix = "app.reportes")
    public ReporteProperties reporteProperties() {
        return new ReporteProperties();
    }

    // Clases de configuración
    public static class InstitutionalProperties {
        private String emailDomain = "@institucion.edu.co";

        public String getEmailDomain() {
            return emailDomain;
        }

        public void setEmailDomain(String emailDomain) {
            this.emailDomain = emailDomain;
        }
    }

    public static class PrestamoProperties {
        private int limitePorUsuario = 3;
        private int diasPrestamoDefault = 7;
        private int diasRecordatorio = 1;

        public int getLimitePorUsuario() {
            return limitePorUsuario;
        }

        public void setLimitePorUsuario(int limitePorUsuario) {
            this.limitePorUsuario = limitePorUsuario;
        }

        public int getDiasPrestamoDefault() {
            return diasPrestamoDefault;
        }

        public void setDiasPrestamoDefault(int diasPrestamoDefault) {
            this.diasPrestamoDefault = diasPrestamoDefault;
        }

        public int getDiasRecordatorio() {
            return diasRecordatorio;
        }

        public void setDiasRecordatorio(int diasRecordatorio) {
            this.diasRecordatorio = diasRecordatorio;
        }
    }

    public static class SancionProperties {
        private int diasPorRetraso = 2;
        private int sancionMaximaDias = 30;

        public int getDiasPorRetraso() {
            return diasPorRetraso;
        }

        public void setDiasPorRetraso(int diasPorRetraso) {
            this.diasPorRetraso = diasPorRetraso;
        }

        public int getSancionMaximaDias() {
            return sancionMaximaDias;
        }

        public void setSancionMaximaDias(int sancionMaximaDias) {
            this.sancionMaximaDias = sancionMaximaDias;
        }
    }

    public static class ReporteProperties {
        private String directorioTemporal = System.getProperty("java.io.tmpdir") + "/reportes-equipos";
        private String formatoFecha = "dd/MM/yyyy HH:mm";

        public String getDirectorioTemporal() {
            return directorioTemporal;
        }

        public void setDirectorioTemporal(String directorioTemporal) {
            this.directorioTemporal = directorioTemporal;
        }

        public String getFormatoFecha() {
            return formatoFecha;
        }

        public void setFormatoFecha(String formatoFecha) {
            this.formatoFecha = formatoFecha;
        }
    }
}