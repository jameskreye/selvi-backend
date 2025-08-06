package cl.selvi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RESPUESTA PARA ESTADÍSTICAS DE TRANSFERENCIAS
 * - Resumen de estados de transferencias
 * - Información para dashboard administrativo
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransferenciaStatsResponse {
    private long pendientes;
    private long aprobadas;
    private long rechazadas;
    private long total;
    private String ultimaVerificacion;
    
    public static TransferenciaStatsResponse crear(long pendientes, long aprobadas, long rechazadas) {
        return new TransferenciaStatsResponse(
            pendientes,
            aprobadas,
            rechazadas,
            pendientes + aprobadas + rechazadas,
            "Hace menos de 30 minutos"
        );
    }
}