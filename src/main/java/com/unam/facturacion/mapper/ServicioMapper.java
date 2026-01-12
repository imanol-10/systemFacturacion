package com.unam.facturacion.mapper;

import com.unam.facturacion.domain.entity.Servicio;
import com.unam.facturacion.dto.request.ServicioRequestDTO;
import com.unam.facturacion.dto.response.ServicioResponseDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para servicios
 *
 * @author
 * @Version 1.0
 */
@Component
public class ServicioMapper {

    public Servicio toEntity(ServicioRequestDTO requestDTO) {
        Servicio servicio = new Servicio();
        servicio.setNombre(requestDTO.getNombre().trim());
        servicio.setDescripcion(requestDTO.getDescripcion() != null ?
                requestDTO.getDescripcion().trim() : null);
        servicio.setImporte(requestDTO.getImporte());
        servicio.setCategoria(requestDTO.getCategoria() != null ?
                requestDTO.getCategoria().trim() : null);
        servicio.setCodigo(requestDTO.getCodigo() != null ?
                requestDTO.getCodigo().trim() : null);
        servicio.setActivo(true);
        servicio.setFechaCreacion(LocalDateTime.now());
        return servicio;
    }

    public Servicio updateEntity(Servicio servicio, ServicioRequestDTO requestDTO) {
        servicio.setNombre(requestDTO.getNombre().trim());
        servicio.setDescripcion(requestDTO.getDescripcion() != null ?
                requestDTO.getDescripcion().trim() : null);
        servicio.setImporte(requestDTO.getImporte());
        servicio.setCategoria(requestDTO.getCategoria() != null ?
                requestDTO.getCategoria().trim() : null);
        servicio.setCodigo(requestDTO.getCodigo() != null ?
                requestDTO.getCodigo().trim() : null);
        servicio.setFechaActualizacion(LocalDateTime.now());
        return servicio;
    }

    public ServicioResponseDTO toResponseDTO(Servicio servicio) {
        if (servicio == null) {
            return null;
        }

        return ServicioResponseDTO.builder()
                .id(servicio.getId())
                .nombre(servicio.getNombre())
                .descripcion(servicio.getDescripcion())
                .importe(servicio.getImporte())
                .categoria(servicio.getCategoria())
                .codigo(servicio.getCodigo())
                .activo(servicio.getActivo())
                .fechaCreacion(servicio.getFechaCreacion())
                .fechaActualizacion(servicio.getFechaActualizacion())
                .cantidadCuentasActivas(servicio.contarCuentasActivas())
                .build();
    }

    public List<ServicioResponseDTO> toResponseDTOList(List<Servicio> servicios) {
        if (servicios == null) {
            return Collections.emptyList();
        }

        return servicios.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}
