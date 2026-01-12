package com.unam.facturacion.controller;

import com.unam.facturacion.domain.enums.EstadoCuenta;
import com.unam.facturacion.dto.request.CuentaRequestDTO;
import com.unam.facturacion.dto.response.CuentaResponseDTO;
import com.unam.facturacion.service.CuentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para gestión de Cuentas
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @PostMapping
    public ResponseEntity<CuentaResponseDTO> crearCuenta(
            @Valid @RequestBody CuentaRequestDTO requestDTO) {

        log.info("POST /api/cuentas - Crear nueva cuenta");
        CuentaResponseDTO cuentaCreada = cuentaService.crearCuenta(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaCreada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> actualizarCuenta(
            @PathVariable Long id,
            @Valid @RequestBody CuentaRequestDTO requestDTO) {

        log.info("PUT /api/cuentas/{} - Actualizar cuenta", id);
        CuentaResponseDTO cuentaActualizada = cuentaService.actualizarCuenta(id, requestDTO);
        return ResponseEntity.ok(cuentaActualizada);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> obtenerCuentaPorId(@PathVariable Long id) {
        log.info("GET /api/cuentas/{} - Obtener cuenta", id);
        CuentaResponseDTO cuenta = cuentaService.obtenerCuentaPorId(id);
        return ResponseEntity.ok(cuenta);
    }

    @GetMapping
    public ResponseEntity<List<CuentaResponseDTO>> obtenerCuentasActivas() {
        log.info("GET /api/cuentas - Obtener cuentas activas");
        List<CuentaResponseDTO> cuentas = cuentaService.obtenerCuentasActivas();
        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<CuentaResponseDTO>> obtenerCuentasPorCliente(
            @PathVariable Long clienteId) {

        log.info("GET /api/cuentas/cliente/{} - Obtener cuentas del cliente", clienteId);
        List<CuentaResponseDTO> cuentas = cuentaService.obtenerCuentasPorCliente(clienteId);
        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<CuentaResponseDTO>> obtenerCuentasPorEstado(
            @PathVariable EstadoCuenta estado) {

        log.info("GET /api/cuentas/estado/{} - Obtener cuentas por estado", estado);
        List<CuentaResponseDTO> cuentas = cuentaService.obtenerCuentasPorEstado(estado);
        return ResponseEntity.ok(cuentas);
    }

    @PatchMapping("/{id}/suspender")
    public ResponseEntity<Void> suspenderCuenta(
            @PathVariable Long id,
            @RequestParam(required = false) String motivo) {

        log.info("PATCH /api/cuentas/{}/suspender - Suspender cuenta", id);
        cuentaService.suspenderCuenta(id, motivo);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reactivar")
    public ResponseEntity<Void> reactivarCuenta(@PathVariable Long id) {
        log.info("PATCH /api/cuentas/{}/reactivar - Reactivar cuenta", id);
        cuentaService.reactivarCuenta(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCuenta(
            @PathVariable Long id,
            @RequestParam(required = false) String motivo) {

        log.info("DELETE /api/cuentas/{} - Cancelar cuenta", id);
        cuentaService.cancelarCuenta(id, motivo);
        return ResponseEntity.noContent().build();
    }
}