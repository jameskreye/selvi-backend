package cl.selvi.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Data
public class ReservaCreateRequest {
    @NotNull(message = "Usuario ID es requerido")
    private Long usuarioId;
    
    private Long proveedorId;
    
    @NotNull(message = "Servicio ID es requerido")
    private Long servicioId;
    
    @NotNull(message = "Fecha y hora del servicio es requerida")
    @Future(message = "La fecha debe ser futura")
    private LocalDateTime fechaHoraServicio;
    
    @Positive(message = "Duración debe ser positiva")
    private Integer duracionHoras;
    
    @NotBlank(message = "Dirección del servicio es requerida")
    private String direccionServicio;
    
    @NotBlank(message = "Comuna es requerida")
    private String comuna;
    
    private String notasCliente;
    
    @NotNull(message = "Monto total es requerido")
    @Positive(message = "Monto debe ser positivo")
    private Double montoTotal;
    
    // Flags opcionales
    private boolean esEmergencia = false;
    private boolean esExpress = false;
    private boolean propinaSugerida = true;
}