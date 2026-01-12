package com.unam.facturacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unam.facturacion.domain.ProcesoMasivo;

/**
 * Tarea T-21: Repositorio para guardar los logs de ejecuciones masivas.
 */
@Repository
public interface ProcesoMasivoRepository extends JpaRepository<ProcesoMasivo, Long> {
    // Aquí podríamos agregar métodos como:
    // List<ProcesoMasivo> findByPeriodoFacturado(String periodo);
}
