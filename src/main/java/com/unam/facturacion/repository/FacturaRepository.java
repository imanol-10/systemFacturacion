package com.unam.facturacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unam.facturacion.domain.entity.Factura;

import java.util.List;

/**
 * Repositorio para la entidad Factura.
 * Nos permite guardar, buscar y eliminar facturas.
 */
@Repository
public interface FacturaRepository extends JpaRepository<Factura, Long> {
    List<Factura> findByClienteId(Long idCliente);

    // Con esto ya tenemos .save(), .findById(), etc.
}