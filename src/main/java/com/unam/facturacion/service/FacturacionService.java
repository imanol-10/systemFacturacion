package com.unam.facturacion.service;

import com.unam.facturacion.domain.ProcesoMasivo;
import com.unam.facturacion.domain.entity.*;
import com.unam.facturacion.domain.enums.EstadoCuenta;
import com.unam.facturacion.domain.enums.EstadoFactura;
import com.unam.facturacion.dto.response.FacturaResponseDTO;
import com.unam.facturacion.dto.response.NotaCreditoResponseDTO;
import com.unam.facturacion.dto.response.ProcesoMasivoResponseDTO;
import com.unam.facturacion.mapper.FacturaMapper;
import com.unam.facturacion.mapper.NotaCreditoMapper;
import com.unam.facturacion.mapper.ProcesoMasivoMapper;
import com.unam.facturacion.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de lógica de negocio para Facturación
 *
 * RESPONSABILIDADES:
 * - HU-05: Generar factura individual
 * - HU-07: Ejecutar facturación masiva
 * - HU-11: Anular facturas
 * - Cálculos de importes e impuestos
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FacturacionService {

    private final FacturaRepository facturaRepository;
    private final CuentaRepository cuentaRepository;
    private final NotaCreditoRepository notaCreditoRepository;
    private final ProcesoMasivoRepository procesoMasivoRepository;

    private final FacturaMapper facturaMapper;
    private final NotaCreditoMapper notaCreditoMapper;
    private final ProcesoMasivoMapper procesoMasivoMapper;

    // Constantes para cálculos
    private static final BigDecimal IVA_21 = new BigDecimal("0.21");
    private static final Integer PUNTO_VENTA = 1; // Por defecto

    // ==========================================
    // HU-05: FACTURACIÓN INDIVIDUAL
    // ==========================================

    /**
     * Genera una factura individual para una cuenta específica
     *
     * @param idCuenta ID de la cuenta a facturar
     * @return DTO con la factura generada
     * @throws IllegalArgumentException si la cuenta no existe o no tiene consumos
     */
    /**
     * Genera una factura individual para una cuenta específica
     *
     * @param idCuenta ID de la cuenta a facturar
     * @return DTO con la factura generada
     * @throws IllegalArgumentException si la cuenta no existe o no puede facturar
     */
    @Transactional
    public FacturaResponseDTO generarFacturaIndividual(Long idCuenta) {
        log.info("Generando factura individual para cuenta ID: {}", idCuenta);

        // 1. Buscar la cuenta
        Cuenta cuenta = cuentaRepository.findById(idCuenta)
                .orElseThrow(() -> {
                    log.error("Cuenta no encontrada con ID: {}", idCuenta);
                    return new IllegalArgumentException("Cuenta no encontrada con ID: " + idCuenta);
                });

        // 2. Validar que la cuenta pueda facturar
        if (!cuenta.puedeFacturar()) {
            log.warn("Cuenta no puede facturar. Estado: {}, Activo: {}",
                    cuenta.getEstado(), cuenta.getActivo());
            throw new IllegalArgumentException(
                    String.format("La cuenta no puede facturar. Estado: %s", cuenta.getEstado()));
        }

        // 3. Validar que tenga servicio
        if (cuenta.getServicio() == null) {
            log.error("Cuenta sin servicio asignado ID: {}", idCuenta);
            throw new IllegalArgumentException("La cuenta no tiene un servicio asignado");
        }

        // 4. Crear la factura
        Factura factura = construirFactura(cuenta);

        // 5. Guardar
        Factura facturaGuardada = facturaRepository.save(factura);

        // 6. Actualizar estado de la cuenta
        cuenta.addFactura(facturaGuardada); // Esto actualiza estado a FACTURADA
        cuenta.resetearSaldo(); // Resetear saldo después de facturar
        cuentaRepository.save(cuenta);

        log.info("Factura generada exitosamente. ID: {}, Total: ${}",
                facturaGuardada.getId(), facturaGuardada.getTotal());

        return facturaMapper.toResponseDTO(facturaGuardada);
    }

    /**
     * Construye una factura para una cuenta
     */
    private Factura construirFactura(Cuenta cuenta) {
        Factura factura = new Factura();

        // Datos básicos
        factura.setNumeroFactura(generarNumeroFactura());
        factura.setTipoFactura(determinarTipoFactura(cuenta.getCliente()));
        factura.setPuntoVenta(PUNTO_VENTA);
        factura.setCliente(cuenta.getCliente());
        factura.setCuenta(cuenta);

        // Fechas
        factura.setFechaEmision(LocalDate.now());
        factura.setFechaVencimiento(LocalDate.now().plusDays(10)); // 10 días para pagar
        factura.setPeriodo(obtenerPeriodoActual());

        // Crear items
        List<ItemFactura> items = crearItemsParaCuenta(cuenta, factura);
        factura.setItems(items);

        // Calcular importes
        calcularImportes(factura);

        // Estado inicial
        factura.setEstado(EstadoFactura.PENDIENTE);
        factura.setSaldoPendiente(factura.getTotal());
        factura.setAnulada(false);

        return factura;
    }

    /**
     * Crea los items de la factura basándose en el servicio de la cuenta
     */
    private List<ItemFactura> crearItemsParaCuenta(Cuenta cuenta, Factura factura) {
        List<ItemFactura> items = new ArrayList<>();

        // Crear item usando el constructor con Servicio
        ItemFactura item = new ItemFactura(
                cuenta.getServicio(),
                1, // Cantidad: 1 mes de servicio
                obtenerPeriodoActual()
        );

        // Establecer relación con factura
        item.setFactura(factura);

        items.add(item);
        return items;
    }

    /**
     * Calcula subtotal, IVA y total de la factura
     */
    private void calcularImportes(Factura factura) {
        // Subtotal = suma de items
        BigDecimal subtotal = factura.getItems().stream()
                .map(ItemFactura::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // IVA 21%
        BigDecimal iva = subtotal.multiply(IVA_21).setScale(2, RoundingMode.HALF_UP);

        // Total
        BigDecimal total = subtotal.add(iva);

        factura.setSubtotal(subtotal);
        factura.setIva(iva);
        factura.setOtrosImpuestos(BigDecimal.ZERO);
        factura.setTotal(total);
    }

    // ==========================================
    // HU-07: FACTURACIÓN MASIVA
    // ==========================================

    /**
     * Ejecuta facturación masiva para un período
     *
     * @param periodo Período en formato MM/YYYY
     * @return DTO con estadísticas del proceso
     */
    /**
     * Ejecuta facturación masiva para un período
     *
     * @param periodo Período en formato MM/YYYY
     * @return DTO con estadísticas del proceso
     */
    @Transactional
    public ProcesoMasivoResponseDTO ejecutarFacturacionMasiva(String periodo) {
        log.info("Iniciando facturación masiva para período: {}", periodo);

        // 1. Crear y guardar el proceso
        ProcesoMasivo proceso = new ProcesoMasivo(periodo, "SISTEMA");
        proceso = procesoMasivoRepository.save(proceso);

        // 2. Marcar como en proceso
        proceso.iniciarProcesamiento();

        // 3. Buscar cuentas a facturar
        List<Cuenta> cuentas = cuentaRepository.findByEstado(EstadoCuenta.ACTIVA);
        proceso.setCantidadCuentasProcesadas(cuentas.size());

        log.info("Se encontraron {} cuentas activas para facturar", cuentas.size());

        // 4. Procesar cada cuenta
        List<Long> facturasIds = new ArrayList<>();

        for (Cuenta cuenta : cuentas) {
            try {
                Factura factura = construirFactura(cuenta);
                Factura facturaGuardada = facturaRepository.save(factura);

                // Asociar factura al proceso
                proceso.addFactura(facturaGuardada);
                facturasIds.add(facturaGuardada.getId());

                // Registrar éxito
                proceso.registrarFacturaGenerada(facturaGuardada.getTotal());

                // Actualizar cuenta
                cuenta.addFactura(facturaGuardada);
                cuenta.resetearSaldo();
                cuentaRepository.save(cuenta);

                log.debug("Factura generada para cuenta ID: {}", cuenta.getId());

            } catch (Exception e) {
                log.error("Error al facturar cuenta ID: {}", cuenta.getId(), e);
                proceso.registrarError();
            }
        }

        // 5. Guardar IDs de facturas generadas
        proceso.setFacturasGeneradas(facturasIds);

        // 6. Calcular estadísticas finales
        proceso.calcularPromedio();

        // 7. Finalizar proceso
        proceso.finalizar();

        // 8. Guardar proceso actualizado
        ProcesoMasivo procesoFinal = procesoMasivoRepository.save(proceso);

        log.info("Facturación masiva completada. Exitosas: {}, Errores: {}, Total: ${}",
                proceso.getCantidadFacturas(),
                proceso.getCantidadErrores(),
                proceso.getMontoTotal());

        return procesoMasivoMapper.toResponseDTO(procesoFinal);
    }

    // ==========================================
    // HU-11: ANULACIÓN DE FACTURAS
    // ==========================================

    /**
     * Anula una factura y genera nota de crédito
     *
     * @param idFactura ID de la factura a anular
     * @param motivo Motivo de la anulación
     * @return DTO con la nota de crédito generada
     * @throws IllegalArgumentException si la factura no existe o ya está anulada
     */
    @Transactional
    public NotaCreditoResponseDTO anularFactura(Long idFactura, String motivo) {
        log.info("Anulando factura ID: {} por motivo: {}", idFactura, motivo);

        // 1. Buscar factura
        Factura factura = facturaRepository.findById(idFactura)
                .orElseThrow(() -> {
                    log.error("Factura no encontrada con ID: {}", idFactura);
                    return new IllegalArgumentException("Factura no encontrada con ID: " + idFactura);
                });

        // 2. Validar que no esté ya anulada
        if (Boolean.TRUE.equals(factura.getAnulada())) {
            log.warn("Intento de anular factura ya anulada ID: {}", idFactura);
            throw new IllegalArgumentException("La factura ya se encuentra anulada");
        }

        // 3. Crear nota de crédito
        NotaCredito notaCredito = new NotaCredito();
        notaCredito.setNumeroNotaCredito(generarNumeroNotaCredito());
        notaCredito.setTipo(factura.getTipoFactura()); // Mismo tipo que la factura
        notaCredito.setPuntoVenta(factura.getPuntoVenta());
        notaCredito.setFactura(factura);
        notaCredito.setCliente(factura.getCliente());
        notaCredito.setFechaEmision(LocalDate.now());
        notaCredito.setMonto(factura.getTotal());
        notaCredito.setSubtotal(factura.getSubtotal());
        notaCredito.setIva(factura.getIva());
        notaCredito.setOtrosImpuestos(factura.getOtrosImpuestos());
        notaCredito.setMotivo(motivo);
        notaCredito.setEmitioPor("SISTEMA"); // TODO: Usuario actual

        NotaCredito notaCreditoGuardada = notaCreditoRepository.save(notaCredito);

        // 4. Actualizar factura
        factura.setAnulada(true);
        factura.setEstado(EstadoFactura.ANULADA);
        factura.setNotaCredito(notaCreditoGuardada);
        facturaRepository.save(factura);

        log.info("Factura anulada exitosamente. Nota de Crédito ID: {}", notaCreditoGuardada.getId());

        return notaCreditoMapper.toResponseDTO(notaCreditoGuardada);
    }

    // ==========================================
    // CONSULTAS
    // ==========================================

    /**
     * Obtiene una factura por ID
     */
    public FacturaResponseDTO obtenerFacturaPorId(Long id) {
        log.debug("Buscando factura por ID: {}", id);

        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Factura no encontrada con ID: {}", id);
                    return new IllegalArgumentException("Factura no encontrada con ID: " + id);
                });

        return facturaMapper.toResponseDTO(factura);
    }

    /**
     * Obtiene todas las facturas de un cliente
     */
    public List<FacturaResponseDTO> obtenerFacturasPorCliente(Long idCliente) {
        log.debug("Buscando facturas del cliente ID: {}", idCliente);

        List<Factura> facturas = facturaRepository.findByClienteId(idCliente);
        return facturaMapper.toResponseDTOList(facturas);
    }

    /**
     * Obtiene un proceso masivo por ID
     */
    public ProcesoMasivoResponseDTO obtenerProcesoMasivo(Long id) {
        log.debug("Buscando proceso masivo por ID: {}", id);

        ProcesoMasivo proceso = procesoMasivoRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Proceso masivo no encontrado con ID: {}", id);
                    return new IllegalArgumentException("Proceso masivo no encontrado con ID: " + id);
                });

        return procesoMasivoMapper.toResponseDTO(proceso);
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private String generarNumeroFactura() {
        // TODO: Implementar lógica de secuencia real
        long count = facturaRepository.count() + 1;
        return String.format("%d-%08d", LocalDate.now().getYear(), count);
    }

    private String generarNumeroNotaCredito() {
        // TODO: Implementar lógica de secuencia real
        long count = notaCreditoRepository.count() + 1;
        return String.format("%d-%08d", LocalDate.now().getYear(), count);
    }

    private String determinarTipoFactura(Cliente cliente) {
        // Simplificado: A para RI, B para otros
        if (cliente.getCondicionFiscal() != null) {
            return cliente.getCondicionFiscal().toString().contains("RESPONSABLE_INSCRIPTO")
                    ? "A"
                    : "B";
        }
        return "B";
    }

    private String obtenerPeriodoActual() {
        LocalDate now = LocalDate.now();
        return String.format("%02d/%d", now.getMonthValue(), now.getYear());
    }
}