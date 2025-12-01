package com.unam.facturacion.modelo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore; 

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCuenta;

    private String alias;
    
    @Enumerated(EnumType.STRING)
    private EstadoCuenta estado;

    // Relación con Cliente (Muchos a Uno)
    @ManyToOne 
    @JoinColumn(name = "cuit_cliente")
    @JsonIgnore // <--- ¡ESTO EVITA EL ERROR! Rompe el bucle infinito.
    private Cliente cliente;

    // Relación con Servicios (Muchos a Muchos)
    @ManyToMany
    @JoinTable(
        name = "cuenta_x_servicio",
        joinColumns = @JoinColumn(name = "id_cuenta"),
        inverseJoinColumns = @JoinColumn(name = "id_servicio")
    )
    private List<Servicio> serviciosContratados;

    // Constructor auxiliar
    public Cuenta(String alias, EstadoCuenta estado, Cliente cliente) {
        this.alias = alias;
        this.estado = estado;
        this.cliente = cliente;
    }
}
