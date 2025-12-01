package com.unam.facturacion.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unam.facturacion.modelo.ProcesoMasivo;

/**
 * Tarea T-21: Repositorio para guardar los logs de ejecuciones masivas.
 */
@Repository
public interface ProcesoMasivoRepository extends JpaRepository<ProcesoMasivo, Long> {
    // Aquí podríamos agregar métodos como:
    // List<ProcesoMasivo> findByPeriodoFacturado(String periodo);
}
