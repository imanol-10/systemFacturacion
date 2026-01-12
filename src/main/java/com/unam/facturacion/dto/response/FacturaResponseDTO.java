package com.unam.facturacion.dto.response;

import com.unam.facturacion.domain.enums.EstadoFactura;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO de respuesta para Factura
 *
 * Contiene toda la información de una factura incluyendo:
 * - Datos del cliente
 * - Items/conceptos facturados
 * - Importes y totales
 * - Estado y fechas relevantes
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacturaResponseDTO {

    private Long id;

    // ==========================================
    // IDENTIFICACIÓN
    // ==========================================

    /**
     * Número de factura único
     * Formato: YYYY-NNNNNNNN
     * Ej: "2025-00001234"
     */
    private String numeroFactura;

    /**
     * Tipo de factura: A, B, C, etc.
     * Depende de la condición fiscal del cliente
     */
    private String tipoFactura;

    /**
     * Punto de venta
     * Ej: 1, 2, 3 (para diferentes sucursales)
     */
    private Integer puntoVenta;

    // ==========================================
    // DATOS DEL CLIENTE
    // ==========================================

    /**
     * ID del cliente (para referencias)
     */
    private Long clienteId;

    /**
     * Nombre completo o razón social del cliente
     */
    private String clienteNombre;

    /**
     * CUIT/CUIL del cliente
     */
    private String clienteCuit;

    /**
     * Dirección del cliente
     */
    private String clienteDireccion;

    /**
     * Condición fiscal del cliente
     */
    private String clienteCondicionFiscal;

    // ==========================================
    // DATOS DE LA CUENTA (OPCIONAL)
    // ==========================================

    /**
     * ID de la cuenta asociada (si es una factura de cuenta)
     */
    private Long cuentaId;

    /**
     * Número de cuenta
     */
    private String cuentaNumero;

    // ==========================================
    // FECHAS IMPORTANTES
    // ==========================================

    /**
     * Fecha de emisión de la factura
     */
    private LocalDate fechaEmision;

    /**
     * Fecha de vencimiento para el pago
     */
    private LocalDate fechaVencimiento;

    /**
     * Período facturado (para servicios recurrentes)
     * Formato: "MM/YYYY"
     * Ej: "11/2025"
     */
    private String periodo;

    // ==========================================
    // ITEMS/CONCEPTOS
    // ==========================================

    /**
     * Lista de items/renglones de la factura
     */
    @Builder.Default
    private List<ItemFacturaResponseDTO> items = new ArrayList<>();

    // ==========================================
    // IMPORTES
    // ==========================================

    /**
     * Subtotal (suma de items sin impuestos)
     */
    private BigDecimal subtotal;

    /**
     * IVA (21%, 10.5%, según corresponda)
     */
    private BigDecimal iva;

    /**
     * Otros impuestos (percepciones, retenciones, etc.)
     */
    private BigDecimal otrosImpuestos;

    /**
     * Total de la factura (subtotal + iva + otros impuestos)
     */
    private BigDecimal total;

    // ==========================================
    // ESTADO Y AUDITORÍA
    // ==========================================

    /**
     * Estado actual de la factura
     * PENDIENTE, PAGADA, VENCIDA, ANULADA, PARCIALMENTE_PAGADA
     */
    private EstadoFactura estado;

    /**
     * Saldo pendiente de pago
     * Si está totalmente pagada, es 0
     */
    private BigDecimal saldoPendiente;

    /**
     * Indica si la factura fue anulada
     */
    private Boolean anulada;

    /**
     * ID de la nota de crédito asociada (si fue anulada)
     */
    private Long notaCreditoId;

    /**
     * Fecha de creación del registro
     */
    private LocalDateTime fechaCreacion;

    /**
     * Fecha de última actualización
     */
    private LocalDateTime fechaActualizacion;

    /**
     * Observaciones o notas
     */
    private String observaciones;

    // ==========================================
    // MÉTODOS DE AYUDA
    // ==========================================

    /**
     * Retorna el número completo de factura con formato
     * Ej: "0001-00001234" (PuntoVenta-Número)
     */
    public String getNumeroFacturaCompleto() {
        if (puntoVenta != null && numeroFactura != null) {
            return String.format("%04d-%s", puntoVenta, numeroFactura);
        }
        return numeroFactura;
    }

    /**
     * Verifica si la factura está completamente pagada
     */
    public boolean estaPagada() {
        return EstadoFactura.PAGADA.equals(estado) ||
                (saldoPendiente != null && saldoPendiente.compareTo(BigDecimal.ZERO) == 0);
    }

    /**
     * Verifica si la factura está vencida
     */
    public boolean estaVencida() {
        return EstadoFactura.VENCIDA.equals(estado);
    }

    /**
     * Retorna la cantidad de items
     */
    public int getCantidadItems() {
        return items != null ? items.size() : 0;
    }
}