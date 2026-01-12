package com.unam.facturacion.controller;

import com.unam.facturacion.dto.request.AnularFacturaRequestDTO;
import com.unam.facturacion.dto.response.FacturaResponseDTO;
import com.unam.facturacion.dto.response.NotaCreditoResponseDTO;
import com.unam.facturacion.dto.response.ProcesoMasivoResponseDTO;
import com.unam.facturacion.service.FacturacionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para gestión de Facturación
 *
 * RESPONSABILIDADES:
 * - HU-05: Generar factura individual para una cuenta
 * - HU-07: Ejecutar facturación masiva por período
 * - HU-11: Anular facturas y emitir notas de crédito
 *
 * IMPORTANTE:
 * - Trabaja SOLO con DTOs, nunca con entidades
 * - Los errores son manejados por GlobalExceptionHandler
 * - Todas las operaciones están logueadas
 *
 * TAREAS: T-17, T-23, T-33
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Slf4j
@Validated // Habilita validaciones en @RequestParam
@RestController
@RequestMapping("/api/facturacion")
@RequiredArgsConstructor
public class FacturacionController {

    private final FacturacionService facturacionService;

    // ==========================================
    // HU-05: FACTURACIÓN INDIVIDUAL
    // ==========================================

    /**
     * POST /api/facturacion/cuentas/{idCuenta}/generar
     * Genera una factura para una cuenta específica
     *
     * PROCESO:
     * 1. Busca la cuenta por ID
     * 2. Valida que tenga consumos sin facturar
     * 3. Genera la factura con los items correspondientes
     * 4. Actualiza el estado de la cuenta
     *
     * @param idCuenta ID de la cuenta a facturar
     * @return 201 CREATED con la factura generada
     * @throws IllegalArgumentException si la cuenta no existe o no tiene consumos
     *
     * TAREA: T-14, T-17
     */
    @PostMapping("/cuentas/{idCuenta}/generar")
    public ResponseEntity<FacturaResponseDTO> generarFacturaParaCuenta(
            @PathVariable Long idCuenta) {

        log.info("POST /api/facturacion/cuentas/{}/generar - Generar factura individual", idCuenta);

        FacturaResponseDTO facturaGenerada = facturacionService.generarFacturaIndividual(idCuenta);

        log.info("Factura generada exitosamente. ID Factura: {}, Total: ${}",
                facturaGenerada.getId(), facturaGenerada.getTotal());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(facturaGenerada);
    }

    // ==========================================
    // HU-07: FACTURACIÓN MASIVA
    // ==========================================

    /**
     * POST /api/facturacion/masiva?periodo=MM/YYYY
     * Ejecuta la facturación masiva para todas las cuentas de un período
     *
     * PROCESO:
     * 1. Busca todas las cuentas activas con consumos en el período
     * 2. Genera una factura para cada cuenta
     * 3. Registra el proceso masivo con estadísticas
     * 4. Maneja errores individuales sin detener el proceso completo
     *
     * @param periodo Período en formato MM/YYYY (ej: "11/2025")
     * @return 201 CREATED con el resumen del proceso masivo
     * @throws IllegalArgumentException si el período es inválido
     *
     * EJEMPLO: POST /api/facturacion/masiva?periodo=11/2025
     *
     * TAREA: T-22, T-23
     */
    @PostMapping("/masiva")
    public ResponseEntity<ProcesoMasivoResponseDTO> generarFacturacionMasiva(
            @RequestParam
            @NotBlank(message = "El período es obligatorio")
            @Pattern(
                    regexp = "^(0[1-9]|1[0-2])/\\d{4}$",
                    message = "El período debe tener formato MM/YYYY (ej: 11/2025)"
            )
            String periodo) {

        log.info("POST /api/facturacion/masiva?periodo={} - Iniciar facturación masiva", periodo);

        ProcesoMasivoResponseDTO resultado = facturacionService.ejecutarFacturacionMasiva(periodo);

        log.info("Facturación masiva completada. Facturas generadas: {}, Total: ${}, Errores: {}",
                resultado.getCantidadFacturas(),
                resultado.getMontoTotal(),
                resultado.getCantidadErrores());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resultado);
    }

    /**
     * GET /api/facturacion/masiva/{id}
     * Obtiene el detalle de un proceso masivo ejecutado
     *
     * @param id ID del proceso masivo
     * @return 200 OK con los detalles del proceso
     * @throws IllegalArgumentException si no existe
     */
    @GetMapping("/masiva/{id}")
    public ResponseEntity<ProcesoMasivoResponseDTO> obtenerProcesoMasivo(
            @PathVariable Long id) {

        log.info("GET /api/facturacion/masiva/{} - Obtener proceso masivo", id);

        ProcesoMasivoResponseDTO proceso = facturacionService.obtenerProcesoMasivo(id);

        return ResponseEntity.ok(proceso);
    }

    // ==========================================
    // HU-11: ANULACIÓN DE FACTURAS
    // ==========================================

    /**
     * POST /api/facturacion/{id}/anular
     * Anula una factura y emite una nota de crédito
     *
     * PROCESO:
     * 1. Valida que la factura exista y no esté ya anulada
     * 2. Cambia el estado de la factura a ANULADA
     * 3. Genera una Nota de Crédito por el monto total
     * 4. Actualiza el saldo del cliente
     *
     * @param id ID de la factura a anular
     * @param requestDTO Motivo de la anulación (opcional)
     * @return 200 OK con la nota de crédito generada
     * @throws IllegalArgumentException si la factura no existe o ya está anulada
     *
     * EJEMPLO DE REQUEST:
     * {
     *   "motivo": "Error en facturación - Cliente no consumió el servicio"
     * }
     *
     * TAREA: T-33
     */
    @PostMapping("/{id}/anular")
    public ResponseEntity<NotaCreditoResponseDTO> anularFactura(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) AnularFacturaRequestDTO requestDTO) {

        log.info("POST /api/facturacion/{}/anular - Anular factura", id);

        String motivo = (requestDTO != null && requestDTO.getMotivo() != null)
                ? requestDTO.getMotivo()
                : "Anulación solicitada por el sistema";

        NotaCreditoResponseDTO notaCredito = facturacionService.anularFactura(id, motivo);

        log.info("Factura anulada exitosamente. ID Factura: {}, ID Nota de Crédito: {}, Monto: ${}",
                id, notaCredito.getId(), notaCredito.getMonto());

        return ResponseEntity.ok(notaCredito);
    }

    /**
     * GET /api/facturacion/{id}
     * Obtiene el detalle de una factura
     *
     * @param id ID de la factura
     * @return 200 OK con la factura
     * @throws IllegalArgumentException si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<FacturaResponseDTO> obtenerFactura(@PathVariable Long id) {
        log.info("GET /api/facturacion/{} - Obtener factura", id);

        FacturaResponseDTO factura = facturacionService.obtenerFacturaPorId(id);

        return ResponseEntity.ok(factura);
    }

    /**
     * GET /api/facturacion/cliente/{idCliente}
     * Obtiene todas las facturas de un cliente
     *
     * @param idCliente ID del cliente
     * @return 200 OK con lista de facturas
     */
    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<FacturaResponseDTO>> obtenerFacturasPorCliente(
            @PathVariable Long idCliente) {

        log.info("GET /api/facturacion/cliente/{} - Obtener facturas del cliente", idCliente);

        List<FacturaResponseDTO> facturas = facturacionService.obtenerFacturasPorCliente(idCliente);

        log.debug("Se encontraron {} facturas para el cliente {}", facturas.size(), idCliente);

        return ResponseEntity.ok(facturas);
    }
}