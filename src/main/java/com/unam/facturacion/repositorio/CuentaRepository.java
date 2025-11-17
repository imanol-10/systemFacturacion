package com.unam.facturacion.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unam.facturacion.modelo.Cuenta;

/**
 * Tarea T-07: Lógica para crear y asociar Cuentas.
 * El JpaRepository nos da el .save(), .findById(), etc.
 */
@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, Long> { // <Clase, Tipo de ID>

    // Spring Data JPA es tan potente que si necesitas
    // buscar cuentas por cliente, puedes definirlo así:
    // List<Cuenta> findByCliente(Cliente cliente);
}
