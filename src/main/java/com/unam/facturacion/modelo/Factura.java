package com.unam.facturacion.modelo;

import java.math.BigDecimal;
import java.time.LocalDate; // Para las fechas
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.JoinColumn;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tarea T-12: Modelar e implementar la clase Factura.
 * Es el comprobante que se genera (HU-05).
 */
@Data
@NoArgsConstructor
@Entity
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFactura;

    private String numeroFactura; // Ej. "0001-00001234"
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;

    // Relación con el Cliente al que se le factura
    @ManyToOne
    @JoinColumn(name = "cuit_cliente")
    private Cliente cliente;

    // Campos para los totales (T-15)
    private BigDecimal subtotal;
    private BigDecimal montoIva;
    private BigDecimal total;

    /**
     * Tarea T-13: Establecer la relación 1-a-N entre Factura e ItemFactura.
     * Esta es la parte "Uno" (One).
     * Una Factura tiene MUCHOS Items.
     */
    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL)
    private List<ItemFactura> items;

    // Constructor útil para T-14
    public Factura(Cliente cliente, List<ItemFactura> items) {
        this.cliente = cliente;
        this.items = items;
        this.fechaEmision = LocalDate.now();
        this.fechaVencimiento = LocalDate.now().plusDays(15); // Vencimiento a 15 días
        
        // Asignamos la factura a cada item
        for (ItemFactura item : items) {
            item.setFactura(this);
        }
    }

    /**
     * Tarea T-15: Método para calcular totales (HU-06).
     * Lo llamaremos desde nuestro Servicio.
     */
    public void calcularTotales() {
        // Lógica de cálculo (T-15 y T-16)
        // Por ahora, un cálculo simple. Luego ajustamos por IVA (T-16).
        
        BigDecimal subtotalCalc = BigDecimal.ZERO;
        for (ItemFactura item : this.items) {
            subtotalCalc = subtotalCalc.add(item.getPrecioUnitario());
        }

        // T-16: Calcular IVA basado en CondicionFiscal del Cliente
        BigDecimal ivaCalc = BigDecimal.ZERO;
        if (this.cliente.getCondicionFiscal() == CondicionFiscal.RESPONSABLE_INSCRIPTO) {
            // Asumimos 21% de IVA
            ivaCalc = subtotalCalc.multiply(new BigDecimal("0.21"));
        }
        // Si es Monotributista o Cons. Final, el IVA va incluido o es 0.
        // (Esto es una simplificación, tu lógica de T-16 puede ser más compleja)

        this.subtotal = subtotalCalc;
        this.montoIva = ivaCalc;
        this.total = this.subtotal.add(this.montoIva);
    }
}
