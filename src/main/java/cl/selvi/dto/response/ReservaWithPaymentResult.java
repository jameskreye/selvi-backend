package cl.selvi.dto.response;

import cl.selvi.domain.Reserva;
import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class ReservaWithPaymentResult {
    private Reserva reserva;
    private String paymentLink;
    private String validUntil;
    private String instructions;
    
    public static ReservaWithPaymentResult create(Reserva reserva, String paymentLink) {
        return new ReservaWithPaymentResult(
            reserva,
            paymentLink,
            "24 horas",
            "Completar pago para confirmar reserva"
        );
    }
}