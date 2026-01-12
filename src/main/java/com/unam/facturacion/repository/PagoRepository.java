package com.unam.facturacion.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unam.facturacion.domain.entity.Factura;
import com.unam.facturacion.domain.entity.Pago;

/**
 * Tarea T-27: Repositorio para gestionar Pagos.
 */
@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    
    // Método útil para buscar todos los pagos de una factura específica
    List<Pago> findByFactura(Factura factura);
}
