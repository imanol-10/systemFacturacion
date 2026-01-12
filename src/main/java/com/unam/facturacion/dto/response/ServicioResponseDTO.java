package com.unam.facturacion.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para Servicio
 *
 * @author Sistema  de facturacion
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServicioResponseDTO {

    private Long  id;
    private String nombre;
    private String descripcion;
    private BigDecimal importe;
    private String categoria;
    private String codigo;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    /**
     * cantidad de cuentas acticas con este servicio
     * (puede ser calculado por el mapper si es necesario)
     */

    private Long cantidadCuentasActivas;
}
