package cl.selvi.dto;

import cl.selvi.domain.PagoMercadoPago;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * RESPUESTA PARA OPERACIONES DE PAGO
 * - Estado del pago y detalles relevantes
 * - Información para el usuario
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PagoResponse {
    private String linkPago;
    private String estado;
    private Double montoTotal;
    private LocalDateTime fechaPago;
    private String metodoPago;
    private String paymentId;
    private String instrucciones;
    
    public static PagoResponse crearPago(String linkPago) {
        return new PagoResponse(
            linkPago,
            "PENDIENTE",
            null,
            null,
            null,
            null,
            "Redirigir usuario a este link para pagar"
        );
    }
    
    public static PagoResponse estadoPago(PagoMercadoPago pago) {
        return new PagoResponse(
            null,
            pago.getEstado().toString(),
            pago.getMontoTotal(),
            pago.getFechaPago(),
            pago.getMetodoPago() != null ? pago.getMetodoPago().toString() : null,
            pago.getPaymentId(),
            null
        );
    }
}