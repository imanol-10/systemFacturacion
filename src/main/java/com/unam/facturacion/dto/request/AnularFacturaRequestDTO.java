package com.unam.facturacion.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para solicitud de anulación de factura
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnularFacturaRequestDTO {

    @Size(max = 500, message = "El motivo no puede superar 500 caracteres")
    private String motivo;
}