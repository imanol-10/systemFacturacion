package com.unam.facturacion.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa un Item (renglón) de una Factura
 *
 * RESPONSABILIDADES:
 * - Representa un concepto facturado (línea de detalle)
 * - Almacena precio, cantidad y subtotal del momento de facturación
 * - Mantiene histórico inmutable de lo facturado
 *
 * RELACIONES:
 * - ManyToOne con Factura (obligatorio)
 * - ManyToOne con Servicio (opcional, para análisis)
 *
 * IMPORTANTE:
 * - Los precios son HISTÓRICOS (no cambian si el servicio sube de precio)
 * - El subtotal se calcula y almacena para performance
 * - No usar @JsonIgnore (las entidades no se exponen directamente)
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Entity
@Table(name = "items_factura",
        indexes = {
                @Index(name = "idx_item_factura", columnList = "factura_id"),
                @Index(name = "idx_item_servicio", columnList = "servicio_id")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemFactura {

    // ==========================================
    // CLAVE PRIMARIA
    // ==========================================

    /**
     * ID técnico autogenerado
     * Usamos "id" por convención de Spring Data
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==========================================
    // RELACIONES
    // ==========================================

    /**
     * Factura a la que pertenece este item
     *
     * IMPORTANTE: 
     * - Es obligatoria (nullable=false)
     * - LAZY para evitar cargar la factura completa al traer items
     * - Sin @JsonIgnore porque la entidad NO se serializa (usamos DTOs)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factura_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_factura"))
    private Factura factura;

    /**
     * Servicio facturado (opcional)
     *
     * Útil para:
     * - Análisis de ventas por servicio
     * - Reportes de consumo
     * - Auditoría
     *
     * NOTA: Es opcional porque puede haber items "manuales" sin servicio asociado
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servicio_id",
            foreignKey = @ForeignKey(name = "fk_item_servicio"))
    private com.unam.facturacion.domain.entity.Servicio servicio;

    // ==========================================
    // DATOS DEL ITEM
    // ==========================================

    /**
     * Descripción del concepto facturado
     *
     * Ejemplos:
     * - "Servicio de Internet 100MB - Mes 11/2025"
     * - "Hosting Básico - Período 01/2025"
     * - "Dominio .com - Renovación anual"
     */
    @Column(nullable = false, length = 500)
    private String descripcion;

    /**
     * Cantidad de unidades
     *
     * Ejemplos:
     * - 1 (para servicios mensuales)
     * - 50 (para minutos, GB, etc.)
     * - 12 (para meses de un plan anual)
     */
    @Column(nullable = false)
    private Integer cantidad;

    /**
     * Precio unitario en el momento de la facturación
     *
     * IMPORTANTE: Este es un precio HISTÓRICO
     * - No cambia si el servicio sube de precio después
     * - Es el precio que estaba vigente al momento de facturar
     * - Garantiza integridad del histórico
     */
    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    /**
     * Subtotal del item (cantidad * precioUnitario)
     *
     * Se calcula y almacena por:
     * - Performance: No calcularlo cada vez
     * - Histórico: Queda registrado el valor exacto facturado
     * - Simplicidad: Facilita queries y sumas
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    // ==========================================
    // AUDITORÍA
    // ==========================================

    /**
     * Fecha de creación del registro
     * Se setea automáticamente con @PrePersist
     */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    // ==========================================
    // LIFECYCLE CALLBACKS
    // ==========================================

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();

        // Calcular subtotal si no está seteado
        if (subtotal == null && cantidad != null && precioUnitario != null) {
            calcularSubtotal();
        }

        // Validaciones de negocio
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalStateException("La cantidad debe ser mayor a 0");
        }
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("El precio unitario no puede ser negativo");
        }
    }

    // ==========================================
    // CONSTRUCTORES PERSONALIZADOS
    // ==========================================

    /**
     * Constructor básico con descripción y precio
     *
     * @param descripcion Descripción del concepto
     * @param precioUnitario Precio por unidad
     */
    public ItemFactura(String descripcion, BigDecimal precioUnitario) {
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.cantidad = 1; // Por defecto 1 unidad
        calcularSubtotal();
    }

    /**
     * Constructor completo con cantidad
     *
     * @param descripcion Descripción del concepto
     * @param cantidad Cantidad de unidades
     * @param precioUnitario Precio por unidad
     */
    public ItemFactura(String descripcion, Integer cantidad, BigDecimal precioUnitario) {
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        calcularSubtotal();
    }

    /**
     * Constructor con servicio asociado
     *
     * @param servicio Servicio a facturar
     * @param cantidad Cantidad de unidades
     * @param periodo Período facturado (ej: "11/2025")
     */
    public ItemFactura(com.unam.facturacion.domain.entity.Servicio servicio, Integer cantidad, String periodo) {
        this.servicio = servicio;
        this.descripcion = String.format("%s - Período %s",
                servicio.getNombre(), periodo);
        this.cantidad = cantidad;
        this.precioUnitario = servicio.getImporte();
        calcularSubtotal();
    }

    // ==========================================
    // MÉTODOS DE NEGOCIO
    // ==========================================

    /**
     * Calcula el subtotal (cantidad * precioUnitario)
     *
     * IMPORTANTE: Este método debe llamarse:
     * - Al crear el item
     * - Si se modifica cantidad o precioUnitario
     */
    public void calcularSubtotal() {
        if (cantidad != null && precioUnitario != null) {
            this.subtotal = precioUnitario.multiply(new BigDecimal(cantidad));
        } else {
            this.subtotal = BigDecimal.ZERO;
        }
    }

    /**
     * Actualiza la cantidad y recalcula el subtotal
     *
     * @param nuevaCantidad Nueva cantidad
     * @throws IllegalArgumentException si la cantidad es <= 0
     */
    public void actualizarCantidad(Integer nuevaCantidad) {
        if (nuevaCantidad == null || nuevaCantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        this.cantidad = nuevaCantidad;
        calcularSubtotal();
    }

    /**
     * Actualiza el precio unitario y recalcula el subtotal
     *
     * @param nuevoPrecio Nuevo precio unitario
     * @throws IllegalArgumentException si el precio es negativo
     */
    public void actualizarPrecioUnitario(BigDecimal nuevoPrecio) {
        if (nuevoPrecio == null || nuevoPrecio.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio unitario no puede ser negativo");
        }
        this.precioUnitario = nuevoPrecio;
        calcularSubtotal();
    }

    /**
     * Verifica si el item tiene un servicio asociado
     *
     * @return true si tiene servicio
     */
    public boolean tieneServicio() {
        return servicio != null;
    }

    /**
     * Obtiene el nombre del servicio (si existe)
     *
     * @return Nombre del servicio o "Sin servicio"
     */
    public String getNombreServicio() {
        return servicio != null ? servicio.getNombre() : "Sin servicio";
    }
}