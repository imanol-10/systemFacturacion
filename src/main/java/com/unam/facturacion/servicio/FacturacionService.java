package com.unam.facturacion.servicio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unam.facturacion.modelo.Cuenta;
import com.unam.facturacion.modelo.Factura;
import com.unam.facturacion.modelo.ItemFactura;
import com.unam.facturacion.modelo.Servicio;
import com.unam.facturacion.repositorio.CuentaRepository;
import com.unam.facturacion.repositorio.FacturaRepository;

/**
 * Tarea T-14, T-15, T-16: Lógica de negocio para la facturación.
 * Esta clase @Service orquesta las operaciones.
 */
@Service
public class FacturacionService {

    // Spring "inyectará" automáticamente las instancias de los repositorios
    @Autowired
    private CuentaRepository cuentaRepository;
    
    @Autowired
    private FacturaRepository facturaRepository;

    /**
     * T-14: Implementa la lógica de HU-05.
     * Genera una factura para una cuenta específica.
     */
    @Transactional // Asegura que toda la operación sea atómica (o todo o nada)
    public Factura generarFacturaIndividual(Long idCuenta) {
        
        // 1. Buscar la cuenta (HU-02)
        // Usamos .orElseThrow() para manejar el caso de que la cuenta no exista
        Cuenta cuenta = cuentaRepository.findById(idCuenta)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

        // 2. Revisar servicios contratados (HU-04)
        List<Servicio> serviciosContratados = cuenta.getServiciosContratados();
        if (serviciosContratados.isEmpty()) {
            throw new RuntimeException("La cuenta no tiene servicios para facturar");
        }

        // 3. Crear Items de Factura (HU-05)
        List<ItemFactura> items = new ArrayList<>();
        for (Servicio s : serviciosContratados) {
            // Se crea una copia del precio al momento de facturar
            items.add(new ItemFactura(s.getNombre(), s.getPrecioUnitario()));
        }

        // 4. Crear la Factura
        Factura nuevaFactura = new Factura(cuenta.getCliente(), items);
        
        // 5. Calcular totales (T-15 y T-16)
        // ¡Llamamos al método que ya creamos en la entidad Factura!
        nuevaFactura.calcularTotales(); 
        
        // 6. Asignar un número (lógica simple, se puede mejorar)
        // Esto es solo un ejemplo, idealmente vendría de un talonario
        long totalFacturas = facturaRepository.count();
        nuevaFactura.setNumeroFactura(String.format("0001-%08d", totalFacturas + 1));

        // 7. Guardar la factura en la DB
        // Gracias al @Transactional y CascadeType.ALL, al guardar la factura,
        // JPA también guardará automáticamente todos los 'ItemFactura'.
        return facturaRepository.save(nuevaFactura);
    }
}
