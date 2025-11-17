package com.unam.facturacion.modelo;

import java.math.BigDecimal; // Importante para manejar dinero

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Tarea T-08: Modelar e implementar la clase Servicio (Catálogo).
 * Representa un item del catálogo que la empresa ofrece (HU-03).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idServicio;

    private String nombre; // Ej: "Hosting Básico", "Soporte Premium"

    /**
     * Usamos BigDecimal para "precioUnitario" (erp.md) 
     * porque es la mejor práctica en Java para manejar dinero 
     * y evitar problemas de redondeo.
     */
    private BigDecimal precioUnitario;

    // NOTA: La T-10 (relación con Cuenta) la agregaremos en el Paso 11.

    @ManyToMany(mappedBy = "serviciosContratados")
    @JsonIgnore // Evita bucles infinitos al mostrar los datos en la API
    private List<Cuenta> cuentas;
}
