package cl.selvi.dto.request;

import cl.selvi.domain.Suscripcion;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class SuscripcionCreateRequest {
    @NotNull(message = "Usuario ID es requerido")
    private String usuarioId;
    
    @NotNull(message = "Tipo de suscripción es requerido")
    private Suscripcion.TipoSuscripcion tipo;
}