package com.unam.facturacion.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unam.facturacion.domain.enums.MedioPago;
import com.unam.facturacion.domain.entity.Pago;
import com.unam.facturacion.service.PagoService;

/**
 * Tarea T-29: API REST para registrar pagos.
 */
@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    @Autowired
    private PagoService pagoService;

    /**
     * Endpoint para realizar un pago (Total o Parcial).
     * URL: POST /api/pagos
     * Body JSON esperado:
     * {
     * "idFactura": 1,
     * "monto": 500.00,
     * "medioPago": "EFECTIVO"
     * }
     */
    @PostMapping
    public ResponseEntity<?> crearPago(@RequestBody DatosPagoDTO datosPago) {
        try {
            // Llamamos al servicio con los datos que vinieron en el JSON
            Pago nuevoPago = pagoService.registrarPago(
                datosPago.idFactura, 
                datosPago.monto, 
                datosPago.medioPago
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPago);

        } catch (RuntimeException e) {
            // Si el servicio lanza error (ej. monto negativo, saldo insuficiente)
            // devolvemos un error 400 (Bad Request) con el mensaje.
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // --- CLASE AUXILIAR (DTO) ---
    // Usamos esto solo para capturar los datos del JSON entrante
    static class DatosPagoDTO {
        public Long idFactura;
        public BigDecimal monto;
        public MedioPago medioPago;
    }
}
