package com.unam.facturacion.domain.entity;

import com.unam.facturacion.domain.enums.MedioPago;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa un Pago
 *
 * RESPONSABILIDADES:
 * - Registrar pagos recibidos de clientes
 * - Imputar pagos a facturas específicas
 * - Mantener histórico de cobranzas
 * - Soportar pagos parciales
 *
 * CASOS DE USO:
 * - Registrar pago total de factura
 * - Registrar pago parcial (cuotas, adelantos)
 * - Consultar histórico de pagos de un cliente
 * - Generar reportes de cobranza
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Entity
@Table(name = "pagos",
        indexes = {
                @Index(name = "idx_pago_factura", columnList = "factura_id"),
                @Index(name = "idx_pago_cliente", columnList = "cliente_id"),
                @Index(name = "idx_pago_fecha", columnList = "fecha_pago"),
                @Index(name = "idx_pago_medio", columnList = "medio_pago")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pago {

    // ==========================================
    // CLAVE PRIMARIA
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==========================================
    // RELACIONES
    // ==========================================

    /**
     * Factura a la que se imputa este pago
     *
     * NOTA: Sin @JsonIgnore porque las entidades NO se serializan (usamos DTOs)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factura_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_pago_factura"))
    private Factura factura;

    /**
     * Cliente que realiza el pago
     *
     * Denormalizado para:
     * - Consultas rápidas de pagos por cliente
     * - Independencia de la estructura de Factura
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_pago_cliente"))
    private Cliente cliente;

    // ==========================================
    // DATOS DEL PAGO
    // ==========================================

    /**
     * Monto pagado
     * Puede ser menor al total de la factura (pago parcial)
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    /**
     * Fecha en que se recibió el pago
     */
    @Column(name = "fecha_pago", nullable = false)
    private LocalDate fechaPago;

    /**
     * Medio/método de pago utilizado
     * EFECTIVO, TRANSFERENCIA, TARJETA_CREDITO, TARJETA_DEBITO, CHEQUE, etc.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "medio_pago", nullable = false, length = 30)
    private MedioPago medioPago;

    /**
     * Número de comprobante del pago (si aplica)
     *
     * Ejemplos:
     * - Número de transferencia bancaria
     * - Número de cheque
     * - ID de transacción de tarjeta
     * - Número de recibo
     */
    @Column(name = "numero_comprobante", length = 50)
    private String numeroComprobante;

    /**
     * Referencia externa del pago
     * Útil para conciliación bancaria o integraciones
     */
    @Column(name = "referencia_externa", length = 100)
    private String referenciaExterna;

    // ==========================================
    // OBSERVACIONES
    // ==========================================

    /**
     * Observaciones o notas sobre el pago
     */
    @Column(length = 500)
    private String observaciones;

    // ==========================================
    // AUDITORÍA
    // ==========================================

    /**
     * Usuario que registró el pago
     */
    @Column(name = "registrado_por", length = 100)
    private String registradoPor;

    /**
     * Fecha de creación del registro
     */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Fecha de última actualización (para correcciones)
     */
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // ==========================================
    // LIFECYCLE CALLBACKS
    // ==========================================

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (fechaPago == null) {
            fechaPago = LocalDate.now();
        }
        if (registradoPor == null) {
            registradoPor = "SISTEMA";
        }

        // Validaciones de negocio
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("El monto del pago debe ser mayor a 0");
        }
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    // ==========================================
    // CONSTRUCTORES PERSONALIZADOS
    // ==========================================

    /**
     * Constructor básico para registrar un pago
     *
     * @param monto Monto pagado
     * @param medioPago Medio de pago utilizado
     * @param factura Factura a la que se imputa
     */
    public Pago(BigDecimal monto, MedioPago medioPago, Factura factura) {
        this.monto = monto;
        this.medioPago = medioPago;
        this.factura = factura;
        this.cliente = factura.getCliente();
        this.fechaPago = LocalDate.now();
        this.registradoPor = "SISTEMA";
    }

    /**
     * Constructor completo con todos los datos
     *
     * @param monto Monto pagado
     * @param medioPago Medio de pago
     * @param factura Factura a imputar
     * @param numeroComprobante Número de comprobante
     * @param observaciones Observaciones
     */
    public Pago(BigDecimal monto, MedioPago medioPago, Factura factura,
                String numeroComprobante, String observaciones) {
        this(monto, medioPago, factura);
        this.numeroComprobante = numeroComprobante;
        this.observaciones = observaciones;
    }

    // ==========================================
    // MÉTODOS DE NEGOCIO
    // ==========================================

    /**
     * Verifica si es un pago completo (cubre el total de la factura)
     *
     * @return true si el monto es >= al saldo pendiente de la factura
     */
    public boolean esPagoCompleto() {
        if (factura == null || monto == null) {
            return false;
        }
        BigDecimal saldoPendiente = factura.getSaldoPendiente();
        return saldoPendiente != null && monto.compareTo(saldoPendiente) >= 0;
    }

    /**
     * Verifica si es un pago parcial
     *
     * @return true si el monto es menor al saldo pendiente
     */
    public boolean esPagoParcial() {
        if (factura == null || monto == null) {
            return false;
        }
        BigDecimal saldoPendiente = factura.getSaldoPendiente();
        return saldoPendiente != null && monto.compareTo(saldoPendiente) < 0;
    }

    /**
     * Calcula cuánto falta pagar después de este pago
     *
     * @return Saldo restante
     */
    public BigDecimal calcularSaldoRestante() {
        if (factura == null || monto == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal saldoPendiente = factura.getSaldoPendiente();
        if (saldoPendiente == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal restante = saldoPendiente.subtract(monto);
        return restante.max(BigDecimal.ZERO); // No puede ser negativo
    }
}