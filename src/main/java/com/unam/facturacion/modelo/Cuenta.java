package com.unam.facturacion.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore; // <-- ¡AÑADE ESTA!
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Tarea T-04: Modelar e implementar la clase Cuenta.
 * Es la entidad que se factura.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Un ID numérico autoincremental
    private Long idCuenta;

    private String alias; // "Alias de la cuenta" (erp.md)
    private String emailFacturacion; // "email de contacto" (erp.md)

    @Enumerated(EnumType.STRING)
    private EstadoCuenta estado; // Tu T-03

    /**
     * Tarea T-05: Establecer la relación 1-a-N entre Cliente y Cuenta.
     * Esta es la parte "Muchos" (Many) de la relación.
     * Muchas cuentas pueden pertenecer a UN cliente.
     */
    @ManyToOne // Anotación para la relación N-a-1
    @JoinColumn(name = "cuit_cliente") // El nombre de la columna FK en la DB
    @JsonIgnore
    private Cliente cliente;

    // NOTA: La relación con Servicio (T-10) la añadiremos
    // después de que creemos la clase Servicio.

    /**
     * Tarea T-10: Establecer la relación N-a-N entre Cuenta y Servicio.
     * Representa los "servicios contratados" (HU-04).
     */
    @ManyToMany
    @JoinTable(
        name = "cuenta_x_servicio", // Nombre de la tabla intermedia
        joinColumns = @JoinColumn(name = "id_cuenta"), // Columna de esta entidad
        inverseJoinColumns = @JoinColumn(name = "id_servicio") // Columna de la otra entidad
    )
    private List<Servicio> serviciosContratados;
}
