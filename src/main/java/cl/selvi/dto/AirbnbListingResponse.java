package cl.selvi.dto;

import cl.selvi.domain.AirbnbPropiedad;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RESPUESTA PARA REGISTRO DE LISTING AIRBNB
 * - Confirmación de registro exitoso
 * - Información sobre sincronización automática
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AirbnbListingResponse {
    private AirbnbPropiedad propiedad;
    private String estadoSincronizacion;
    private String proximasSincronizaciones;
    private String instrucciones;
    
    public static AirbnbListingResponse registroExitoso(AirbnbPropiedad propiedad) {
        return new AirbnbListingResponse(
            propiedad,
            "Calendario sincronizado exitosamente",
            "Cada 30 minutos automáticamente",
            "Sistema programará limpiezas automáticamente entre huéspedes"
        );
    }
}