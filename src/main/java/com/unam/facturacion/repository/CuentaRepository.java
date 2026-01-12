package com.unam.facturacion.repository;

import com.unam.facturacion.domain.entity.Cuenta;
import com.unam.facturacion.domain.enums.EstadoCuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para Cuenta
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    List<Cuenta> findByClienteId(Long clienteId);

    List<Cuenta> findByEstado(EstadoCuenta estado);

    List<Cuenta> findByActivoTrue();

    List<Cuenta> findByActivoFalse();

    List<Cuenta> findByServicioId(Long servicioId);

    List<Cuenta> findByClienteIdAndEstado(Long clienteId, EstadoCuenta estado);
}