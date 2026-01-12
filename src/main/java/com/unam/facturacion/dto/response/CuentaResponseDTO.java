package com.unam.facturacion.dto.response;

import com.unam.facturacion.domain.enums.EstadoCuenta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para Cuenta
 *
 * Representa una cuenta de servicio de un cliente.
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuentaResponseDTO {

    private Long id;

    /**
     * Número de cuenta único
     * Ej: "CTA-2025-00001"
     */
    private String numeroCuenta;

    /**
     * Cliente dueño de la cuenta (solo datos básicos)
     */
    private Long clienteId;
    private String clienteNombre;

    /**
     * Servicio contratado
     */
    private Long servicioId;
    private String servicioNombre;
    private BigDecimal servicioImporte;

    /**
     * Estado actual de la cuenta
     */
    private EstadoCuenta estado;

    /**
     * Saldo pendiente de pago
     */
    private BigDecimal saldo;

    /**
     * Fecha de activación de la cuenta
     */
    private LocalDateTime fechaActivacion;

    /**
     * Fecha de baja (si aplica)
     */
    private LocalDateTime fechaBaja;

    /**
     * Observaciones
     */
    private String observaciones;
}