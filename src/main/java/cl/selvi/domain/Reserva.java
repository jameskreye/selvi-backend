package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "reservas")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    private String usuarioId;
    
    @NotBlank
    private String proveedorId;
    
    @NotBlank
    private String servicioId;
    
    private LocalDateTime fechaHoraServicio;
    private Integer duracionHoras;
    
    private String direccionServicio;
    private String comuna;
    private String notasCliente;
    @ElementCollection
    @CollectionTable(name = "reserva_imagenes")
    private List<String> imagenesCliente;
    
    private Double montoTotal;
    private Double comisionSelvi;
    private Double montoProveedor;
    
    @Enumerated(EnumType.STRING)
    private EstadoReserva estado = EstadoReserva.PENDIENTE;
    private String pagoId; // ID del pago en MercadoPago
    
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    private LocalDateTime fechaConfirmacion;
    private LocalDateTime fechaCompletado;
    
    // Sistema de Emergencias
    private boolean esEmergencia = false;
    private Double recargoPorEmergencia = 0.0; // 50% para emergencias
    
    // Sistema de Propinas
    private Double propina = 0.0;
    private boolean propinaSugerida = true; // 10% sugerido
    
    // Selvi Express
    private boolean esExpress = false;
    private LocalDateTime tiempoLimiteExpress;
    private Double recargoExpress = 0.0; // 100% para express
    
    // Recargos adicionales
    private Double recargoNocturno = 0.0;
    private Double recargoFinDeSemana = 0.0;
    private Double costoTraslado = 0.0;
    
    public enum EstadoReserva {
        PENDIENTE, CONFIRMADO, EN_PROGRESO, COMPLETADO, CANCELADO, CALIFICADO
    }
}