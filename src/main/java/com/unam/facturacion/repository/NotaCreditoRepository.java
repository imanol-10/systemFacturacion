package com.unam.facturacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.unam.facturacion.domain.entity.NotaCredito;

@Repository
public interface NotaCreditoRepository extends JpaRepository<NotaCredito, Long> {
}