package com.unam.facturacion.controller;

import com.unam.facturacion.dto.request.ClienteRequestDTO;
import com.unam.facturacion.dto.response.ClienteResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.unam.facturacion.domain.entity.Cliente;
import com.unam.facturacion.service.ClienteService;
import java.util.List;

/**
 * Tarea T-17: API REST para el ABM de Clientes (HU-01).
 */

@Slf4j
@RestController
@RequestMapping("/api/clientes") // URL base para todo lo de clientes
@RequiredArgsConstructor
public class ClienteController {


    private final ClienteService clienteService;

    // ==========================================
    // ALTA (Create)
    // ==========================================

    /**
     * POST /api/clientes
     * Crea un nuevo cliente en el sistema
     *
     * VALIDACIONES:
     * - Nombre/apellido o razón social obligatorios
     * - Email único y con formato válido
     * - CUIT/CUIL único y con formato XX-XXXXXXXX-X
     * - Condición fiscal válida
     *
     * @param requestDTO Datos del cliente a crear
     * @return 201 CREATED con el cliente creado
     *
     * EJEMPLO DE REQUEST:
     * {
     *   "nombre": "Juan",
     *   "apellido": "Pérez",
     *   "email": "juan.perez@example.com",
     *   "cuitCuil": "20-12345678-9",
     *   "telefono": "+54 11 1234-5678",
     *   "direccion": "Av. Corrientes 1234, CABA",
     *   "condicionFiscal": "RESPONSABLE_INSCRIPTO"
     * }
     */
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> crearCliente(
            @Valid @RequestBody ClienteRequestDTO requestDTO) {

        log.info("POST /api/clientes - Crear nuevo cliente con email: {}", requestDTO.getEmail());
        ClienteResponseDTO clienteCreado = clienteService.crearCliente(requestDTO);
        log.info("Cliente creado exitosamente con ID: {}", clienteCreado.getId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clienteCreado);
    }

    // ==========================================
    // CONSULTA (Read)
    // ==========================================


    /**
     * GET /api/clientes/{id}
     * Obtiene un cliente por su ID
     *
     * @param id ID del cliente
     * @return 200 OK con el cliente encontrado
     * @throws IllegalArgumentException si no existe (manejada por GlobalExceptionHandler)
     *
     * NOTA: Antes usabas CUIT en la URL, ahora usamos ID técnico
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> obtenerClientePorId(
            @PathVariable Long id) {
        log.info("GET /api/clientes/{} - Obtener cliente", id);
        ClienteResponseDTO cliente = clienteService.obtenerClientePorId(id);

        return ResponseEntity.ok(cliente);
    }

    /**
     * GET /api/clientes
     * Obtiene todos los clientes activos del sistema
     *
     * @return 200 OK con lista de clientes activos
     *
     * MEJORA FUTURA: Implementar paginación para sistemas con muchos registros
     */

    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> obtenerClientesActivos() {
        log.info("GET /api/clientes - Obtener clientes activos");
        List<ClienteResponseDTO> clientes = clienteService.obtenerClientesActivos();
        log.debug("Se encontraron {} clientes activos", clientes.size());

        return ResponseEntity.ok(clientes);
    }

    /**
     * GET /api/clientes/todos
     * Obtiene TODOS los clientes (activos e inactivos)
     *
     * @return 200 OK con lista completa de clientes
     *
     * USO: Para reportes o administración
     */
    @GetMapping("/todos")
    public ResponseEntity<List<ClienteResponseDTO>> obtenerTodosLosClientes() {
        log.info("GET /api/Clientes/todos - Obtener todos los clientes");
        List<ClienteResponseDTO> clientes = clienteService.obtenerTodosLosClientes();
        log.debug("Se encontraron {} clientes en total", clientes.size());

        return ResponseEntity.ok(clientes);
    }

    /**
     * GET /api/clientes/buscar?termino=valor
     * Busca clientes por nombre, apellido o razón social
     *
     * @param termino Término de búsqueda (mínimo 2 caracteres recomendado)
     * @return 200 OK con lista de clientes encontrados
     *
     * EJEMPLO: GET /api/clientes/buscar?termino=Juan
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<ClienteResponseDTO>> buscarClientes(
            @RequestParam String termino) {

        log.info("GET /api/clientes/buscar?termino={} - Buscar clientes", termino);

        if (termino == null || termino.trim().length() < 2) {
            log.warn("Término de búsqueda demasiado corto: '{}'", termino);
            throw new IllegalArgumentException("El término de búsqueda debe tener al menos 2 caracteres");
        }

        List<ClienteResponseDTO> clientes = clienteService.buscarClientes(termino);
        log.debug("Se encontraron {} clientes con término '{}'", clientes.size(), termino);

        return ResponseEntity.ok(clientes);
    }

    /**
     * GET /api/clientes/por-cuit/{cuit}
     * Busca un cliente por su CUIT/CUIL
     *
     * @param cuit CUIT/CUIL a buscar (formato: XX-XXXXXXXX-X)
     * @return 200 OK con el cliente encontrado
     * @throws IllegalArgumentException si no existe
     *
     * NOTA: Mantuvimos este endpoint para compatibilidad con tu código anterior
     * pero ahora el ID técnico es la forma principal de identificar clientes
     */
    @GetMapping("/por-cuit/{cuit}")
    public ResponseEntity<ClienteResponseDTO> obtenerPorCuit(
            @PathVariable String cuit) {

        log.info("GET /api/clientes/por-cuit/{} - Obtener cliente por CUIT", cuit);
        ClienteResponseDTO cliente = clienteService.obtenerClientePorCuit(cuit);

        return ResponseEntity.ok(cliente);
    }

    // ==========================================
    // MODIFICACIÓN (Update)
    // ==========================================

    /**
     * PUT /api/clientes/{id}
     * Actualiza un cliente existente
     *
     * @param id ID del cliente a actualizar
     * @param requestDTO Nuevos datos del cliente
     * @return 200 OK con el cliente actualizado
     * @throws IllegalArgumentException si el cliente no existe o hay datos duplicados
     *
     * EJEMPLO DE REQUEST: (mismo formato que POST)
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> actualizarCliente(
            @PathVariable Long id,
            @Valid @RequestBody ClienteRequestDTO requestDTO) {

        log.info("PUT /api/clientes/{} - Actualizar cliente", id);
        ClienteResponseDTO clienteActualizado = clienteService.actualizarCliente(id, requestDTO);
        log.info("Cliente actualizado exitosamente ID: {}", id);

        return ResponseEntity.ok(clienteActualizado);
    }

    // ==========================================
    // BAJA (Delete - Soft Delete)
    // ==========================================

    /**
     * DELETE /api/clientes/{id}
     * Desactiva un cliente (soft delete)
     *
     * IMPORTANTE: No borra físicamente el registro, solo lo marca como inactivo
     * Esto preserva el histórico de operaciones y la integridad referencial
     *
     * @param id ID del cliente a desactivar
     * @return 204 NO CONTENT
     * @throws IllegalArgumentException si el cliente no existe
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivarCliente(@PathVariable Long id) {
        log.info("DELETE /api/clientes/{} - Desactivar cliente", id);
        clienteService.desactivarCliente(id);
        log.info("Cliente desactivado exitosamente ID: {}", id);

        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /api/clientes/{id}/reactivar
     * Reactiva un cliente previamente desactivado
     *
     * @param id ID del cliente a reactivar
     * @return 204 NO CONTENT
     * @throws IllegalArgumentException si el cliente no existe
     */
    @PatchMapping("/{id}/reactivar")
    public ResponseEntity<Void> reactivarCliente(@PathVariable Long id) {
        log.info("PATCH /api/clientes/{}/reactivar - Reactivar cliente", id);
        clienteService.reactivarCliente(id);
        log.info("Cliente reactivado exitosamente ID: {}", id);

        return ResponseEntity.noContent().build();
    }
}