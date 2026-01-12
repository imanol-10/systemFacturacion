package com.unam.facturacion.mapper;

import com.unam.facturacion.domain.ProcesoMasivo;
import com.unam.facturacion.dto.response.ProcesoMasivoResponseDTO;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre entidades ProcesoMasivo y DTOs
 *
 * RESPONSABILIDADES:
 * - Conversión de ProcesoMasivo -> ProcesoMasivoResponseDTO
 * - Cálculo de métricas (duración, porcentaje de éxito, etc.)
 *
 * @author Sistema de Facturación
 * @version 1.0
 */
@Component
public class ProcesoMasivoMapper {

    /**
     * Convierte una entidad ProcesoMasivo a ProcesoMasivoResponseDTO
     *
     * @param proceso Entidad a convertir
     * @return DTO con estadísticas y resumen del proceso
     */
    /**
     * Convierte una entidad ProcesoMasivo a ProcesoMasivoResponseDTO
     *
     * @param proceso Entidad a convertir
     * @return DTO con estadísticas y resumen del proceso
     */
    public ProcesoMasivoResponseDTO toResponseDTO(ProcesoMasivo proceso) {
        if (proceso == null) {
            return null;
        }

        // Calcular duración en segundos
        Long duracionSegundos = proceso.getDuracionSegundos();

        // Calcular porcentaje de éxito
        Double porcentajeExito = proceso.getPorcentajeExito();

        // Obtener lista de facturas generadas
        List<Long> facturasGeneradas = proceso.getFacturasGeneradas();

        return ProcesoMasivoResponseDTO.builder()
                .id(proceso.getId())
                .periodo(proceso.getPeriodo())
                .fechaInicio(proceso.getFechaInicio())
                .fechaFin(proceso.getFechaFin())
                .duracionSegundos(duracionSegundos)
                // Estadísticas
                .cantidadCuentasProcesadas(proceso.getCantidadCuentasProcesadas())
                .cantidadFacturas(proceso.getCantidadFacturas())
                .cantidadErrores(proceso.getCantidadErrores())
                .montoTotal(proceso.getMontoTotal())
                .montoPromedio(proceso.getMontoPromedio())
                .montoMinimo(proceso.getMontoMinimo())
                .montoMaximo(proceso.getMontoMaximo())
                // Estado
                .estado(proceso.getEstado())
                .porcentajeExito(porcentajeExito)
                // Detalles
                .facturasGeneradas(facturasGeneradas)
                .errores(mapearErrores(proceso))
                .observaciones(proceso.getObservaciones())
                // Auditoría
                .ejecutadoPor(proceso.getEjecutadoPor())
                .fechaCreacion(proceso.getFechaCreacion())
                .build();
    }

    /**
     * Mapea los errores del proceso a DTOs
     *
     * NOTA: Esto depende de cómo hayas modelado los errores en la entidad.
     * Si los errores están en un campo JSON o en una relación separada,
     * este método debe adaptarse.
     *
     * @param proceso Entidad con errores
     * @return Lista de errores en formato DTO
     */
    private List<ProcesoMasivoResponseDTO.ErrorProcesoDTO> mapearErrores(ProcesoMasivo proceso) {
        // TODO: Implementar según cómo hayas modelado los errores
        // Opción 1: Si tienes una entidad ErrorProceso relacionada
        // Opción 2: Si los errores están en un campo JSON
        // Opción 3: Si solo guardas el mensaje general

        // Por ahora retornamos lista vacía
        return Collections.emptyList();

        /* EJEMPLO si tuvieras una lista de errores:
        if (proceso.getErrores() != null) {
            return proceso.getErrores().stream()
                .map(error -> ProcesoMasivoResponseDTO.ErrorProcesoDTO.builder()
                    .cuentaId(error.getCuentaId())
                    .cuentaNumero(error.getCuentaNumero())
                    .mensajeError(error.getMensaje())
                    .fechaError(error.getFechaError())
                    .build())
                .collect(Collectors.toList());
        }
        return Collections.emptyList();
        */
    }

    /**
     * Convierte una lista de ProcesoMasivo a lista de DTOs
     *
     * @param procesos Lista de entidades
     * @return Lista de DTOs
     */
    public List<ProcesoMasivoResponseDTO> toResponseDTOList(List<ProcesoMasivo> procesos) {
        if (procesos == null) {
            return Collections.emptyList();
        }

        return procesos.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}