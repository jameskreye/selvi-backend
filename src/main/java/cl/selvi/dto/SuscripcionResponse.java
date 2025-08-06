package cl.selvi.dto;

import cl.selvi.domain.Suscripcion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SuscripcionResponse {
    private Suscripcion suscripcion;
    private String beneficios;
    private String proximoVencimiento;
    
    public static SuscripcionResponse crear(Suscripcion suscripcion) {
        String beneficios = suscripcion.getDescuento() * 100 + "% descuento, " + 
                           suscripcion.getServiciosIncluidos() + " servicios incluidos";
        
        return new SuscripcionResponse(
            suscripcion,
            beneficios,
            suscripcion.getFechaVencimiento().toString()
        );
    }
}