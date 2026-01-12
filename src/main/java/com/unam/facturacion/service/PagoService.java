package com.unam.facturacion.service;

import com.unam.facturacion.domain.entity.Factura;
import com.unam.facturacion.domain.entity.Pago;
import com.unam.facturacion.domain.enums.EstadoFactura;
import com.unam.facturacion.dto.request.PagoRequestDTO;
import com.unam.facturacion.dto.response.PagoResponseDTO;
import com.unam.facturacion.mapper.PagoMapper;
import com.unam.facturacion.repository.FacturaRepository;
import com.unam.facturacion.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de Pagos
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PagoService {

    private final PagoRepository pagoRepository;
    private final FacturaRepository facturaRepository;
    private final PagoMapper pagoMapper;

    @Transactional
    public PagoResponseDTO registrarPago(PagoRequestDTO requestDTO) {
        log.info("Registrando pago para factura ID: {}", requestDTO.getFacturaId());

        // Buscar factura
        Factura factura = facturaRepository.findById(requestDTO.getFacturaId())
                .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada"));

        // Validar que la factura no esté anulada
        if (Boolean.TRUE.equals(factura.getAnulada())) {
            throw new IllegalArgumentException("No se puede pagar una factura anulada");
        }

        // Validar que la factura no esté ya pagada
        if (EstadoFactura.PAGADA.equals(factura.getEstado())) {
            throw new IllegalArgumentException("La factura ya está completamente pagada");
        }

        // Validar que el monto no exceda el saldo pendiente
        if (requestDTO.getMonto().compareTo(factura.getSaldoPendiente()) > 0) {
            throw new IllegalArgumentException(
                    String.format("El monto ($%s) excede el saldo pendiente ($%s)",
                            requestDTO.getMonto(), factura.getSaldoPendiente())
            );
        }

        // Crear pago
        Pago pago = pagoMapper.toEntity(requestDTO, factura);
        Pago pagoGuardado = pagoRepository.save(pago);

        // Actualizar factura
        factura.registrarPago(pagoGuardado);
        facturaRepository.save(factura);

        log.info("Pago registrado exitosamente. ID: {}, Monto: ${}, Nuevo saldo: ${}",
                pagoGuardado.getId(), pagoGuardado.getMonto(), factura.getSaldoPendiente());

        return pagoMapper.toResponseDTO(pagoGuardado);
    }

    public PagoResponseDTO obtenerPagoPorId(Long id) {
        log.debug("Buscando pago por ID: {}", id);

        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado con ID: " + id));

        return pagoMapper.toResponseDTO(pago);
    }

    public List<PagoResponseDTO> obtenerPagosPorFactura(Long facturaId) {
        log.debug("Obteniendo pagos de factura ID: {}", facturaId);

        return pagoRepository.findByFacturaId(facturaId)
                .stream()
                .map(pagoMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public List<PagoResponseDTO> obtenerPagosPorCliente(Long clienteId) {
        log.debug("Obteniendo pagos del cliente ID: {}", clienteId);

        return pagoRepository.findByClienteId(clienteId)
                .stream()
                .map(pagoMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public BigDecimal calcularTotalPagadoPorFactura(Long facturaId) {
        log.debug("Calculando total pagado para factura ID: {}", facturaId);

        return pagoRepository.findByFacturaId(facturaId)
                .stream()
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}