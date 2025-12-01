package com.unam.facturacion.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFactura;

    private String numeroFactura;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;

    @ManyToOne
    @JoinColumn(name = "cuit_cliente")
    private Cliente cliente;

    // --- MONTOS ---
    private BigDecimal subtotal;
    private BigDecimal montoIva;
    private BigDecimal total;

    // --- NUEVO T-25: CONTROL DE PAGOS ---
    @Enumerated(EnumType.STRING)
    private EstadoFactura estado; // PENDIENTE, PAGADA, ANULADA

    private BigDecimal saldoPendiente; // Cuánto falta pagar (Inicialmente igual al total)
    // ------------------------------------

    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL)
    private List<ItemFactura> items;

    @ManyToOne
    @JoinColumn(name = "id_proceso_masivo")
    private ProcesoMasivo procesoMasivo; 

    /**
     * Tarea T-26: Relación inversa.
     * Una factura puede tener múltiples pagos parciales.
     */
    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL)
    private List<Pago> pagos;

    public Factura(Cliente cliente, List<ItemFactura> items) {
        this.cliente = cliente;
        this.items = items;
        this.fechaEmision = LocalDate.now();
        this.fechaVencimiento = LocalDate.now().plusDays(15);
        
        // Estado inicial por defecto
        this.estado = EstadoFactura.PENDIENTE;
        
        for (ItemFactura item : items) {
            item.setFactura(this);
        }
    }

    public void calcularTotales() {
        BigDecimal subtotalCalc = BigDecimal.ZERO;
        if (this.items != null) {
            for (ItemFactura item : this.items) {
                subtotalCalc = subtotalCalc.add(item.getPrecioUnitario());
            }
        }

        BigDecimal ivaCalc = BigDecimal.ZERO;
        if (this.cliente != null && this.cliente.getCondicionFiscal() == CondicionFiscal.RESPONSABLE_INSCRIPTO) {
            ivaCalc = subtotalCalc.multiply(new BigDecimal("0.21"));
        }

        this.subtotal = subtotalCalc;
        this.montoIva = ivaCalc;
        this.total = this.subtotal.add(this.montoIva);
        
        // T-25: Al calcular el total inicial, el saldo pendiente es TODO el total
        this.saldoPendiente = this.total;

    }
}
