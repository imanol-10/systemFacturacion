package com.unam.facturacion.repositorio;

import java.util.List; // Necesario para devolver una lista
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unam.facturacion.modelo.Cuenta;
import com.unam.facturacion.modelo.EstadoCuenta; // Importamos el Enum

/**
 * Tarea T-07: Lógica para crear y asociar Cuentas.
 * El JpaRepository nos da el .save(), .findById(), etc.
 */
@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, Long> { 

    // Spring Data JPA es tan potente que si necesitas
    // buscar cuentas por cliente, puedes definirlo así:
    // List<Cuenta> findByCliente(Cliente cliente);

    /**
     * Tarea T-22 (Soporte): Buscar cuentas por su estado.
     * Esto es vital para la Facturación Masiva (HU-07), ya que solo
     * queremos facturar a las cuentas que estén 'ACTIVA'.
     */
    List<Cuenta> findByEstado(EstadoCuenta estado);
}
