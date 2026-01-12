package com.unam.facturacion.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO de respuesta para Proceso Masivo de Facturación
 *
 * Contiene el resumen y estadísticas de un proceso de facturación masiva,
 * donde se generan múltiples facturas en un solo lote.
 *
 * CASO DE USO: HU-07 - Facturación Masiva Mensual
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcesoMasivoResponseDTO {

    private Long id;

    // ==========================================
    // IDENTIFICACIÓN DEL PROCESO
    // ==========================================

    /**
     * Período facturado
     * Formato: "MM/YYYY"
     * Ej: "11/2025"
     */
    private String periodo;

    /**
     * Fecha y hora de inicio del proceso
     */
    private LocalDateTime fechaInicio;

    /**
     * Fecha y hora de finalización del proceso
     */
    private LocalDateTime fechaFin;

    /**
     * Duración del proceso en segundos
     */
    private Long duracionSegundos;

    // ==========================================
    // ESTADÍSTICAS DEL PROCESO
    // ==========================================

    /**
     * Cantidad total de cuentas procesadas
     */
    private Integer cantidadCuentasProcesadas;

    /**
     * Cantidad de facturas generadas exitosamente
     */
    private Integer cantidadFacturas;

    /**
     * Cantidad de errores durante el proceso
     */
    private Integer cantidadErrores;

    /**
     * Monto total facturado (suma de todas las facturas)
     */
    private BigDecimal montoTotal;

    /**
     * Monto promedio por factura
     */
    private BigDecimal montoPromedio;

    /**
     * Factura con monto mínimo
     */
    private BigDecimal montoMinimo;

    /**
     * Factura con monto máximo
     */
    private BigDecimal montoMaximo;

    // ==========================================
    // ESTADO DEL PROCESO
    // ==========================================

    /**
     * Estado del proceso
     * INICIADO, EN_PROCESO, COMPLETADO, COMPLETADO_CON_ERRORES, FALLIDO
     */
    private String estado;

    /**
     * Porcentaje de éxito
     * (cantidadFacturas / cantidadCuentasProcesadas) * 100
     */
    private Double porcentajeExito;

    // ==========================================
    // DETALLES Y ERRORES
    // ==========================================

    /**
     * Lista de IDs de las facturas generadas
     * Para consultas posteriores
     */
    @Builder.Default
    private List<Long> facturasGeneradas = new ArrayList<>();

    /**
     * Lista de errores detallados (opcional)
     * Para debugging y auditoría
     */
    @Builder.Default
    private List<ErrorProcesoDTO> errores = new ArrayList<>();

    /**
     * Observaciones generales del proceso
     */
    private String observaciones;

    // ==========================================
    // AUDITORÍA
    // ==========================================

    /**
     * Usuario que ejecutó el proceso
     */
    private String ejecutadoPor;

    /**
     * Fecha de creación del registro
     */
    private LocalDateTime fechaCreacion;

    // ==========================================
    // MÉTODOS DE AYUDA
    // ==========================================

    /**
     * Calcula la duración en formato legible
     * Ej: "2 min 35 seg"
     */
    public String getDuracionLegible() {
        if (duracionSegundos == null) {
            return "En proceso...";
        }

        long minutos = duracionSegundos / 60;
        long segundos = duracionSegundos % 60;

        if (minutos > 0) {
            return String.format("%d min %d seg", minutos, segundos);
        } else {
            return String.format("%d seg", segundos);
        }
    }

    /**
     * Verifica si el proceso fue exitoso (sin errores)
     */
    public boolean fueExitoso() {
        return cantidadErrores != null && cantidadErrores == 0;
    }

    /**
     * Verifica si el proceso está completo
     */
    public boolean estaCompleto() {
        return "COMPLETADO".equals(estado) ||
                "COMPLETADO_CON_ERRORES".equals(estado);
    }

    /**
     * DTO interno para representar errores individuales
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorProcesoDTO {
        private Long cuentaId;
        private String cuentaNumero;
        private String mensajeError;
        private LocalDateTime fechaError;
    }
}