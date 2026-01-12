package com.unam.facturacion.mapper;

import com.unam.facturacion.domain.entity.Factura;
import com.unam.facturacion.domain.entity.ItemFactura;
import com.unam.facturacion.dto.response.FacturaResponseDTO;
import com.unam.facturacion.dto.response.ItemFacturaResponseDTO;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre entidades Factura y DTOs
 *
 * RESPONSABILIDADES:
 * - Conversión de Factura -> FacturaResponseDTO
 * - Conversión de ItemFactura -> ItemFacturaResponseDTO
 * - Cálculo de campos derivados
 *
 * NOTA: No hay RequestDTO porque las facturas se generan
 * automáticamente por el sistema, no se crean manualmente
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Component
public class FacturaMapper {

    /**
     * Convierte una entidad Factura a FacturaResponseDTO
     *
     * @param factura Entidad a convertir
     * @return DTO con todos los datos de la factura
     */
    public FacturaResponseDTO toResponseDTO(Factura factura) {
        if (factura == null) {
            return null;
        }

        // Construir datos del cliente
        String clienteNombre = factura.getCliente() != null
                ? factura.getCliente().getNombreParaMostrar()
                : "Cliente no disponible";

        String clienteCuit = factura.getCliente() != null
                ? factura.getCliente().getCuitCuil()
                : null;

        String clienteDireccion = factura.getCliente() != null
                ? factura.getCliente().getDireccion()
                : null;

        String clienteCondicionFiscal = factura.getCliente() != null &&
                factura.getCliente().getCondicionFiscal() != null
                ? factura.getCliente().getCondicionFiscal().toString()
                : null;

        // Construir datos de la cuenta (si existe)
        Long cuentaId = factura.getCuenta() != null
                ? factura.getCuenta().getId()
                : null;

        String cuentaNumero = factura.getCuenta() != null
                ? factura.getCuenta().getNumeroCuenta()
                : null;

        // Convertir items
        List<ItemFacturaResponseDTO> itemsDTO = factura.getItems() != null
                ? factura.getItems().stream()
                .map(this::toItemResponseDTO)
                .collect(Collectors.toList())
                : Collections.emptyList();

        // Construir DTO
        return FacturaResponseDTO.builder()
                .id(factura.getId())
                .numeroFactura(factura.getNumeroFactura())
                .tipoFactura(factura.getTipoFactura())
                .puntoVenta(factura.getPuntoVenta())
                // Cliente
                .clienteId(factura.getCliente() != null ? factura.getCliente().getId() : null)
                .clienteNombre(clienteNombre)
                .clienteCuit(clienteCuit)
                .clienteDireccion(clienteDireccion)
                .clienteCondicionFiscal(clienteCondicionFiscal)
                // Cuenta
                .cuentaId(cuentaId)
                .cuentaNumero(cuentaNumero)
                // Fechas
                .fechaEmision(factura.getFechaEmision())
                .fechaVencimiento(factura.getFechaVencimiento())
                .periodo(factura.getPeriodo())
                // Items
                .items(itemsDTO)
                // Importes
                .subtotal(factura.getSubtotal())
                .iva(factura.getIva())
                .otrosImpuestos(factura.getOtrosImpuestos())
                .total(factura.getTotal())
                // Estado
                .estado(factura.getEstado())
                .saldoPendiente(factura.getSaldoPendiente())
                .anulada(factura.getAnulada())
                .notaCreditoId(factura.getNotaCredito() != null ? factura.getNotaCredito().getId() : null)
                // Auditoría
                .fechaCreacion(factura.getFechaCreacion())
                .fechaActualizacion(factura.getFechaActualizacion())
                .observaciones(factura.getObservaciones())
                .build();
    }

    /**
     * Convierte un ItemFactura a ItemFacturaResponseDTO
     *
     * @param item Entidad item
     * @return DTO del item
     */
    public ItemFacturaResponseDTO toItemResponseDTO(ItemFactura item) {
        if (item == null) {
            return null;
        }

        String servicioNombre = item.getServicio() != null
                ? item.getServicio().getNombre()
                : null;

        Long servicioId = item.getServicio() != null
                ? item.getServicio().getId()
                : null;

        return ItemFacturaResponseDTO.builder()
                .id(item.getId())
                .descripcion(item.getDescripcion())
                .cantidad(item.getCantidad())
                .precioUnitario(item.getPrecioUnitario())
                .subtotal(item.getSubtotal())
                .servicioId(servicioId)
                .servicioNombre(servicioNombre)
                .build();
    }

    /**
     * Convierte una lista de Facturas a lista de DTOs
     *
     * @param facturas Lista de entidades
     * @return Lista de DTOs
     */
    public List<FacturaResponseDTO> toResponseDTOList(List<Factura> facturas) {
        if (facturas == null) {
            return Collections.emptyList();
        }

        return facturas.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}