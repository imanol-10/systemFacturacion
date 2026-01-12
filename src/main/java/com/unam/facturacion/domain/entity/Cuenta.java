package com.unam.facturacion.domain.entity;

import com.unam.facturacion.domain.enums.EstadoCuenta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que representa una Cuenta de Servicio
 *
 * RESPONSABILIDADES:
 * - Representa la contratación de un servicio por parte de un cliente
 * - Mantiene el estado de la cuenta (activa, suspendida, cancelada, etc.)
 * - Controla el saldo pendiente de facturación
 * - Base para la generación de facturas
 *
 * RELACIONES:
 * - ManyToOne con Cliente (un cliente puede tener múltiples cuentas)
 * - ManyToOne con Servicio (cada cuenta contrata UN servicio)
 * - OneToMany con Factura (una cuenta genera múltiples facturas en el tiempo)
 *
 * CICLO DE VIDA:
 * 1. ACTIVA: Cuenta operativa, genera facturas
 * 2. SUSPENDIDA: Temporalmente inactiva, no genera facturas
 * 3. FACTURADA: Ya generó factura este período, esperando pago
 * 4. CANCELADA: Dada de baja definitivamente
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Entity
@Table(name = "cuentas",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_cuenta_numero", columnNames = "numero_cuenta")
        },
        indexes = {
                @Index(name = "idx_cuenta_cliente", columnList = "cliente_id"),
                @Index(name = "idx_cuenta_servicio", columnList = "servicio_id"),
                @Index(name = "idx_cuenta_estado", columnList = "estado"),
                @Index(name = "idx_cuenta_activo", columnList = "activo")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cuenta {

    // ==========================================
    // CLAVE PRIMARIA
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==========================================
    // IDENTIFICACIÓN DE LA CUENTA
    // ==========================================

    /**
     * Número único de cuenta
     * Formato sugerido: "CTA-YYYY-NNNNNN"
     * Ej: "CTA-2025-000001"
     *
     * Este es el identificador de negocio de la cuenta,
     * visible para clientes y usado en comunicaciones
     */
    @Column(name = "numero_cuenta", nullable = false, unique = true, length = 30)
    private String numeroCuenta;

    /**
     * Alias o nombre descriptivo de la cuenta
     * Opcional, para que el cliente identifique fácilmente sus cuentas
     *
     * Ejemplos:
     * - "Internet Casa"
     * - "Hosting Empresa"
     * - "Cuenta Principal"
     */
    @Column(length = 100)
    private String alias;

    // ==========================================
    // RELACIONES
    // ==========================================

    /**
     * Cliente titular de la cuenta
     *
     * IMPORTANTE: Ahora usa cliente_id (Long) como FK
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cuenta_cliente"))
    private Cliente cliente;

    /**
     * Servicio contratado
     *
     * DISEÑO: Una cuenta = UN servicio
     * Si un cliente quiere múltiples servicios, debe tener múltiples cuentas
     *
     * VENTAJAS de este diseño:
     * - Facturación independiente por servicio
     * - Control de estado por servicio
     * - Claridad en reportes
     * - Simplifica la lógica de negocio
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servicio_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cuenta_servicio"))
    private com.unam.facturacion.domain.entity.Servicio servicio;

    /**
     * Facturas generadas para esta cuenta
     */
    @OneToMany(mappedBy = "cuenta",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY)
    private List<Factura> facturas = new ArrayList<>();

    // ==========================================
    // ESTADO Y SALDO
    // ==========================================

    /**
     * Estado actual de la cuenta
     * ACTIVA, SUSPENDIDA, FACTURADA, CANCELADA
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoCuenta estado;

    /**
     * Saldo pendiente de facturar
     *
     * Se acumula consumo y se resetea al generar factura
     * En un sistema simple, puede ser igual al importe del servicio
     * En sistemas complejos, puede acumular consumos variables
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal saldo;

    /**
     * Flag de cuenta activa (soft delete)
     * Una cuenta inactiva no genera facturas ni aparece en listados
     */
    @Column(nullable = false)
    private Boolean activo = true;

    // ==========================================
    // FECHAS IMPORTANTES
    // ==========================================

    /**
     * Fecha de activación de la cuenta
     * Cuando el cliente contrató el servicio
     */
    @Column(name = "fecha_activacion", nullable = false)
    private LocalDateTime fechaActivacion;

    /**
     * Fecha de baja/cancelación
     * null si la cuenta está activa
     */
    @Column(name = "fecha_baja")
    private LocalDateTime fechaBaja;

    /**
     * Fecha de última facturación
     * Para controlar períodos ya facturados
     */
    @Column(name = "fecha_ultima_facturacion")
    private LocalDateTime fechaUltimaFacturacion;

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
        if (fechaActivacion == null) {
            fechaActivacion = LocalDateTime.now();
        }
        if (estado == null) {
            estado = EstadoCuenta.ACTIVA;
        }
        if (activo == null) {
            activo = true;
        }
        if (saldo == null) {
            saldo = BigDecimal.ZERO;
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
     * Constructor básico con alias, estado y cliente
     *
     * @param alias Alias de la cuenta
     * @param estado Estado inicial
     * @param cliente Cliente titular
     */
    public Cuenta(String alias, EstadoCuenta estado, Cliente cliente) {
        this.alias = alias;
        this.estado = estado;
        this.cliente = cliente;
        this.activo = true;
        this.fechaActivacion = LocalDateTime.now();
    }

    /**
     * Constructor completo con cliente y servicio
     *
     * @param numeroCuenta Número de cuenta
     * @param cliente Cliente titular
     * @param servicio Servicio contratado
     */
    public Cuenta(String numeroCuenta, Cliente cliente, com.unam.facturacion.domain.entity.Servicio servicio) {
        this.numeroCuenta = numeroCuenta;
        this.cliente = cliente;
        this.servicio = servicio;
        this.estado = EstadoCuenta.ACTIVA;
        this.activo = true;
        this.saldo = BigDecimal.ZERO;
        this.fechaActivacion = LocalDateTime.now();
    }

    /**
     * Constructor con alias
     *
     * @param numeroCuenta Número de cuenta
     * @param alias Alias descriptivo
     * @param cliente Cliente titular
     * @param servicio Servicio contratado
     */
    public Cuenta(String numeroCuenta, String alias, Cliente cliente, com.unam.facturacion.domain.entity.Servicio servicio) {
        this(numeroCuenta, cliente, servicio);
        this.alias = alias;
    }

    // ==========================================
    // MÉTODOS DE NEGOCIO
    // ==========================================

    /**
     * Agrega una factura a la lista y actualiza el estado
     *
     * @param factura Factura generada
     */
    public void addFactura(Factura factura) {
        if (facturas == null) {
            facturas = new ArrayList<>();
        }
        facturas.add(factura);
        factura.setCuenta(this);

        // Actualizar estado y fecha
        this.estado = EstadoCuenta.FACTURADA;
        this.fechaUltimaFacturacion = LocalDateTime.now();
    }

    /**
     * Acumula consumo al saldo de la cuenta
     *
     * @param monto Monto a acumular
     */
    public void acumularConsumo(BigDecimal monto) {
        if (saldo == null) {
            saldo = BigDecimal.ZERO;
        }
        saldo = saldo.add(monto);
    }

    /**
     * Resetea el saldo después de facturar
     */
    public void resetearSaldo() {
        saldo = BigDecimal.ZERO;
    }

    /**
     * Suspende la cuenta
     *
     * @param motivo Motivo de la suspensión
     */
    public void suspender(String motivo) {
        this.estado = EstadoCuenta.SUSPENDIDA;
        if (motivo != null) {
            this.observaciones = (this.observaciones != null ? this.observaciones + " | " : "")
                    + "Suspendida: " + motivo;
        }
    }

    /**
     * Reactiva una cuenta suspendida
     */
    public void reactivar() {
        if (EstadoCuenta.SUSPENDIDA.equals(this.estado) ||
                EstadoCuenta.FACTURADA.equals(this.estado)) {
            this.estado = EstadoCuenta.ACTIVA;
        }
    }

    /**
     * Cancela la cuenta definitivamente
     *
     * @param motivo Motivo de la cancelación
     */
    public void cancelar(String motivo) {
        this.estado = EstadoCuenta.CANCELADA;
        this.activo = false;
        this.fechaBaja = LocalDateTime.now();
        if (motivo != null) {
            this.observaciones = (this.observaciones != null ? this.observaciones + " | " : "")
                    + "Cancelada: " + motivo;
        }
    }

    /**
     * Verifica si la cuenta puede generar facturas
     *
     * @return true si está activa y no fue facturada este período
     */
    public boolean puedeFacturar() {
        return EstadoCuenta.ACTIVA.equals(estado) &&
                Boolean.TRUE.equals(activo);
    }

    /**
     * Verifica si la cuenta tiene saldo pendiente
     *
     * @return true si tiene saldo > 0
     */
    public boolean tieneSaldoPendiente() {
        return saldo != null && saldo.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Obtiene la cantidad de facturas generadas
     *
     * @return Cantidad de facturas
     */
    public int getCantidadFacturas() {
        return facturas != null ? facturas.size() : 0;
    }

    /**
     * Obtiene el nombre del servicio contratado
     *
     * @return Nombre del servicio o "Sin servicio"
     */
    public String getNombreServicio() {
        return servicio != null ? servicio.getNombre() : "Sin servicio";
    }

    /**
     * Obtiene el importe del servicio
     *
     * @return Importe del servicio o ZERO
     */
    public BigDecimal getImporteServicio() {
        return servicio != null ? servicio.getImporte() : BigDecimal.ZERO;
    }
}