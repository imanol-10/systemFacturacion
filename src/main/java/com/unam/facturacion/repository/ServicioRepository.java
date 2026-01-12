package com.unam.facturacion.repository;

import com.unam.facturacion.domain.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para Servicio
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    Optional<Servicio> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    List<Servicio> findByActivoTrue();

    List<Servicio> findByActivoFalse();

    List<Servicio> findByCategoria(String categoria);

    List<Servicio> findByNombreContainingIgnoreCaseOrCategoriaContainingIgnoreCase(
            String nombre, String categoria);
}