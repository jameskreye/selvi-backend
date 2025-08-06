package cl.selvi.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

@Data
public class CrearServicioExpressRequest {
    @NotNull(message = "reservaId es requerido")
    private Long reservaId;

    @NotBlank(message = "motivoUrgencia es requerido")
    private String motivoUrgencia;
}

