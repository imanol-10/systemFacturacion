package com.unam.facturacion.domain.entity;

import com.unam.facturacion.domain.CondicionFiscal;
import com.unam.facturacion.domain.ProcesoMasivo;
import com.unam.facturacion.domain.enums.EstadoFactura;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que representa una Factura
 *
 * RESPONSABILIDADES:
 * - Documento fiscal de venta de servicios
 * - Relaciona cliente con servicios facturados
 * - Controla estado de pagos
 * - Mantiene histórico de transacciones
 *
 * RELACIONES:
 * - ManyToOne con Cliente
 * - ManyToOne con Cuenta (opcional, para facturación por cuenta)
 * - OneToMany con ItemFactura (los renglones de la factura)
 * - OneToMany con Pago (pagos recibidos para esta factura)
 * - OneToOne con NotaCredito (si fue anulada)
 * - ManyToOne con ProcesoMasivo (si fue generada en lote)
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Entity
@Table(name = "facturas",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_factura_numero", columnNames = "numero_factura")
        },
        indexes = {
                @Index(name = "idx_factura_cliente", columnList = "cliente_id"),
                @Index(name = "idx_factura_estado", columnList = "estado"),
                @Index(name = "idx_factura_fecha_emision", columnList = "fecha_emision"),
                @Index(name = "idx_factura_fecha_vencimiento", columnList = "fecha_vencimiento"),
                @Index(name = "idx_factura_periodo", columnList = "periodo")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Factura {

    // ==========================================
    // CLAVE PRIMARIA
    // ==========================================

    /**
     * ID técnico autogenerado
     *
     * NOTA: Usamos "id" (no "idFactura") por convención de Spring Data
     * y consistencia con el resto del sistema
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==========================================
    // IDENTIFICACIÓN DE LA FACTURA
    // ==========================================

    /**
     * Número único de factura
     * Formato: YYYY-NNNNNNNN
     * Ej: "2025-00001234"
     *
     * IMPORTANTE: Debe ser único en el sistema
     */
    @Column(name = "numero_factura", nullable = false, unique = true, length = 20)
    private String numeroFactura;

    /**
     * Tipo de factura según condición fiscal
     * Valores: "A", "B", "C", "E", etc.
     *
     * - A: Para Responsables Inscriptos (discrimina IVA)
     * - B: Para consumidores finales, monotributistas (IVA incluido)
     * - C: Exportación
     * - E: Factura electrónica
     */
    @Column(name = "tipo_factura", nullable = false, length = 2)
    private String tipoFactura;

    /**
     * Punto de venta
     * Identifica la sucursal o terminal que emitió la factura
     * Ej: 1, 2, 3, etc.
     */
    @Column(name = "punto_venta", nullable = false)
    private Integer puntoVenta;

    // ==========================================
    // FECHAS
    // ==========================================

    /**
     * Fecha de emisión de la factura
     */
    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    /**
     * Fecha límite de pago
     * Típicamente 10-15 días después de la emisión
     */
    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    /**
     * Período facturado (para servicios recurrentes)
     * Formato: "MM/YYYY"
     * Ej: "11/2025"
     */
    @Column(name = "periodo", length = 7)
    private String periodo;

    // ==========================================
    // RELACIONES
    // ==========================================

    /**
     * Cliente al que se emite la factura
     *
     * IMPORTANTE: Ahora usa cliente_id (Long) como FK,
     * ya no CUIT porque Cliente usa ID técnico como PK
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_factura_cliente"))
    private Cliente cliente;

    /**
     * Cuenta asociada (opcional)
     * Para facturas generadas desde una cuenta específica
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_id",
            foreignKey = @ForeignKey(name = "fk_factura_cuenta"))
    private Cuenta cuenta;

    /**
     * Items/renglones de la factura
     *
     * CASCADE: ALL porque los items no existen sin la factura
     * ORPHAN REMOVAL: Si sacamos un item de la lista, se borra de la BD
     */
    @OneToMany(mappedBy = "factura",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<ItemFactura> items = new ArrayList<>();

    /**
     * Pagos realizados para esta factura
     *
     * CASCADE: Solo PERSIST y MERGE (NO REMOVE para no perder histórico)
     */
    @OneToMany(mappedBy = "factura",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY)
    private List<Pago> pagos = new ArrayList<>();

    /**
     * Proceso masivo que generó esta factura (si aplica)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proceso_masivo_id",
            foreignKey = @ForeignKey(name = "fk_factura_proceso_masivo"))
    private ProcesoMasivo procesoMasivo;

    /**
     * Nota de crédito asociada (si la factura fue anulada)
     */
    @OneToOne(mappedBy = "factura", fetch = FetchType.LAZY)
    private NotaCredito notaCredito;

    // ==========================================
    // IMPORTES
    // ==========================================

    /**
     * Subtotal (suma de items sin impuestos)
     *
     * precision=10 -> hasta 99.999.999,99
     * scale=2 -> 2 decimales
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    /**
     * IVA calculado (21%, 10.5%, según corresponda)
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal iva = BigDecimal.ZERO;

    /**
     * Otros impuestos (percepciones, retenciones, etc.)
     */
    @Column(name = "otros_impuestos", precision = 10, scale = 2)
    private BigDecimal otrosImpuestos = BigDecimal.ZERO;

    /**
     * Total de la factura (subtotal + iva + otros impuestos)
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    // ==========================================
    // CONTROL DE PAGOS
    // ==========================================

    /**
     * Estado actual de la factura
     * PENDIENTE, PAGADA, PARCIALMENTE_PAGADA, VENCIDA, ANULADA
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoFactura estado = EstadoFactura.PENDIENTE;

    /**
     * Saldo pendiente de pago
     * Inicialmente igual al total, se reduce con cada pago
     */
    @Column(name = "saldo_pendiente", nullable = false, precision = 10, scale = 2)
    private BigDecimal saldoPendiente = BigDecimal.ZERO;

    /**
     * Flag de factura anulada
     * Si es true, existe una NotaCredito asociada
     */
    @Column(nullable = false)
    private Boolean anulada = false;

    // ==========================================
    // OBSERVACIONES
    // ==========================================

    @Column(length = 500)
    private String observaciones;

    // ==========================================
    // AUDITORÍA
    // ==========================================

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // ==========================================
    // LIFECYCLE CALLBACKS
    // ==========================================

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (estado == null) {
            estado = EstadoFactura.PENDIENTE;
        }
        if (anulada == null) {
            anulada = false;
        }
        if (fechaEmision == null) {
            fechaEmision = LocalDate.now();
        }
        if (fechaVencimiento == null) {
            fechaVencimiento = LocalDate.now().plusDays(10);
        }
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    // ==========================================
    // CONSTRUCTOR PERSONALIZADO
    // ==========================================

    /**
     * Constructor de conveniencia para crear una factura
     *
     * @param cliente Cliente destinatario
     * @param items Lista de items a facturar
     */
    public Factura(Cliente cliente, List<ItemFactura> items) {
        this.cliente = cliente;
        this.items = items != null ? items : new ArrayList<>();
        this.fechaEmision = LocalDate.now();
        this.fechaVencimiento = LocalDate.now().plusDays(15);
        this.estado = EstadoFactura.PENDIENTE;
        this.anulada = false;

        // Establecer relación bidireccional
        for (ItemFactura item : this.items) {
            item.setFactura(this);
        }
    }

    // ==========================================
    // MÉTODOS DE NEGOCIO
    // ==========================================

    /**
     * Calcula todos los importes de la factura
     *
     * IMPORTANTE: Este método debe llamarse ANTES de guardar la factura
     * o cada vez que se modifiquen los items
     */
    public void calcularTotales() {
        // 1. Calcular subtotal sumando los subtotales de cada item
        BigDecimal subtotalCalc = BigDecimal.ZERO;
        if (this.items != null) {
            for (ItemFactura item : this.items) {
                if (item.getSubtotal() != null) {
                    subtotalCalc = subtotalCalc.add(item.getSubtotal());
                }
            }
        }

        // 2. Calcular IVA según condición fiscal del cliente
        BigDecimal ivaCalc = BigDecimal.ZERO;
        if (this.cliente != null && this.cliente.getCondicionFiscal() != null) {
            // Solo discriminamos IVA para Responsables Inscriptos (Factura tipo A)
            if (CondicionFiscal.RESPONSABLE_INSCRIPTO.equals(this.cliente.getCondicionFiscal())) {
                ivaCalc = subtotalCalc.multiply(new BigDecimal("0.21"))
                        .setScale(2, RoundingMode.HALF_UP);
            }
        }

        // 3. Otros impuestos (si los hubiera)
        BigDecimal otrosImpuestosCalc = this.otrosImpuestos != null
                ? this.otrosImpuestos
                : BigDecimal.ZERO;

        // 4. Calcular total
        BigDecimal totalCalc = subtotalCalc.add(ivaCalc).add(otrosImpuestosCalc);

        // 5. Asignar valores
        this.subtotal = subtotalCalc;
        this.iva = ivaCalc;
        this.total = totalCalc;

        // 6. Si es una factura nueva, el saldo pendiente es el total
        if (this.saldoPendiente == null || this.saldoPendiente.compareTo(BigDecimal.ZERO) == 0) {
            this.saldoPendiente = this.total;
        }
    }

    /**
     * Agrega un item a la factura y establece la relación bidireccional
     *
     * @param item Item a agregar
     */
    public void addItem(ItemFactura item) {
        if (items == null) {
            items = new ArrayList<>();
        }
        items.add(item);
        item.setFactura(this);
    }

    /**
     * Remueve un item de la factura
     *
     * @param item Item a remover
     */
    public void removeItem(ItemFactura item) {
        if (items != null) {
            items.remove(item);
            item.setFactura(null);
        }
    }

    /**
     * Registra un pago y actualiza el saldo
     *
     * @param pago Pago a registrar
     */
    public void registrarPago(Pago pago) {
        if (pagos == null) {
            pagos = new ArrayList<>();
        }
        pagos.add(pago);
        pago.setFactura(this);

        // Actualizar saldo pendiente
        if (this.saldoPendiente != null && pago.getMonto() != null) {
            this.saldoPendiente = this.saldoPendiente.subtract(pago.getMonto());

            // Actualizar estado según el saldo
            if (this.saldoPendiente.compareTo(BigDecimal.ZERO) <= 0) {
                this.estado = EstadoFactura.PAGADA;
                this.saldoPendiente = BigDecimal.ZERO;
            } else if (this.saldoPendiente.compareTo(this.total) < 0) {
                this.estado = EstadoFactura.PARCIALMENTE_PAGADA;
            }
        }
    }

    /**
     * Verifica si la factura está vencida
     *
     * @return true si la fecha de vencimiento ya pasó y no está pagada
     */
    public boolean estaVencida() {
        return fechaVencimiento != null &&
                LocalDate.now().isAfter(fechaVencimiento) &&
                !EstadoFactura.PAGADA.equals(estado) &&
                !EstadoFactura.ANULADA.equals(estado);
    }

    /**
     * Anula la factura (llamado desde el service al crear NotaCredito)
     */
    public void anular() {
        this.anulada = true;
        this.estado = EstadoFactura.ANULADA;
    }

    /**
     * Verifica si la factura está completamente pagada
     */
    public boolean estaPagada() {
        return EstadoFactura.PAGADA.equals(estado) ||
                (saldoPendiente != null && saldoPendiente.compareTo(BigDecimal.ZERO) == 0);
    }
}