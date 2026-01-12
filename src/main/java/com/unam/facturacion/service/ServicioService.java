package com.unam.facturacion.service;

import com.unam.facturacion.domain.entity.Servicio;
import com.unam.facturacion.dto.request.ServicioRequestDTO;
import com.unam.facturacion.dto.response.ServicioResponseDTO;
import com.unam.facturacion.mapper.ServicioMapper;
import com.unam.facturacion.repository.ServicioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestion del catalogo de Servicios
 *
 * RESPONSABILIDADES:
 * - CRUD de servicios ofrecidos
 * - validaciones de negocio (nombre unico, precio valido)
 * - Control de activacion/desactivacion
 * - Consultas del catalogo
 *
 * @Author Sistema de facturacion
 * @Version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServicioService {

    private final ServicioRepository servicioRepository;
    private final ServicioMapper servicioMapper;

    public ServicioResponseDTO crearServicio(ServicioRequestDTO requestDTO) {
        log.info("Creando servicio: {}", requestDTO.getNombre());

        // Validar que el nombre sea único
        if (servicioRepository.existsByNombre(requestDTO.getNombre().trim())) {
            log.warn("Intento de crear servicio con nombre duplicado: {}", requestDTO.getNombre());
            throw new IllegalArgumentException("Ya existe un servicio con el nombre: " + requestDTO.getNombre());
        }

        // Crear y guardar
        Servicio servicio = servicioMapper.toEntity(requestDTO);
        Servicio servicioGuardado = servicioRepository.save(servicio);

        log.info("Servicio creado exitosamente con ID: {}", servicioGuardado.getId());
        return servicioMapper.toResponseDTO(servicioGuardado);
    }

    /**
     * Actualiza un servicio existente
     *
     * @param id ID del servicio
     * @param requestDTO Nuevos datos
     * @return Servicio actualizado
     * @throws IllegalArgumentException si no existe o hay duplicados
     */
    @Transactional
    public ServicioResponseDTO actualizarServicio(Long id, ServicioRequestDTO requestDTO) {
        log.info("Actualizando servicio ID: {}", id);

        // Buscar servicio existente
        Servicio servicioExistente = servicioRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Servicio no encontrado con ID: {}", id);
                    return new IllegalArgumentException("Servicio no encontrado con ID: " + id);
                });

        // Validar nombre único (si cambió)
        String nombreNuevo = requestDTO.getNombre().trim();
        if (!servicioExistente.getNombre().equalsIgnoreCase(nombreNuevo) &&
                servicioRepository.existsByNombre(nombreNuevo)) {
            log.warn("Intento de actualizar con nombre duplicado: {}", nombreNuevo);
            throw new IllegalArgumentException("Ya existe otro servicio con el nombre: " + nombreNuevo);
        }

        // Actualizar
        Servicio servicioActualizado = servicioMapper.updateEntity(servicioExistente, requestDTO);
        Servicio servicioGuardado = servicioRepository.save(servicioActualizado);

        log.info("Servicio actualizado exitosamente ID: {}", id);
        return servicioMapper.toResponseDTO(servicioGuardado);
    }

    /**
     * Obtiene un servicio por ID
     *
     * @param id ID del servicio
     * @return Servicio encontrado
     * @throws IllegalArgumentException si no existe
     */
    public ServicioResponseDTO obtenerServicioPorId(Long id) {
        log.debug("Buscando servicio por ID: {}", id);

        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Servicio no encontrado con ID: {}", id);
                    return new IllegalArgumentException("Servicio no encontrado con ID: " + id);
                });

        return servicioMapper.toResponseDTO(servicio);
    }

    /**
     * Obtiene todos los servicios activos
     *
     * @return Lista de servicios activos
     */
    public List<ServicioResponseDTO> obtenerServiciosActivos() {
        log.debug("Obteniendo todos los servicios activos");

        return servicioRepository.findByActivoTrue()
                .stream()
                .map(servicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene todos los servicios (activos e inactivos)
     *
     * @return Lista completa de servicios
     */
    public List<ServicioResponseDTO> obtenerTodosLosServicios() {
        log.debug("Obteniendo todos los servicios");

        return servicioRepository.findAll()
                .stream()
                .map(servicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Busca servicios por nombre o categoría
     *
     * @param termino Término de búsqueda
     * @return Lista de servicios que coinciden
     */
    public List<ServicioResponseDTO> buscarServicios(String termino) {
        log.debug("Buscando servicios con término: {}", termino);

        String terminoLimpio = termino.trim().toLowerCase();
        return servicioRepository.findByNombreContainingIgnoreCaseOrCategoriaContainingIgnoreCase(
                        terminoLimpio, terminoLimpio)
                .stream()
                .map(servicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene servicios por categoría
     *
     * @param categoria Categoría a filtrar
     * @return Lista de servicios de esa categoría
     */
    public List<ServicioResponseDTO> obtenerServiciosPorCategoria(String categoria) {
        log.debug("Obteniendo servicios de categoría: {}", categoria);

        return servicioRepository.findByCategoria(categoria)
                .stream()
                .map(servicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Desactiva un servicio (soft delete)
     *
     * @param id ID del servicio
     * @throws IllegalArgumentException si no existe o tiene cuentas activas
     */
    @Transactional
    public void desactivarServicio(Long id) {
        log.info("Desactivando servicio ID: {}", id);

        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Servicio no encontrado con ID: {}", id);
                    return new IllegalArgumentException("Servicio no encontrado con ID: " + id);
                });

        // Verificar que no tenga cuentas activas
        long cuentasActivas = servicio.contarCuentasActivas();
        if (cuentasActivas > 0) {
            log.warn("Intento de desactivar servicio con {} cuentas activas", cuentasActivas);
            throw new IllegalArgumentException(
                    String.format("No se puede desactivar el servicio porque tiene %d cuentas activas", cuentasActivas)
            );
        }

        servicio.desactivar();
        servicioRepository.save(servicio);

        log.info("Servicio desactivado exitosamente ID: {}", id);
    }

    /**
     * Reactiva un servicio previamente desactivado
     *
     * @param id ID del servicio
     */
    @Transactional
    public void reactivarServicio(Long id) {
        log.info("Reactivando servicio ID: {}", id);

        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Servicio no encontrado con ID: {}", id);
                    return new IllegalArgumentException("Servicio no encontrado con ID: " + id);
                });

        servicio.reactivar();
        servicioRepository.save(servicio);

        log.info("Servicio reactivado exitosamente ID: {}", id);
    }

    /**
     * Verifica si un servicio existe por ID
     *
     * @param id ID del servicio
     * @return true si existe
     */
    public boolean existeServicio(Long id) {
        return servicioRepository.existsById(id);
    }

}
