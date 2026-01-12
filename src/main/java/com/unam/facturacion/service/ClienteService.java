package com.unam.facturacion.service;

import com.unam.facturacion.domain.entity.Cliente;
import com.unam.facturacion.dto.request.ClienteRequestDTO;
import com.unam.facturacion.dto.response.ClienteResponseDTO;
import com.unam.facturacion.mapper.ClienteMapper;
import com.unam.facturacion.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de Clientes
 *
 * RESPONSABILIDADES:
 * - Lógica de negocio de clientes
 * - Validaciones de negocio (email único, CUIT único, etc.)
 * - Coordinación entre Repository y Mapper
 * - Manejo transaccional
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    /**
     * Crea un nuevo cliente
     *
     * @param requestDTO Datos del cliente
     * @return Cliente creado
     * @throws IllegalArgumentException si email o CUIT ya existen
     */
    @Transactional
    public ClienteResponseDTO crearCliente(ClienteRequestDTO requestDTO) {
        log.info("Creando cliente con email: {}", requestDTO.getEmail());

        // Validación de negocio: email único
        if (clienteRepository.existsByEmail(requestDTO.getEmail().trim().toLowerCase())) {
            log.warn("Intento de crear cliente con email duplicado: {}", requestDTO.getEmail());
            throw new IllegalArgumentException("Ya existe un cliente con el email: " + requestDTO.getEmail());
        }

        // Validación de negocio: CUIT único
        if (clienteRepository.existsByCuitCuil(requestDTO.getCuitCuil().trim())) {
            log.warn("Intento de crear cliente con CUIT/CUIL duplicado: {}", requestDTO.getCuitCuil());
            throw new IllegalArgumentException("Ya existe un cliente con el CUIT/CUIL: " + requestDTO.getCuitCuil());
        }

        // Conversión y persistencia
        Cliente cliente = clienteMapper.toEntity(requestDTO);
        Cliente clienteGuardado = clienteRepository.save(cliente);

        log.info("Cliente creado exitosamente con ID: {}", clienteGuardado.getId());
        return clienteMapper.toResponseDTO(clienteGuardado);
    }

    /**
     * Actualiza un cliente existente
     *
     * @param id ID del cliente
     * @param requestDTO Nuevos datos
     * @return Cliente actualizado
     * @throws IllegalArgumentException si el cliente no existe o hay duplicados
     */
    @Transactional
    public ClienteResponseDTO actualizarCliente(Long id, ClienteRequestDTO requestDTO) {
        log.info("Actualizando cliente ID: {}", id);

        // Buscar cliente existente
        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new IllegalArgumentException("Cliente no encontrado con ID: " + id);
                });

        // Validar email único (si cambió)
        String emailNuevo = requestDTO.getEmail().trim().toLowerCase();
        if (!clienteExistente.getEmail().equals(emailNuevo) &&
                clienteRepository.existsByEmail(emailNuevo)) {
            log.warn("Intento de actualizar con email duplicado: {}", emailNuevo);
            throw new IllegalArgumentException("Ya existe otro cliente con el email: " + emailNuevo);
        }

        // Validar CUIT único (si cambió)
        String cuitNuevo = requestDTO.getCuitCuil().trim();
        if (!clienteExistente.getCuitCuil().equals(cuitNuevo) &&
                clienteRepository.existsByCuitCuil(cuitNuevo)) {
            log.warn("Intento de actualizar con CUIT/CUIL duplicado: {}", cuitNuevo);
            throw new IllegalArgumentException("Ya existe otro cliente con el CUIT/CUIL: " + cuitNuevo);
        }

        // Actualizar y persistir
        Cliente clienteActualizado = clienteMapper.updateEntity(clienteExistente, requestDTO);
        Cliente clienteGuardado = clienteRepository.save(clienteActualizado);

        log.info("Cliente actualizado exitosamente ID: {}", id);
        return clienteMapper.toResponseDTO(clienteGuardado);
    }

    /**
     * Obtiene un cliente por ID
     *
     * @param id ID del cliente
     * @return Cliente encontrado
     * @throws IllegalArgumentException si no existe
     */
    public ClienteResponseDTO obtenerClientePorId(Long id) {
        log.debug("Buscando cliente por ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new IllegalArgumentException("Cliente no encontrado con ID: " + id);
                });

        return clienteMapper.toResponseDTO(cliente);
    }

    /**
     * Obtiene todos los clientes activos
     *
     * @return Lista de clientes activos
     */
    public List<ClienteResponseDTO> obtenerClientesActivos() {
        log.debug("Obteniendo todos los clientes activos");

        return clienteRepository.findByActivoTrue()
                .stream()
                .map(clienteMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene todos los clientes (activos e inactivos)
     *
     * @return Lista completa de clientes
     */
    public List<ClienteResponseDTO> obtenerTodosLosClientes() {
        log.debug("Obteniendo todos los clientes");

        return clienteRepository.findAll()
                .stream()
                .map(clienteMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Busca clientes por nombre o apellido (búsqueda parcial)
     *
     * @param termino Término de búsqueda
     * @return Lista de clientes que coinciden
     */
    public List<ClienteResponseDTO> buscarClientes(String termino) {
        log.debug("Buscando clientes con término: {}", termino);

        String terminoLimpio = termino.trim().toLowerCase();
        return clienteRepository.findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                        terminoLimpio, terminoLimpio)
                .stream()
                .map(clienteMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Desactiva un cliente (soft delete)
     *
     * @param id ID del cliente
     * @throws IllegalArgumentException si no existe
     */
    @Transactional
    public void desactivarCliente(Long id) {
        log.info("Desactivando cliente ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new IllegalArgumentException("Cliente no encontrado con ID: " + id);
                });

        cliente.setActivo(false);
        cliente.setFechaActualizacion(LocalDateTime.now());
        clienteRepository.save(cliente);

        log.info("Cliente desactivado exitosamente ID: {}", id);
    }

    /**
     * Reactiva un cliente previamente desactivado
     *
     * @param id ID del cliente
     * @throws IllegalArgumentException si no existe
     */
    @Transactional
    public void reactivarCliente(Long id) {
        log.info("Reactivando cliente ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new IllegalArgumentException("Cliente no encontrado con ID: " + id);
                });

        cliente.setActivo(true);
        cliente.setFechaActualizacion(LocalDateTime.now());
        clienteRepository.save(cliente);

        log.info("Cliente reactivado exitosamente ID: {}", id);
    }

    /**
     * Obtiene un cliente por su CUIT/CUIL
     *
     * @param cuit CUIT/CUIL a buscar
     * @return Cliente encontrado
     * @throws IllegalArgumentException si no existe
     */
    public ClienteResponseDTO obtenerClientePorCuit(String cuit) {
        log.debug("Buscando cliente por CUIT: {}", cuit);

        Cliente cliente = clienteRepository.findByCuitCuil(cuit.trim())
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con CUIT: {}", cuit);
                    return new IllegalArgumentException("Cliente no encontrado con CUIT/CUIL: " + cuit);
                });

        return clienteMapper.toResponseDTO(cliente);
    }

    /**
     * Verifica si un cliente existe por ID
     *
     * @param id ID del cliente
     * @return true si existe
     */
    public boolean existeCliente(Long id) {
        return clienteRepository.existsById(id);
    }
}