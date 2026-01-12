package com.unam.facturacion.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para crear/actualizar Servicios
 *
 * @Author Sistema de facturacion
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServicioRequestDTO {

    @NotBlank(message = "El nombre del servicio es obligatorio")
    @Size(min = 3, max = 200, message = "El nombre debe tener entre 3 y 200 caracteres")
    private String nombre;

    @Size(max = 1000, message = "La descripcion no puede superar 1000 caracteres")
    private String descripcion;

    @NotNull(message = "El importe es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El importe debe ser mayor a 0")
    @Digits(integer = 8, fraction = 2, message = "El importe debe tener maximo 8 digitos enteros y 2 decimales")
    private BigDecimal importe;

    @Size(max = 100, message = "La categoria no puede superar 100 caracteres")
    private String categoria;

    @Size(max = 50, message = "El codigo no puede superar 50 caracteres")
    private String codigo;
}
