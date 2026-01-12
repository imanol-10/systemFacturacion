package com.unam.facturacion.mapper;

import com.unam.facturacion.domain.entity.Cliente;
import com.unam.facturacion.dto.request.ClienteRequestDTO;
import com.unam.facturacion.dto.response.ClienteResponseDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Mapper para convertir entre entidades Cliente y sus DTOs
 *
 * RESPONSABILIDADES:
 * - Conversión de ClienteRequestDTO -> Cliente (para crear/actualizar)
 * - Conversión de Cliente -> ClienteResponseDTO (para respuestas)
 * - Lógica de transformación centralizada
 *
 * NOTA: En proyectos grandes se puede usar MapStruct para automatizar esto
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Component
public class ClienteMapper {

    /**
     * Convierte un ClienteRequestDTO a una entidad Cliente nueva
     *
     * @param requestDTO Datos del cliente desde el request
     * @return Nueva entidad Cliente lista para persistir
     */
    public Cliente toEntity(ClienteRequestDTO requestDTO) {
        Cliente cliente = new Cliente();
        cliente.setRazonSocial(requestDTO.getRazonSocial() != null ?
            requestDTO.getRazonSocial().trim() : null);
        cliente.setNombre(requestDTO.getNombre() != null ? requestDTO.getNombre().trim() : null);
        cliente.setApellido(requestDTO.getApellido() != null ? requestDTO.getApellido().trim() : null);
        cliente.setEmail(requestDTO.getEmail().trim().toLowerCase());
        cliente.setCuitCuil(requestDTO.getCuitCuil().trim());
        cliente.setTelefono(requestDTO.getTelefono() != null ?
                requestDTO.getTelefono().trim() : null);
        cliente.setDireccion(requestDTO.getDireccion().trim());
        cliente.setCondicionFiscal(requestDTO.getCondicionFiscal());
        cliente.setObservaciones(requestDTO.getObservaciones());
        cliente.setActivo(true); // Por defecto activo
        cliente.setFechaCreacion(LocalDateTime.now());
        return cliente;
    }

    /**
     * Actualiza una entidad Cliente existente con datos del RequestDTO
     *
     * @param cliente Entidad existente a actualizar
     * @param requestDTO Nuevos datos
     * @return La misma entidad actualizada
     */
    public Cliente updateEntity(Cliente cliente, ClienteRequestDTO requestDTO) {
        cliente.setRazonSocial(requestDTO.getRazonSocial() != null ?
                requestDTO.getRazonSocial().trim() : null);
        cliente.setNombre(requestDTO.getNombre() != null ?
                requestDTO.getNombre().trim() : null);
        cliente.setApellido(requestDTO.getApellido() != null ?
                requestDTO.getApellido().trim() : null);
        cliente.setEmail(requestDTO.getEmail().trim().toLowerCase());
        cliente.setCuitCuil(requestDTO.getCuitCuil().trim());
        cliente.setTelefono(requestDTO.getTelefono() != null ?
                requestDTO.getTelefono().trim() : null);
        cliente.setDireccion(requestDTO.getDireccion().trim());
        cliente.setCondicionFiscal(requestDTO.getCondicionFiscal());
        cliente.setObservaciones(requestDTO.getObservaciones());
        cliente.setFechaActualizacion(LocalDateTime.now());
        return cliente;
    }

    /**
     * Convierte una entidad Cliente a ClienteResponseDTO
     *
     * @param cliente Entidad a convertir
     * @return DTO listo para enviar en la respuesta
     */
    public ClienteResponseDTO toResponseDTO(Cliente cliente) {
        return ClienteResponseDTO.builder()
                .id(cliente.getId())
                .razonSocial(cliente.getRazonSocial())
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellido())
                .nombreParaMostrar(ClienteResponseDTO.buildNombreParaMostrar(
                        cliente.getRazonSocial(), cliente.getNombre(), cliente.getApellido()))
                .email(cliente.getEmail())
                .cuitCuil(cliente.getCuitCuil())
                .telefono(cliente.getTelefono())
                .direccion(cliente.getDireccion())
                .condicionFiscal(cliente.getCondicionFiscal())
                .observaciones(cliente.getObservaciones())
                .activo(cliente.getActivo())
                .fechaCreacion(cliente.getFechaCreacion())
                .fechaActualizacion(cliente.getFechaActualizacion())
                .build();
    }
}