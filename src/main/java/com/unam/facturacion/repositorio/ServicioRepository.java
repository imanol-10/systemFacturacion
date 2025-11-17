package com.unam.facturacion.repositorio;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unam.facturacion.modelo.Servicio;

/**
 * Tarea T-09: Implementar la lógica de ABM del Catálogo de Servicios.
 */
@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> { // <Servicio, Long>
    
    // Con esto ya tienes .save(), .findById(), .delete(), etc.
    // para tu catálogo de servicios.
}
