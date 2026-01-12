package com.unam.facturacion.domain;

import com.unam.facturacion.domain.entity.Factura;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que representa un Proceso Masivo de Facturación
 *
 * RESPONSABILIDADES:
 * - Registrar ejecuciones de facturación masiva (HU-07, HU-08)
 * - Mantener estadísticas del proceso
 * - Auditar qué pasó en cada ejecución
 * - Permitir consultar resultados históricos
 *
 * CICLO DE VIDA:
 * 1. INICIADO: Proceso creado, aún no comenzó
 * 2. EN_PROCESO: Ejecutándose
 * 3. COMPLETADO: Finalizó sin errores
 * 4. COMPLETADO_CON_ERRORES: Finalizó pero hubo algunos errores
 * 5. FALLIDO: No pudo completarse
 *
 * @author Sistema de Facturación
 * @version 2.0
 */
@Entity
@Table(name = "procesos_masivos",
        indexes = {
                @Index(name = "idx_proceso_masivo_periodo", columnList = "periodo"),
                @Index(name = "idx_proceso_masivo_fecha_inicio", columnList = "fecha_inicio"),
                @Index(name = "idx_proceso_masivo_estado", columnList = "estado")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcesoMasivo {

    // ==========================================
    // CLAVE PRIMARIA
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==========================================
    // IDENTIFICACIÓN DEL PROCESO
    // ==========================================

    /**
     * Período facturado
     * Formato: "MM/YYYY"
     * Ej: "11/2025"
     *
     * Este es el período que se está facturando,
     * NO la fecha de ejecución
     */
    @Column(nullable = false, length = 7)
    private String periodo;

    /**
     * Estado del proceso
     * INICIADO, EN_PROCESO, COMPLETADO, COMPLETADO_CON_ERRORES, FALLIDO
     */
    @Column(length = 30)
    private String estado;

    // ==========================================
    // FECHAS DEL PROCESO
    // ==========================================

    /**
     * Fecha y hora de inicio del proceso
     */
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    /**
     * Fecha y hora de finalización del proceso
     * null si aún está en ejecución
     */
    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    // ==========================================
    // ESTADÍSTICAS DEL PROCESO
    // ==========================================

    /**
     * Cantidad total de cuentas que se intentaron procesar
     */
    @Column(name = "cantidad_cuentas_procesadas")
    private Integer cantidadCuentasProcesadas;

    /**
     * Cantidad de facturas generadas exitosamente
     */
    @Column(name = "cantidad_facturas")
    private Integer cantidadFacturas;

    /**
     * Cantidad de errores durante el proceso
     */
    @Column(name = "cantidad_errores")
    private Integer cantidadErrores;

    /**
     * Monto total facturado (suma de todas las facturas)
     */
    @Column(name = "monto_total", precision = 12, scale = 2)
    private BigDecimal montoTotal;

    /**
     * Monto promedio por factura
     */
    @Column(name = "monto_promedio", precision = 10, scale = 2)
    private BigDecimal montoPromedio;

    /**
     * Monto mínimo facturado
     */
    @Column(name = "monto_minimo", precision = 10, scale = 2)
    private BigDecimal montoMinimo;

    /**
     * Monto máximo facturado
     */
    @Column(name = "monto_maximo", precision = 10, scale = 2)
    private BigDecimal montoMaximo;

    // ==========================================
    // DETALLES DEL PROCESO
    // ==========================================

    /**
     * Lista de IDs de las facturas generadas
     * Almacenado como texto separado por comas o JSON
     *
     * NOTA: Para producción grande, mejor crear tabla intermedia
     * proceso_masivo_facturas(proceso_id, factura_id)
     */
    @Column(name = "facturas_generadas", columnDefinition = "TEXT")
    private String facturasGeneradasJson;

    /**
     * Observaciones generales del proceso
     * Puede incluir errores, advertencias, etc.
     */
    @Column(length = 2000)
    private String observaciones;

    // ==========================================
    // RELACIÓN CON FACTURAS
    // ==========================================

    /**
     * Facturas generadas en este proceso masivo
     *
     * IMPORTANTE: Esta es una relación inversa útil para consultas
     * "¿Qué facturas se generaron en este proceso?"
     */
    @OneToMany(mappedBy = "procesoMasivo",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY)
    private List<Factura> facturas = new ArrayList<>();

    // ==========================================
    // AUDITORÍA
    // ==========================================

    /**
     * Usuario o sistema que ejecutó el proceso
     * Ej: "admin", "SISTEMA", "job-scheduler"
     */
    @Column(name = "ejecutado_por", length = 100)
    private String ejecutadoPor;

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
        if (fechaInicio == null) {
            fechaInicio = LocalDateTime.now();
        }
        if (estado == null) {
            estado = "INICIADO";
        }
        if (ejecutadoPor == null) {
            ejecutadoPor = "SISTEMA";
        }
        if (cantidadCuentasProcesadas == null) {
            cantidadCuentasProcesadas = 0;
        }
        if (cantidadFacturas == null) {
            cantidadFacturas = 0;
        }
        if (cantidadErrores == null) {
            cantidadErrores = 0;
        }
        if (montoTotal == null) {
            montoTotal = BigDecimal.ZERO;
        }
    }

    // ==========================================
    // CONSTRUCTORES PERSONALIZADOS
    // ==========================================

    /**
     * Constructor básico para iniciar un proceso
     *
     * @param periodo Período a facturar (MM/YYYY)
     */
    public ProcesoMasivo(String periodo) {
        this.periodo = periodo;
        this.fechaInicio = LocalDateTime.now();
        this.estado = "INICIADO";
        this.cantidadCuentasProcesadas = 0;
        this.cantidadFacturas = 0;
        this.cantidadErrores = 0;
        this.montoTotal = BigDecimal.ZERO;
        this.observaciones = "Procesamiento iniciado...";
        this.ejecutadoPor = "SISTEMA";
    }

    /**
     * Constructor con usuario
     *
     * @param periodo Período a facturar
     * @param ejecutadoPor Usuario que ejecuta
     */
    public ProcesoMasivo(String periodo, String ejecutadoPor) {
        this(periodo);
        this.ejecutadoPor = ejecutadoPor;
    }

    // ==========================================
    // MÉTODOS DE NEGOCIO
    // ==========================================

    /**
     * Marca el proceso como EN_PROCESO
     */
    public void iniciarProcesamiento() {
        this.estado = "EN_PROCESO";
        this.observaciones = "Procesando cuentas...";
    }

    /**
     * Finaliza el proceso exitosamente
     */
    public void finalizar() {
        this.fechaFin = LocalDateTime.now();

        if (cantidadErrores != null && cantidadErrores > 0) {
            this.estado = "COMPLETADO_CON_ERRORES";
            this.observaciones = String.format(
                    "Proceso completado con %d errores de %d cuentas procesadas",
                    cantidadErrores, cantidadCuentasProcesadas
            );
        } else {
            this.estado = "COMPLETADO";
            this.observaciones = String.format(
                    "Proceso completado exitosamente. %d facturas generadas por un total de $%s",
                    cantidadFacturas, montoTotal
            );
        }
    }

    /**
     * Marca el proceso como fallido
     *
     * @param motivo Motivo del fallo
     */
    public void fallar(String motivo) {
        this.fechaFin = LocalDateTime.now();
        this.estado = "FALLIDO";
        this.observaciones = "ERROR: " + motivo;
    }

    /**
     * Incrementa el contador de facturas generadas
     *
     * @param montoFactura Monto de la factura generada
     */
    public void registrarFacturaGenerada(BigDecimal montoFactura) {
        if (cantidadFacturas == null) {
            cantidadFacturas = 0;
        }
        cantidadFacturas++;

        if (montoTotal == null) {
            montoTotal = BigDecimal.ZERO;
        }
        montoTotal = montoTotal.add(montoFactura);

        // Actualizar mínimo
        if (montoMinimo == null || montoFactura.compareTo(montoMinimo) < 0) {
            montoMinimo = montoFactura;
        }

        // Actualizar máximo
        if (montoMaximo == null || montoFactura.compareTo(montoMaximo) > 0) {
            montoMaximo = montoFactura;
        }
    }

    /**
     * Incrementa el contador de errores
     */
    public void registrarError() {
        if (cantidadErrores == null) {
            cantidadErrores = 0;
        }
        cantidadErrores++;
    }

    /**
     * Calcula el promedio por factura
     */
    public void calcularPromedio() {
        if (cantidadFacturas != null && cantidadFacturas > 0 && montoTotal != null) {
            montoPromedio = montoTotal.divide(
                    new BigDecimal(cantidadFacturas),
                    2,
                    java.math.RoundingMode.HALF_UP
            );
        }
    }

    /**
     * Calcula la duración del proceso en segundos
     *
     * @return Duración en segundos o null si no ha finalizado
     */
    public Long getDuracionSegundos() {
        if (fechaInicio != null && fechaFin != null) {
            return java.time.Duration.between(fechaInicio, fechaFin).getSeconds();
        }
        return null;
    }

    /**
     * Calcula el porcentaje de éxito
     *
     * @return Porcentaje de facturas exitosas
     */
    public Double getPorcentajeExito() {
        if (cantidadCuentasProcesadas != null && cantidadCuentasProcesadas > 0 &&
                cantidadFacturas != null) {
            return (cantidadFacturas * 100.0) / cantidadCuentasProcesadas;
        }
        return null;
    }

    /**
     * Verifica si el proceso finalizó
     *
     * @return true si está en estado final
     */
    public boolean estaFinalizado() {
        return "COMPLETADO".equals(estado) ||
                "COMPLETADO_CON_ERRORES".equals(estado) ||
                "FALLIDO".equals(estado);
    }

    /**
     * Verifica si el proceso fue exitoso (sin errores)
     *
     * @return true si completó sin errores
     */
    public boolean fueExitoso() {
        return "COMPLETADO".equals(estado) &&
                (cantidadErrores == null || cantidadErrores == 0);
    }

    /**
     * Agrega una factura a la lista de generadas
     *
     * @param factura Factura a agregar
     */
    public void addFactura(Factura factura) {
        if (facturas == null) {
            facturas = new ArrayList<>();
        }
        facturas.add(factura);
        factura.setProcesoMasivo(this);
    }

    // ==========================================
    // MÉTODOS HELPER PARA facturasGeneradasJson
    // ==========================================

    /**
     * Convierte la lista de IDs de facturas a JSON/CSV
     *
     * @param ids Lista de IDs
     */
    public void setFacturasGeneradas(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            // Opción simple: CSV
            this.facturasGeneradasJson = ids.stream()
                    .map(String::valueOf)
                    .collect(java.util.stream.Collectors.joining(","));

            // Opción avanzada: JSON (requiere Jackson)
            // ObjectMapper mapper = new ObjectMapper();
            // this.facturasGeneradasJson = mapper.writeValueAsString(ids);
        }
    }

    /**
     * Recupera la lista de IDs desde el JSON/CSV
     *
     * @return Lista de IDs
     */
    public List<Long> getFacturasGeneradas() {
        if (facturasGeneradasJson != null && !facturasGeneradasJson.isEmpty()) {
            // Opción simple: CSV
            return java.util.Arrays.stream(facturasGeneradasJson.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::valueOf)
                    .collect(java.util.stream.Collectors.toList());

            // Opción avanzada: JSON (requiere Jackson)
            // ObjectMapper mapper = new ObjectMapper();
            // return mapper.readValue(facturasGeneradasJson, new TypeReference<List<Long>>(){});
        }
        return new ArrayList<>();
    }
}