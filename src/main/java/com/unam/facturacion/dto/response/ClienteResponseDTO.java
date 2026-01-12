package com.unam.facturacion.dto.response;

import com.unam.facturacion.domain.CondicionFiscal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para respuestas de consultas de Cliente
 *
 * CARACTERÍSTICAS:
 * - Incluye ID para referencias
 * - Incluye timestamps para auditoría
 * - No expone datos sensibles internos de la entidad
 * - Formato listo para serializar a JSON
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponseDTO {

    private Long id;
    private String razonSocial;
    private String nombre;
    private String apellido;
    private String nombreParaMostrar; // Campo calculado
    private String email;
    private String cuitCuil;
    private String telefono;
    private String direccion;
    private CondicionFiscal condicionFiscal;
    private String observaciones;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    /**
     * Método auxiliar para construir el nombre completo
     * Se usa en el mapper
     */
    public static String buildNombreParaMostrar(String razonSocial, String nombre, String apellido) {
        if (razonSocial != null && !razonSocial.isBlank()) {
            return razonSocial;
        }
        if (nombre != null && apellido != null) {
            return apellido + " , " + nombre;
        }
        return "Sin nombre";
    }
}