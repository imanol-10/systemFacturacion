package com.unam.facturacion.servicio;

import com.unam.facturacion.modelo.EstadoCuenta;
import com.unam.facturacion.modelo.EstadoFactura; // Nuevo
import com.unam.facturacion.modelo.NotaCredito; // Nuevo
import com.unam.facturacion.modelo.ProcesoMasivo;
import com.unam.facturacion.repositorio.ProcesoMasivoRepository;
import com.unam.facturacion.repositorio.NotaCreditoRepository; // Nuevo

import java.time.LocalDateTime;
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
 * Tarea T-14, T-15, T-16, T-22, T-32: Lógica de negocio para la facturación.
 * Esta clase @Service orquesta las operaciones.
 */
@Service
public class FacturacionService {

    @Autowired
    private CuentaRepository cuentaRepository;
    
    @Autowired
    private FacturaRepository facturaRepository;

    @Autowired
    private ProcesoMasivoRepository procesoMasivoRepository;

    // --- NUEVO T-32: Repositorio para guardar Notas de Crédito ---
    @Autowired
    private NotaCreditoRepository notaCreditoRepository;

    /**
     * T-14: Implementa la lógica de HU-05.
     * Genera una factura para una cuenta específica.
     */
    @Transactional
    public Factura generarFacturaIndividual(Long idCuenta) {
        
        Cuenta cuenta = cuentaRepository.findById(idCuenta)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

        List<Servicio> serviciosContratados = cuenta.getServiciosContratados();
        if (serviciosContratados.isEmpty()) {
            throw new RuntimeException("La cuenta no tiene servicios para facturar");
        }

        List<ItemFactura> items = new ArrayList<>();
        for (Servicio s : serviciosContratados) {
            items.add(new ItemFactura(s.getNombre(), s.getPrecioUnitario()));
        }

        Factura nuevaFactura = new Factura(cuenta.getCliente(), items);
        
        nuevaFactura.calcularTotales(); 
        
        long totalFacturas = facturaRepository.count();
        nuevaFactura.setNumeroFactura(String.format("0001-%08d", totalFacturas + 1));

        return facturaRepository.save(nuevaFactura);
    }

    /**
     * T-22: Facturación Masiva (HU-07).
     */
    @Transactional
    public ProcesoMasivo ejecutarFacturacionMasiva(String periodo) {
        
        ProcesoMasivo proceso = new ProcesoMasivo(periodo);
        proceso = procesoMasivoRepository.save(proceso); 

        List<Cuenta> cuentasActivas = cuentaRepository.findByEstado(EstadoCuenta.ACTIVA);

        int cantidadFacturas = 0;
        BigDecimal totalFacturado = BigDecimal.ZERO;

        for (Cuenta cuenta : cuentasActivas) {
            
            if (cuenta.getServiciosContratados() == null || cuenta.getServiciosContratados().isEmpty()) {
                continue; 
            }

            try {
                List<ItemFactura> items = new ArrayList<>();
                for (Servicio s : cuenta.getServiciosContratados()) {
                    items.add(new ItemFactura(s.getNombre(), s.getPrecioUnitario()));
                }

                Factura nuevaFactura = new Factura(cuenta.getCliente(), items);
                nuevaFactura.setProcesoMasivo(proceso);
                nuevaFactura.calcularTotales();
                
                long numero = facturaRepository.count() + 1;
                nuevaFactura.setNumeroFactura(String.format("0001-%08d", numero));

                facturaRepository.save(nuevaFactura);

                cantidadFacturas++;
                totalFacturado = totalFacturado.add(nuevaFactura.getTotal());

            } catch (Exception e) {
                System.err.println("Error facturando cuenta ID " + cuenta.getIdCuenta() + ": " + e.getMessage());
            }
        }

        proceso.setCantidadFacturasGeneradas(cantidadFacturas);
        proceso.setMontoTotalFacturado(totalFacturado);
        proceso.setObservaciones("Finalizado correctamente. Total procesado: " + cuentasActivas.size());
        
        return procesoMasivoRepository.save(proceso);
    }

    /**
     * Tarea T-32: Lógica para anular una factura (HU-11).
     * Genera una Nota de Crédito y actualiza el estado de la factura.
     */
    @Transactional
    public NotaCredito anularFactura(Long idFactura) {
        // 1. Buscar Factura
        Factura factura = facturaRepository.findById(idFactura)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada"));

        // 2. Validar Estado
        if (factura.getEstado() == EstadoFactura.ANULADA) {
            throw new RuntimeException("La factura ya está ANULADA");
        }

        // 3. Cambiar Estado de la Factura
        factura.setEstado(EstadoFactura.ANULADA);
        factura.setSaldoPendiente(BigDecimal.ZERO); // Al anular, se cancela la deuda

        facturaRepository.save(factura);

        // 4. Generar Nota de Crédito (Copia del monto total)
        NotaCredito nc = new NotaCredito(factura);
        return notaCreditoRepository.save(nc);
    }

}
