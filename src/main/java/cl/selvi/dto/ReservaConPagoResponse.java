package cl.selvi.dto;

import cl.selvi.domain.Reserva;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RESPUESTA PARA CREACIÓN DE RESERVA CON PAGO
 * - Incluye datos de la reserva y link de pago
 * - Información sobre validez del pago
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReservaConPagoResponse {
    private Reserva reserva;
    private String linkPago;
    private String validoHasta;
    private String instrucciones;
    
    public static ReservaConPagoResponse crear(Reserva reserva, String linkPago) {
        return new ReservaConPagoResponse(
            reserva,
            linkPago,
            "24 horas",
            "Completar pago para confirmar reserva"
        );
    }
}