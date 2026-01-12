package com.unam.facturacion.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que representa un Servicio del catálogo
 *
 * RESPONSABILIDADES:
 * - Catálogo de servicios ofrecidos por la empresa
 * - Define nombre y precio de cada servicio
 * - Base para la facturación de cuentas
 *
 * EJEMPLOS DE SERVICIOS:
 * - "Internet 100MB" - $5000/mes
 * - "Hosting Básico" - $3000/mes
 * - "Soporte Premium" - $10000/mes
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Entity
@Table(name = "servicios",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_servicio_nombre", columnNames = "nombre")
        },
        indexes = {
                @Index(name = "idx_servicio_activo", columnList = "activo")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Servicio {

    // ==========================================
    // CLAVE PRIMARIA
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==========================================
    // DATOS DEL SERVICIO
    // ==========================================

    /**
     * Nombre del servicio
     * Debe ser único en el catálogo
     *
     * Ejemplos:
     * - "Internet 100MB"
     * - "Hosting Básico"
     * - "Soporte Premium"
     */
    @Column(nullable = false, unique = true, length = 200)
    private String nombre;

    /**
     * Descripción detallada del servicio
     */
    @Column(length = 1000)
    private String descripcion;

    /**
     * Importe/precio del servicio
     *
     * NOTA: Usamos "importe" en lugar de "precioUnitario" porque:
     * - Es más claro en el contexto de servicios
     * - Coincide con tu código existente (cuenta.getServicio().getImporte())
     * - Evita confusión con el precioUnitario de ItemFactura
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    /**
     * Categoría del servicio (opcional)
     *
     * Ejemplos:
     * - "Internet"
     * - "Hosting"
     * - "Soporte"
     * - "Telefonía"
     */
    @Column(length = 100)
    private String categoria;

    /**
     * Código interno o SKU del servicio (opcional)
     * Para integraciones con otros sistemas
     */
    @Column(length = 50)
    private String codigo;

    /**
     * Flag de servicio activo/inactivo
     * Solo los servicios activos pueden ser contratados
     */
    @Column(nullable = false)
    private Boolean activo = true;

    // ==========================================
    // RELACIONES
    // ==========================================

    /**
     * Cuentas que tienen contratado este servicio
     *
     * NOTA: Cambié de @ManyToMany a @OneToMany porque:
     * - Una Cuenta tiene UN servicio (según tu modelo)
     * - @ManyToMany es más complejo y raramente necesario aquí
     * - Si necesitas múltiples servicios por cuenta, es mejor usar una entidad intermedia
     *
     * IMPORTANTE: Sin @JsonIgnore porque las entidades NO se serializan (usamos DTOs)
     */
    @OneToMany(mappedBy = "servicio",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY)
    private List<Cuenta> cuentas = new ArrayList<>();

    /**
     * Items de facturas que referencian este servicio
     * Para análisis de ventas
     */
    @OneToMany(mappedBy = "servicio",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY)
    private List<ItemFactura> itemsFactura = new ArrayList<>();

    // ==========================================
    // AUDITORÍA
    // ==========================================

    /**
     * Fecha de creación del servicio
     */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Fecha de última actualización
     */
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // ==========================================
    // LIFECYCLE CALLBACKS
    // ==========================================

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (activo == null) {
            activo = true;
        }

        // Validaciones
        if (importe == null || importe.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("El importe del servicio no puede ser negativo");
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
     * Constructor básico con nombre e importe
     *
     * @param nombre Nombre del servicio
     * @param importe Precio del servicio
     */
    public Servicio(String nombre, BigDecimal importe) {
        this.nombre = nombre;
        this.importe = importe;
        this.activo = true;
    }

    /**
     * Constructor completo con descripción
     *
     * @param nombre Nombre del servicio
     * @param descripcion Descripción detallada
     * @param importe Precio del servicio
     */
    public Servicio(String nombre, String descripcion, BigDecimal importe) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.importe = importe;
        this.activo = true;
    }

    /**
     * Constructor con categoría
     *
     * @param nombre Nombre del servicio
     * @param descripcion Descripción detallada
     * @param importe Precio del servicio
     * @param categoria Categoría del servicio
     */
    public Servicio(String nombre, String descripcion, BigDecimal importe, String categoria) {
        this(nombre, descripcion, importe);
        this.categoria = categoria;
    }

    // ==========================================
    // MÉTODOS DE NEGOCIO
    // ==========================================

    /**
     * Agrega una cuenta que contrató este servicio
     *
     * @param cuenta Cuenta a agregar
     */
    public void addCuenta(Cuenta cuenta) {
        if (cuentas == null) {
            cuentas = new ArrayList<>();
        }
        cuentas.add(cuenta);
        cuenta.setServicio(this);
    }

    /**
     * Remueve una cuenta
     *
     * @param cuenta Cuenta a remover
     */
    public void removeCuenta(Cuenta cuenta) {
        if (cuentas != null) {
            cuentas.remove(cuenta);
            cuenta.setServicio(null);
        }
    }

    /**
     * Desactiva el servicio
     * Los servicios inactivos no pueden ser contratados
     */
    public void desactivar() {
        this.activo = false;
    }

    /**
     * Reactiva el servicio
     */
    public void reactivar() {
        this.activo = true;
    }

    /**
     * Actualiza el importe del servicio
     *
     * IMPORTANTE: Esto NO afecta las facturas ya emitidas
     * (porque ItemFactura almacena precio histórico)
     *
     * @param nuevoImporte Nuevo precio
     * @throws IllegalArgumentException si el importe es negativo
     */
    public void actualizarImporte(BigDecimal nuevoImporte) {
        if (nuevoImporte == null || nuevoImporte.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El importe no puede ser negativo");
        }
        this.importe = nuevoImporte;
    }

    /**
     * Cuenta cuántas cuentas activas tienen este servicio
     *
     * @return Cantidad de cuentas activas
     */
    public long contarCuentasActivas() {
        if (cuentas == null) {
            return 0;
        }
        return cuentas.stream()
                .filter(c -> c.getActivo() != null && c.getActivo())
                .count();
    }

    /**
     * Verifica si el servicio puede ser eliminado
     * Un servicio no puede eliminarse si tiene cuentas asociadas
     *
     * @return true si puede eliminarse
     */
    public boolean puedeEliminarse() {
        return (cuentas == null || cuentas.isEmpty()) &&
                (itemsFactura == null || itemsFactura.isEmpty());
    }
}