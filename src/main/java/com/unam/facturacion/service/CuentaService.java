package com.unam.facturacion.service;

import com.unam.facturacion.domain.entity.Cliente;
import com.unam.facturacion.domain.entity.Cuenta;
import com.unam.facturacion.domain.entity.Servicio;
import com.unam.facturacion.domain.enums.EstadoCuenta;
import com.unam.facturacion.dto.request.CuentaRequestDTO;
import com.unam.facturacion.dto.response.CuentaResponseDTO;
import com.unam.facturacion.mapper.CuentaMapper;
import com.unam.facturacion.repository.ClienteRepository;
import com.unam.facturacion.repository.CuentaRepository;
import com.unam.facturacion.repository.ServicioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de Cuentas
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClienteRepository clienteRepository;
    private final ServicioRepository servicioRepository;
    private final CuentaMapper cuentaMapper;

    @Transactional
    public CuentaResponseDTO crearCuenta(CuentaRequestDTO requestDTO) {
        log.info("Creando cuenta para cliente ID: {}", requestDTO.getClienteId());

        // Validar cliente
        Cliente cliente = clienteRepository.findById(requestDTO.getClienteId())
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        // Validar servicio
        Servicio servicio = servicioRepository.findById(requestDTO.getServicioId())
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado"));

        // Validar que el servicio esté activo
        if (!Boolean.TRUE.equals(servicio.getActivo())) {
            throw new IllegalArgumentException("El servicio no está activo");
        }

        // Crear cuenta
        Cuenta cuenta = cuentaMapper.toEntity(requestDTO, cliente, servicio);

        // Generar número de cuenta único
        cuenta.setNumeroCuenta(generarNumeroCuenta());

        // Inicializar saldo con el importe del servicio
        cuenta.setSaldo(servicio.getImporte());

        Cuenta cuentaGuardada = cuentaRepository.save(cuenta);

        log.info("Cuenta creada exitosamente con ID: {}", cuentaGuardada.getId());
        return cuentaMapper.toResponseDTO(cuentaGuardada);
    }

    @Transactional
    public CuentaResponseDTO actualizarCuenta(Long id, CuentaRequestDTO requestDTO) {
        log.info("Actualizando cuenta ID: {}", id);

        Cuenta cuentaExistente = cuentaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada"));

        // Validar y actualizar servicio si cambió
        if (!cuentaExistente.getServicio().getId().equals(requestDTO.getServicioId())) {
            Servicio nuevoServicio = servicioRepository.findById(requestDTO.getServicioId())
                    .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado"));

            if (!Boolean.TRUE.equals(nuevoServicio.getActivo())) {
                throw new IllegalArgumentException("El servicio no está activo");
            }

            cuentaExistente.setServicio(nuevoServicio);
        }

        // Actualizar campos
        cuentaMapper.updateEntity(cuentaExistente, requestDTO);

        Cuenta cuentaGuardada = cuentaRepository.save(cuentaExistente);

        log.info("Cuenta actualizada exitosamente ID: {}", id);
        return cuentaMapper.toResponseDTO(cuentaGuardada);
    }

    public CuentaResponseDTO obtenerCuentaPorId(Long id) {
        log.debug("Buscando cuenta por ID: {}", id);

        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada con ID: " + id));

        return cuentaMapper.toResponseDTO(cuenta);
    }

    public List<CuentaResponseDTO> obtenerCuentasActivas() {
        log.debug("Obteniendo todas las cuentas activas");

        return cuentaRepository.findByActivoTrue()
                .stream()
                .map(cuentaMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public List<CuentaResponseDTO> obtenerCuentasPorCliente(Long clienteId) {
        log.debug("Obteniendo cuentas del cliente ID: {}", clienteId);

        return cuentaRepository.findByClienteId(clienteId)
                .stream()
                .map(cuentaMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public List<CuentaResponseDTO> obtenerCuentasPorEstado(EstadoCuenta estado) {
        log.debug("Obteniendo cuentas con estado: {}", estado);

        return cuentaRepository.findByEstado(estado)
                .stream()
                .map(cuentaMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void suspenderCuenta(Long id, String motivo) {
        log.info("Suspendiendo cuenta ID: {}", id);

        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada"));

        cuenta.suspender(motivo);
        cuentaRepository.save(cuenta);

        log.info("Cuenta suspendida exitosamente ID: {}", id);
    }

    @Transactional
    public void reactivarCuenta(Long id) {
        log.info("Reactivando cuenta ID: {}", id);

        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada"));

        cuenta.reactivar();
        cuentaRepository.save(cuenta);

        log.info("Cuenta reactivada exitosamente ID: {}", id);
    }

    @Transactional
    public void cancelarCuenta(Long id, String motivo) {
        log.info("Cancelando cuenta ID: {}", id);

        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada"));

        cuenta.cancelar(motivo);
        cuentaRepository.save(cuenta);

        log.info("Cuenta cancelada exitosamente ID: {}", id);
    }

    private String generarNumeroCuenta() {
        long count = cuentaRepository.count() + 1;
        int year = LocalDateTime.now().getYear();
        return String.format("CTA-%d-%06d", year, count);
    }
}