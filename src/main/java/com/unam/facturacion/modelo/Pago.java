package com.unam.facturacion.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tarea T-26: Entidad que registra un pago imputado a una factura.
 */
@Data
@NoArgsConstructor
@Entity
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPago;

    private BigDecimal monto;
    private LocalDate fechaPago;

    @Enumerated(EnumType.STRING)
    private MedioPago medioPago; // Enum que creamos recién

    // Relación con la Factura que se está pagando
    @ManyToOne
    @JoinColumn(name = "id_factura")
    @JsonIgnore // ¡VITAL! Evita el bucle infinito JSON al consultar Facturas
    private Factura factura;

    // Constructor útil para la lógica de negocio
    public Pago(BigDecimal monto, MedioPago medioPago, Factura factura) {
        this.monto = monto;
        this.medioPago = medioPago;
        this.factura = factura;
        this.fechaPago = LocalDate.now();
    }
}