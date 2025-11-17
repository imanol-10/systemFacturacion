package com.unam.facturacion.modelo;


import java.math.BigDecimal;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore; // Importante

/**
 * Tarea T-11: Modelar e implementar la clase ItemFactura.
 * Representa una línea de detalle en la factura (HU-05).
 */
@Data
@NoArgsConstructor
@Entity
public class ItemFactura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idItem;

    private String descripcion; // Ej. "Hosting Básico"
    private BigDecimal precioUnitario; // Precio en el momento de facturar

    // Constructor útil que usaremos luego
    public ItemFactura(String descripcion, BigDecimal precioUnitario) {
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
    }

    /**
     * Tarea T-13: Establecer la relación 1-a-N entre Factura e ItemFactura.
     * Esta es la parte "Muchos" (Many).
     * Muchos items pertenecen a UNA Factura.
     */
    @ManyToOne
    @JoinColumn(name = "id_factura")
    @JsonIgnore // Evita bucles infinitos al mostrar la Factura
    private Factura factura;
}