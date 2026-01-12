package com.unam.facturacion.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para Nota de Crédito
 *
 * Una Nota de Crédito es un documento que anula total o parcialmente una factura,
 * generando un saldo a favor del cliente.
 *
 * CASOS DE USO:
 * - Anulación completa de factura
 * - Devolución de productos/servicios
 * - Corrección de errores de facturación
 * - Descuentos posteriores a la facturación
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotaCreditoResponseDTO {

    private Long id;

    // ==========================================
    // IDENTIFICACIÓN
    // ==========================================

    /**
     * Número de nota de crédito único
     * Formato: YYYY-NNNNNNNN
     * Ej: "2025-00000123"
     */
    private String numeroNotaCredito;

    /**
     * Tipo de nota de crédito: A, B, C (debe coincidir con la factura)
     */
    private String tipo;

    /**
     * Punto de venta
     */
    private Integer puntoVenta;

    // ==========================================
    // RELACIÓN CON FACTURA
    // ==========================================

    /**
     * ID de la factura que se está anulando/acreditando
     */
    private Long facturaId;

    /**
     * Número de la factura original
     */
    private String facturaNumero;

    /**
     * Fecha de la factura original
     */
    private LocalDate facturaFecha;

    // ==========================================
    // DATOS DEL CLIENTE
    // ==========================================

    /**
     * ID del cliente
     */
    private Long clienteId;

    /**
     * Nombre del cliente
     */
    private String clienteNombre;

    /**
     * CUIT/CUIL del cliente
     */
    private String clienteCuit;

    // ==========================================
    // FECHAS
    // ==========================================

    /**
     * Fecha de emisión de la nota de crédito
     */
    private LocalDate fechaEmision;

    // ==========================================
    // IMPORTES
    // ==========================================

    /**
     * Monto acreditado (positivo)
     * En caso de anulación completa, es igual al total de la factura
     */
    private BigDecimal monto;

    /**
     * Subtotal sin impuestos
     */
    private BigDecimal subtotal;

    /**
     * IVA acreditado
     */
    private BigDecimal iva;

    /**
     * Otros impuestos acreditados
     */
    private BigDecimal otrosImpuestos;

    // ==========================================
    // MOTIVO Y OBSERVACIONES
    // ==========================================

    /**
     * Motivo de la emisión de la nota de crédito
     * Ej: "Anulación por error en facturación"
     *     "Devolución de servicio no prestado"
     *     "Ajuste por descuento acordado"
     */
    private String motivo;

    /**
     * Observaciones adicionales
     */
    private String observaciones;

    // ==========================================
    // AUDITORÍA
    // ==========================================

    /**
     * Usuario que emitió la nota de crédito
     */
    private String emitioPor;

    /**
     * Fecha de creación del registro
     */
    private LocalDateTime fechaCreacion;

    // ==========================================
    // MÉTODOS DE AYUDA
    // ==========================================

    /**
     * Retorna el número completo de nota de crédito con formato
     * Ej: "0001-00000123" (PuntoVenta-Número)
     */
    public String getNumeroCompleto() {
        if (puntoVenta != null && numeroNotaCredito != null) {
            return String.format("%04d-%s", puntoVenta, numeroNotaCredito);
        }
        return numeroNotaCredito;
    }

    /**
     * Verifica si es una anulación completa (monto = total factura)
     */
    public boolean esAnulacionCompleta(BigDecimal totalFactura) {
        return totalFactura != null && monto != null &&
                monto.compareTo(totalFactura) == 0;
    }
}