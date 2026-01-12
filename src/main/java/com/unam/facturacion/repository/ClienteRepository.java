package com.unam.facturacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unam.facturacion.domain.entity.Cliente;

/**
 * Tarea T-06: Implementar el ABM de Clientes.
 * * En Spring Data JPA, esto se logra creando una interfaz de Repositorio.
 * No necesitamos implementar los métodos, Spring lo hace por nosotros.
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, String> {
    
    // ¡Y ya está!
    // No necesitamos escribir nada más.
}
