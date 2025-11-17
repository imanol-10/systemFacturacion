package com.unam.facturacion.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unam.facturacion.modelo.Factura;

/**
 * Repositorio para la entidad Factura.
 * Nos permite guardar, buscar y eliminar facturas.
 */
@Repository
public interface FacturaRepository extends JpaRepository<Factura, Long> {
    
    // Con esto ya tenemos .save(), .findById(), etc.
}