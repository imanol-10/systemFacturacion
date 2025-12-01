package com.unam.facturacion.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tarea T-31: Representa la anulación de una factura (HU-11).
 */
@Data
@NoArgsConstructor
@Entity
public class NotaCredito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idNotaCredito;

    private LocalDate fechaEmision;
    private BigDecimal monto;

    // Relación 1 a 1: Una Nota de Crédito anula UNA Factura.
    @OneToOne
    @JoinColumn(name = "id_factura")
    private Factura factura;

    public NotaCredito(Factura factura) {
        this.factura = factura;
        this.fechaEmision = LocalDate.now();
        this.monto = factura.getTotal(); // La NC es por el total de la factura
    }
}
