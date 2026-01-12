package com.unam.facturacion.domain.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.unam.facturacion.domain.CondicionFiscal;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Tarea T-02: Modelar e implementar la clase Cliente.
 * Esta clase es una "Entidad" JPA, lo que significa que Spring la 
 * usará para crear una tabla en la base de datos.
 */



// --- Anotaciones de JPA (Spring Data) ---
// Le dice a Spring que esta clase es una tabla de la DB
@Entity
@Table(name = "clientes",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_cliente_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_cliente_cuit_cuil", columnNames = "cuit_cuil")
        },
        indexes = {
                @Index(name = "idx_cliente_razon_social", columnList = "razon_social"),
                @Index(name = "idx_cliente_nombre", columnList = "nombre"),
                @Index(name = "idx_cliente_apellido", columnList = "apellido"),
                @Index(name = "idx_cliente_activo", columnList = "activo")
        }
)
        // --- Anotaciones de Lombok ---
@Data // Genera automáticamente getters, setters, toString(), etc. (¡Magia!)
@NoArgsConstructor // Genera un constructor vacío (requerido por JPA)
@AllArgsConstructor // Genera un constructor con todos los argumentos
public class Cliente {

    /**
     * T-01 (HU-01): CUIT.
     * Usamos el CUIT como Clave Primaria (@Id) porque es único 
     * para cada cliente.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cuit_cuil", nullable = false, unique = true, length = 13)
    private String cuitCuil;

    /**
     * T-01 (HU-01): Razón Social.
     */
    /**
     * Razón Social (para empresas) o Nombre Completo (para personas)
     *
     * NOTA: Para personas físicas, este campo puede estar vacío
     * si se usan los campos 'nombre' y 'apellido'
     */
    @Column(name = "razon_social", length = 200)
    private String razonSocial;

    /**
     * T-01 (HU-01): Condición Fiscal.
     * Usamos el Enum que creamos antes.
     */
    /**
     * Condición Fiscal del cliente
     *
     * VALORES POSIBLES:
     * - RESPONSABLE_INSCRIPTO
     * - MONOTRIBUTISTA
     * - EXENTO
     * - CONSUMIDOR_FINAL
     */
    @Enumerated(EnumType.STRING) // Le dice a Spring que guarde el *texto* // del Enum (ej. "MONOTRIBUTISTA") y no un número.
    @Column(name = "condicion_fiscal", nullable = false, length = 30)
    private CondicionFiscal condicionFiscal;

    /**
     * nombre(para personas fisicas)
     */
    @Column(length = 100)
    private String nombre;

    /**
     * Apelldio(para personas fisicas)
     */
    @Column(length = 100)
    private String apellido;

    // ==========================================
    // DATOS DE CONTACTO
    // ==========================================

    /**
     * Email del cliente
     *
     * REGLA DE NEGOCIO: Debe ser único en el sistema
     */
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /**
     * Teléfono de contacto (formato: +54 11 1234-5678)
     */
    @Column(length = 20)
    private String telefono;

    /**
     * Dirección física o fiscal
     */
    @Column(nullable = false, length = 200)
    private String direccion;

    // ==========================================
    // OTROS DATOS
    // ==========================================

    /**
     * Observaciones o notas sobre el cliente
     */
    @Column(length = 500)
    private String observaciones;

    /**
     * Flag de cliente activo/inactivo (soft delete)
     *
     * DISEÑO: Usamos soft delete en lugar de borrado físico para:
     * - Mantener histórico de operaciones
     * - Evitar romper integridad referencial
     * - Poder reactivar clientes
     */
    @Column(nullable = false)
    private Boolean activo = true;


    // ==========================================
    // AUDITORÍA (TIMESTAMPS)
    // ==========================================

    /**
     * Fecha y hora de creación del registro
     *
     * Se setea automáticamente con @PrePersist
     */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Fecha y hora de última actualización
     *
     * Se actualiza automáticamente con @PreUpdate
     */
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;


    // ==========================================
    // RELACIONES CON OTRAS ENTIDADES
    // ==========================================


    /**
     * Cuentas asociadas al cliente
     *
     * RELACIÓN: Un cliente puede tener múltiples cuentas
     *
     * CASCADAS:
     * - PERSIST: Al guardar un cliente, se guardan sus cuentas nuevas
     * - MERGE: Al actualizar un cliente, se actualizan sus cuentas
     *
     * FETCH: LAZY para evitar cargar cuentas innecesariamente
     *
     * IMPORTANTE: NO usamos CascadeType.REMOVE para evitar borrar
     * cuentas accidentalmente al desactivar un cliente
     */

    @OneToMany(mappedBy = "cliente",
            cascade ={CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY
    )
    private List<Cuenta> cuentas = new ArrayList<>();

    // ==========================================
    // MÉTODOS DE CICLO DE VIDA JPA
    // ==========================================

    /**
     * Se ejecuta automáticamente ANTES de persistir el objeto
     */
    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (activo == null) {
            activo = true;
        }
    }

    /**
     * Se ejecuta automáticamente ANTES de actualizar el objeto
     */
    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    // ==========================================
    // MÉTODOS DE AYUDA (HELPER METHODS)
    // ==========================================

    /**
     * Agrega una cuenta a la lista y establece la relación bidireccional
     *
     * @param cuenta Cuenta a agregar
     */
    public void addCuenta(Cuenta cuenta) {
        cuentas.add(cuenta);
        cuenta.setCliente(this);
    }

    /**
     * Remueve una cuenta de la lista y rompe la relación bidireccional
     *
     * @param cuenta Cuenta a remover
     */
    public void removeCuenta(Cuenta cuenta) {
        cuentas.remove(cuenta);
        cuenta.setCliente(null);
    }

    /**
     * Retorna el nombre para mostrar (Razón Social o Nombre+Apellido)
     *
     * @return Nombre a mostrar
     */
    public String getNombreParaMostrar() {
        if (razonSocial != null && !razonSocial.isBlank()) {
            return razonSocial;
        }
        if (nombre != null && apellido != null) {
            return apellido + ", " + nombre;
        }
        return "Cliente sin nombre";
    }
}
