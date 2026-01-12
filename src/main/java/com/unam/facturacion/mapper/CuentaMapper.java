package com.unam.facturacion.mapper;

import com.unam.facturacion.domain.entity.Cliente;
import com.unam.facturacion.domain.entity.Cuenta;
import com.unam.facturacion.domain.entity.Servicio;
import com.unam.facturacion.domain.enums.EstadoCuenta;
import com.unam.facturacion.dto.request.CuentaRequestDTO;
import com.unam.facturacion.dto.response.CuentaResponseDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre entidades Cuenta y DTOs
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Component
public class CuentaMapper {

    public Cuenta toEntity(CuentaRequestDTO requestDTO, Cliente cliente, Servicio servicio) {
        Cuenta cuenta = new Cuenta();
        cuenta.setCliente(cliente);
        cuenta.setServicio(servicio);
        cuenta.setAlias(requestDTO.getAlias() != null ? requestDTO.getAlias().trim() : null);
        cuenta.setObservaciones(requestDTO.getObservaciones());
        cuenta.setEstado(EstadoCuenta.ACTIVA);
        cuenta.setActivo(true);
        cuenta.setSaldo(BigDecimal.ZERO);
        cuenta.setFechaActivacion(LocalDateTime.now());
        return cuenta;
    }

    public void updateEntity(Cuenta cuenta, CuentaRequestDTO requestDTO) {
        cuenta.setAlias(requestDTO.getAlias() != null ? requestDTO.getAlias().trim() : null);
        cuenta.setObservaciones(requestDTO.getObservaciones());
        cuenta.setFechaActualizacion(LocalDateTime.now());
    }

    /**
     * Convierte una entidad Cuenta a CuentaResponseDTO
     *
     * @param cuenta Entidad a convertir
     * @return DTO con todos los datos
     */
    public CuentaResponseDTO toResponseDTO(Cuenta cuenta) {
        if (cuenta == null) {
            return null;
        }

        // Datos del cliente (denormalizados)
        Long clienteId = cuenta.getCliente() != null
                ? cuenta.getCliente().getId()
                : null;

        String clienteNombre = cuenta.getCliente() != null
                ? cuenta.getCliente().getNombreParaMostrar()
                : "Cliente no disponible";

        String clienteEmail = cuenta.getCliente() != null
                ? cuenta.getCliente().getEmail()
                : null;

        // Datos del servicio (denormalizados)
        Long servicioId = cuenta.getServicio() != null
                ? cuenta.getServicio().getId()
                : null;

        String servicioNombre = cuenta.getServicio() != null
                ? cuenta.getServicio().getNombre()
                : "Sin servicio";

        java.math.BigDecimal servicioImporte = cuenta.getServicio() != null
                ? cuenta.getServicio().getImporte()
                : java.math.BigDecimal.ZERO;

        return CuentaResponseDTO.builder()
                .id(cuenta.getId())
                .numeroCuenta(cuenta.getNumeroCuenta())
                .alias(cuenta.getAlias())
                // Cliente
                .clienteId(clienteId)
                .clienteNombre(clienteNombre)
                .clienteEmail(clienteEmail)
                // Servicio
                .servicioId(servicioId)
                .servicioNombre(servicioNombre)
                .servicioImporte(servicioImporte)
                // Estado y saldo
                .estado(cuenta.getEstado())
                .saldo(cuenta.getSaldo())
                .activo(cuenta.getActivo())
                // Fechas
                .fechaActivacion(cuenta.getFechaActivacion())
                .fechaBaja(cuenta.getFechaBaja())
                .fechaUltimaFacturacion(cuenta.getFechaUltimaFacturacion())
                .observaciones(cuenta.getObservaciones())
                // Auditoría
                .fechaCreacion(cuenta.getFechaCreacion())
                .fechaActualizacion(cuenta.getFechaActualizacion())
                .build();
    }

    /**
     * Convierte una lista de Cuenta a lista de DTOs
     *
     * @param cuentas Lista de entidades
     * @return Lista de DTOs
     */
    public List<CuentaResponseDTO> toResponseDTOList(List<Cuenta> cuentas) {
        if (cuentas == null) {
            return Collections.emptyList();
        }

        return cuentas.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}