package com.unam.facturacion.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO de respuesta para ItemFactura
 *
 * Representa un renglón/línea de una factura con:
 * - Descripción del servicio/concepto
 * - Cantidad
 * - Precio unitario
 * - Subtotal calculado
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemFacturaResponseDTO {

    private Long id;

    /**
     * Descripción del servicio o concepto facturado
     * Ej: "Servicio de Internet - Plan 100MB - Mes 11/2025"
     */
    private String descripcion;

    /**
     * Cantidad de unidades
     * Ej: 1 (para servicios mensuales), 50 (para minutos, GB, etc.)
     */
    private Integer cantidad;

    /**
     * Precio unitario del concepto
     */
    private BigDecimal precioUnitario;

    /**
     * Subtotal del item (cantidad * precioUnitario)
     * Campo calculado para facilitar el rendering
     */
    private BigDecimal subtotal;

    /**
     * ID del servicio asociado (si aplica)
     * Para referencias y análisis
     */
    private Long servicioId;

    /**
     * Nombre del servicio (denormalizado para performance)
     */
    private String servicioNombre;
}