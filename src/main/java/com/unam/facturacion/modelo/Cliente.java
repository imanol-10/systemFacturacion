package com.unam.facturacion.modelo;

import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Tarea T-02: Modelar e implementar la clase Cliente.
 * Esta clase es una "Entidad" JPA, lo que significa que Spring la 
 * usará para crear una tabla en la base de datos.
 */

// --- Anotaciones de Lombok ---
@Data // Genera automáticamente getters, setters, toString(), etc. (¡Magia!)
@NoArgsConstructor // Genera un constructor vacío (requerido por JPA)
@AllArgsConstructor // Genera un constructor con todos los argumentos

// --- Anotaciones de JPA (Spring Data) ---
@Entity // Le dice a Spring que esta clase es una tabla de la DB
public class Cliente {

    /**
     * T-01 (HU-01): CUIT.
     * Usamos el CUIT como Clave Primaria (@Id) porque es único 
     * para cada cliente.
     */
    @Id
    private String cuit;

    /**
     * T-01 (HU-01): Razón Social.
     */
    private String razonSocial;

    /**
     * T-01 (HU-01): Condición Fiscal.
     * Usamos el Enum que creamos antes.
     */
    @Enumerated(EnumType.STRING) // Le dice a Spring que guarde el *texto* // del Enum (ej. "MONOTRIBUTISTA") y no un número.
    private CondicionFiscal condicionFiscal;

    // NOTA: La relación con Cuenta (T-05) la añadiremos
    // después de que creemos la clase Cuenta.

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)
    private List<Cuenta> cuentas;
}
