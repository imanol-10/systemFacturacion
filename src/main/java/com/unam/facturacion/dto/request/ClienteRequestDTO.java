package com.unam.facturacion.dto.request;

import com.unam.facturacion.domain.CondicionFiscal;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para recibir datos de creación/actualización de Cliente
 *
 * REGLAS DE NEGOCIO:
 * - Nombre y apellido obligatorios
 * - Email válido y único
 * - CUIT/CUIL formato argentino (XX-XXXXXXXX-X)
 * - Teléfono opcional pero si se envía debe tener formato válido
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    private String apellido;

    // Campo para EMPRESAS / PERSONAS JURÍDICAS
    @Size(min = 2, max = 200, message = "La razón social debe tener entre 2 y 200 caracteres")
    private String razonSocial;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe ser válido")
    @Size(max = 150, message = "El email no puede superar 150 caracteres")
    private String email;

    @NotBlank(message = "El CUIT/CUIL es obligatorio")
    @Pattern(
            regexp = "^\\d{2}-\\d{8}-\\d{1}$",
            message = "El CUIT/CUIL debe tener formato XX-XXXXXXXX-X"
    )
    private String cuitCuil;

    @Pattern(
            regexp = "^[+]?[(]?[0-9]{1,4}[)]?[-\\s.]?[(]?[0-9]{1,4}[)]?[-\\s.]?[0-9]{1,9}$",
            message = "El teléfono no tiene un formato válido"
    )
    @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
    private String telefono;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(min = 5, max = 200, message = "La dirección debe tener entre 5 y 200 caracteres")
    private String direccion;

    @NotNull(message = "La condición fiscal es obligatoria")
    private CondicionFiscal condicionFiscal;

    @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres")
    private String observaciones;

    /**
     * Validación custom: Debe haber NOMBRE+APELLIDO o RAZÓN SOCIAL
     */
    @AssertTrue(message = "Debe proporcionar nombre y apellido O razón social")
    public boolean isNombreValido() {
        boolean tieneNombreCompleto = nombre != null && !nombre.isBlank()
                && apellido != null && !apellido.isBlank();
        boolean tieneRazonSocial = razonSocial != null && !razonSocial.isBlank();

        return tieneNombreCompleto || tieneRazonSocial;
    }

}