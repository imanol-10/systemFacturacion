package com.unam.facturacion.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tarea T-20: Entidad para registrar el historial de ejecuciones masivas (HU-08).
 * Guarda el resumen de qué pasó en cada lote.
 */
@Data
@NoArgsConstructor
@Entity
public class ProcesoMasivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProceso;

    private LocalDateTime fechaEjecucion; // Cuándo se corrió el proceso
    private String periodoFacturado;      // Ej: "11/2025" (Mes/Año)
    
    private int cantidadFacturasGeneradas; // Cuántas facturas se crearon
    private BigDecimal montoTotalFacturado; // La suma total de todas las facturas del lote
    
    private String observaciones; // Por si hubo algún error o advertencia

    // Constructor útil para iniciarlo antes de procesar
    public ProcesoMasivo(String periodoFacturado) {
        this.fechaEjecucion = LocalDateTime.now();
        this.periodoFacturado = periodoFacturado;
        this.cantidadFacturasGeneradas = 0;
        this.montoTotalFacturado = BigDecimal.ZERO;
        this.observaciones = "Procesamiento iniciado...";
    }
}
