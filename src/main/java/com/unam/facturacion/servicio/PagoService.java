package com.unam.facturacion.servicio;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unam.facturacion.modelo.EstadoFactura;
import com.unam.facturacion.modelo.Factura;
import com.unam.facturacion.modelo.MedioPago;
import com.unam.facturacion.modelo.Pago;
import com.unam.facturacion.repositorio.FacturaRepository;
import com.unam.facturacion.repositorio.PagoRepository;

/**
 * Tarea T-28: Lógica de negocio para registrar pagos (HU-09 y HU-10).
 */
@Service
public class PagoService {

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private FacturaRepository facturaRepository;

    /**
     * Registra un pago para una factura específica.
     * Maneja la lógica de descuento de saldo y cambio de estado.
     */
    @Transactional // ¡Importante! Si falla al guardar el pago, no se descuenta el saldo.
    public Pago registrarPago(Long idFactura, BigDecimal monto, MedioPago medioPago) {
        
        // 1. Validar que la factura exista
        Factura factura = facturaRepository.findById(idFactura)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada"));

        // 2. Validar que la factura se pueda pagar
        if (factura.getEstado() == EstadoFactura.ANULADA) {
            throw new RuntimeException("No se puede pagar una factura ANULADA");
        }
        if (factura.getEstado() == EstadoFactura.PAGADA) {
            throw new RuntimeException("La factura ya está totalmente PAGADA");
        }

        // 3. Validar el monto (debe ser positivo)
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("El monto del pago debe ser mayor a 0");
        }

        // 4. Validar que no pague de más (Monto Pago <= Saldo Pendiente)
        // compareTo devuelve 1 si es mayor
        if (monto.compareTo(factura.getSaldoPendiente()) > 0) {
            throw new RuntimeException("El monto excede el saldo pendiente. Deuda actual: " + factura.getSaldoPendiente());
        }

        // --- 5. LÓGICA DE IMPUTACIÓN ---
        
        // Descontamos del saldo pendiente
        BigDecimal nuevoSaldo = factura.getSaldoPendiente().subtract(monto);
        factura.setSaldoPendiente(nuevoSaldo);

        // Si el saldo llega a 0 (o es muy cercano a 0), cambiamos estado a PAGADA
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) == 0) {
            factura.setEstado(EstadoFactura.PAGADA);
        } else {
            // Si sobra deuda, sigue PENDIENTE (Pago Parcial HU-10)
            factura.setEstado(EstadoFactura.PENDIENTE);
        }

        // Guardamos los cambios en la factura (saldo y estado)
        facturaRepository.save(factura);

        // --- 6. REGISTRO DEL PAGO ---
        
        // Creamos el objeto Pago
        Pago nuevoPago = new Pago(monto, medioPago, factura);
        
        // Guardamos el pago en el historial
        return pagoRepository.save(nuevoPago);
    }
}
