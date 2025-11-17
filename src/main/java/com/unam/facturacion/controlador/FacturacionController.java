package com.unam.facturacion.controlador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unam.facturacion.modelo.Factura;
import com.unam.facturacion.servicio.FacturacionService;

/**
 * Tarea T-17: Implementar la "UI" (reemplazada por una API REST).
 * Este controlador expone la lógica de negocio a la web.
 */
@RestController // Le dice a Spring que esta clase es un Controlador API REST
@RequestMapping("/api/facturacion") // Todas las URLs de esta clase empezarán con /api/facturacion
public class FacturacionController {

    @Autowired // Inyectamos nuestro servicio de lógica de negocio
    private FacturacionService facturacionService;

    /**
     * Endpoint para T-14: Generar Factura Individual (HU-05).
     * * Escuchará en la URL: POST /api/facturacion/cuentas/{idCuenta}/generar
     * * @param idCuenta El ID de la cuenta a facturar (viene de la URL)
     * @return La Factura generada en formato JSON con un código 200 (OK).
     */
    @PostMapping("/cuentas/{idCuenta}/generar")
    public ResponseEntity<Factura> generarFacturaParaCuenta(@PathVariable Long idCuenta) {
        
        // 1. Llama al servicio que ya creamos (T-14)
        Factura facturaGenerada = facturacionService.generarFacturaIndividual(idCuenta);

        // 2. Devuelve la factura en formato JSON
        // ResponseEntity.ok() envía una respuesta HTTP 200 OK
        return ResponseEntity.ok(facturaGenerada);
    }

    // A medida que necesites más endpoints (como el ABM de Clientes de HU-01),
    // los agregarás aquí.
}
