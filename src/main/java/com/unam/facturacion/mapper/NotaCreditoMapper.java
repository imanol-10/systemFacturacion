package com.unam.facturacion.mapper;

import com.unam.facturacion.domain.entity.NotaCredito;
import com.unam.facturacion.dto.response.NotaCreditoResponseDTO;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre entidades NotaCredito y DTOs
 *
 * RESPONSABILIDADES:
 * - Conversión de NotaCredito -> NotaCreditoResponseDTO
 * - Manejo de relaciones con Factura y Cliente
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Component
public class NotaCreditoMapper {

    /**
     * Convierte una entidad NotaCredito a NotaCreditoResponseDTO
     *
     * @param notaCredito Entidad a convertir
     * @return DTO con todos los datos de la nota de crédito
     */
    public NotaCreditoResponseDTO toResponseDTO(NotaCredito notaCredito) {
        if (notaCredito == null) {
            return null;
        }

        // Datos de la factura relacionada
        Long facturaId = notaCredito.getFactura() != null
                ? notaCredito.getFactura().getId()
                : null;

        String facturaNumero = notaCredito.getFactura() != null
                ? notaCredito.getFactura().getNumeroFactura()
                : null;

        java.time.LocalDate facturaFecha = notaCredito.getFactura() != null
                ? notaCredito.getFactura().getFechaEmision()
                : null;

        // Datos del cliente
        Long clienteId = notaCredito.getCliente() != null
                ? notaCredito.getCliente().getId()
                : null;

        String clienteNombre = notaCredito.getCliente() != null
                ? notaCredito.getCliente().getNombreParaMostrar()
                : "Cliente no disponible";

        String clienteCuit = notaCredito.getCliente() != null
                ? notaCredito.getCliente().getCuitCuil()
                : null;

        return NotaCreditoResponseDTO.builder()
                .id(notaCredito.getId())
                .numeroNotaCredito(notaCredito.getNumeroNotaCredito())
                .tipo(notaCredito.getTipo())
                .puntoVenta(notaCredito.getPuntoVenta())
                // Factura relacionada
                .facturaId(facturaId)
                .facturaNumero(facturaNumero)
                .facturaFecha(facturaFecha)
                // Cliente
                .clienteId(clienteId)
                .clienteNombre(clienteNombre)
                .clienteCuit(clienteCuit)
                // Fechas
                .fechaEmision(notaCredito.getFechaEmision())
                // Importes
                .monto(notaCredito.getMonto())
                .subtotal(notaCredito.getSubtotal())
                .iva(notaCredito.getIva())
                .otrosImpuestos(notaCredito.getOtrosImpuestos())
                // Motivo
                .motivo(notaCredito.getMotivo())
                .observaciones(notaCredito.getObservaciones())
                // Auditoría
                .emitioPor(notaCredito.getEmitioPor())
                .fechaCreacion(notaCredito.getFechaCreacion())
                .build();
    }

    /**
     * Convierte una lista de NotaCredito a lista de DTOs
     *
     * @param notasCredito Lista de entidades
     * @return Lista de DTOs
     */
    public List<NotaCreditoResponseDTO> toResponseDTOList(List<NotaCredito> notasCredito) {
        if (notasCredito == null) {
            return Collections.emptyList();
        }

        return notasCredito.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}