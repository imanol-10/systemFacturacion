package com.unam.facturacion.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa una Nota de Crédito
 *
 * RESPONSABILIDADES:
 * - Documento fiscal que anula total o parcialmente una factura
 * - Genera un crédito a favor del cliente
 * - Mantiene histórico de anulaciones
 *
 * CASOS DE USO:
 * - Anulación completa de factura (HU-11)
 * - Devolución de servicios
 * - Corrección de errores de facturación
 * - Descuentos posteriores
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Entity
@Table(name = "notas_credito",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_nota_credito_numero", columnNames = "numero_nota_credito")
        },
        indexes = {
                @Index(name = "idx_nota_credito_factura", columnList = "factura_id"),
                @Index(name = "idx_nota_credito_cliente", columnList = "cliente_id"),
                @Index(name = "idx_nota_credito_fecha", columnList = "fecha_emision")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotaCredito {

    // ==========================================
    // CLAVE PRIMARIA
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==========================================
    // IDENTIFICACIÓN
    // ==========================================

    /**
     * Número único de nota de crédito
     * Formato: YYYY-NNNNNNNN
     * Ej: "2025-00000123"
     */
    @Column(name = "numero_nota_credito", nullable = false, unique = true, length = 20)
    private String numeroNotaCredito;

    /**
     * Tipo de nota de crédito (debe coincidir con el tipo de la factura)
     * Valores: "A", "B", "C"
     */
    @Column(nullable = false, length = 2)
    private String tipo;

    /**
     * Punto de venta (debe coincidir con la factura)
     */
    @Column(name = "punto_venta", nullable = false)
    private Integer puntoVenta;

    // ==========================================
    // RELACIONES
    // ==========================================

    /**
     * Factura que se está anulando/acreditando
     *
     * Relación bidireccional 1:1
     * - En Factura: @OneToOne(mappedBy = "notaCredito")
     * - Aquí: @OneToOne con JoinColumn
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factura_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_nota_credito_factura"))
    private Factura factura;

    /**
     * Cliente destinatario
     *
     * NOTA: Aunque podríamos obtenerlo desde factura.getCliente(),
     * lo denormalizamos para:
     * - Consultas más rápidas
     * - Histórico inmutable
     * - Independencia si cambia la estructura
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_nota_credito_cliente"))
    private Cliente cliente;

    // ==========================================
    // FECHAS
    // ==========================================

    /**
     * Fecha de emisión de la nota de crédito
     */
    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    // ==========================================
    // IMPORTES
    // ==========================================

    /**
     * Monto total acreditado (positivo)
     * En caso de anulación completa, es igual al total de la factura
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    /**
     * Subtotal sin impuestos
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal subtotal;

    /**
     * IVA acreditado
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal iva;

    /**
     * Otros impuestos acreditados
     */
    @Column(name = "otros_impuestos", precision = 10, scale = 2)
    private BigDecimal otrosImpuestos;

    // ==========================================
    // MOTIVO Y OBSERVACIONES
    // ==========================================

    /**
     * Motivo de la emisión de la nota de crédito
     *
     * Ejemplos:
     * - "Anulación por error en facturación"
     * - "Devolución de servicio no prestado"
     * - "Ajuste por descuento acordado"
     */
    @Column(nullable = false, length = 500)
    private String motivo;

    /**
     * Observaciones adicionales
     */
    @Column(length = 500)
    private String observaciones;

    // ==========================================
    // AUDITORÍA
    // ==========================================

    /**
     * Usuario o sistema que emitió la nota de crédito
     */
    @Column(name = "emitio_por", length = 100)
    private String emitioPor;

    /**
     * Fecha de creación del registro
     */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    // ==========================================
    // LIFECYCLE CALLBACKS
    // ==========================================

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (fechaEmision == null) {
            fechaEmision = LocalDate.now();
        }
        if (emitioPor == null) {
            emitioPor = "SISTEMA";
        }
    }

    // ==========================================
    // CONSTRUCTOR PERSONALIZADO
    // ==========================================

    /**
     * Constructor de conveniencia para anular una factura completa
     *
     * @param factura Factura a anular
     * @param motivo Motivo de la anulación
     */
    public NotaCredito(Factura factura, String motivo) {
        this.factura = factura;
        this.cliente = factura.getCliente();
        this.fechaEmision = LocalDate.now();

        // Copiar datos de la factura
        this.tipo = factura.getTipoFactura();
        this.puntoVenta = factura.getPuntoVenta();

        // Importes (anulación completa)
        this.monto = factura.getTotal();
        this.subtotal = factura.getSubtotal();
        this.iva = factura.getIva();
        this.otrosImpuestos = factura.getOtrosImpuestos();

        this.motivo = motivo;
        this.emitioPor = "SISTEMA";
    }

    // ==========================================
    // MÉTODOS DE NEGOCIO
    // ==========================================

    /**
     * Verifica si es una anulación completa
     *
     * @return true si el monto es igual al total de la factura
     */
    public boolean esAnulacionCompleta() {
        return factura != null && monto != null &&
                monto.compareTo(factura.getTotal()) == 0;
    }

    /**
     * Obtiene el número completo con formato
     * Ej: "0001-00000123"
     */
    public String getNumeroCompleto() {
        if (puntoVenta != null && numeroNotaCredito != null) {
            return String.format("%04d-%s", puntoVenta, numeroNotaCredito);
        }
        return numeroNotaCredito;
    }
}