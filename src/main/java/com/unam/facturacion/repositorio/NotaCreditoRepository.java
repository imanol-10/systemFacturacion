package com.unam.facturacion.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.unam.facturacion.modelo.NotaCredito;

@Repository
public interface NotaCreditoRepository extends JpaRepository<NotaCredito, Long> {
}