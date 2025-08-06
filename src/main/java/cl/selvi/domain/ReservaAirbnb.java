package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "reserva_airbnb")
public class ReservaAirbnb {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long propiedadId;
    private Long reservaLimpiezaId; // FK a Reserva
    
    // Datos del huésped
    private String nombreHuesped;
    private LocalDateTime checkOut;
    private LocalDateTime checkIn; // Siguiente huésped
    
    // Programación automática
    private LocalDateTime horaLimpiezaProgramada;
    private boolean limpiezaAutomatica = true;
    
    @Enumerated(EnumType.STRING)
    private EstadoLimpiezaAirbnb estado = EstadoLimpiezaAirbnb.PROGRAMADA;
    
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    
    public enum EstadoLimpiezaAirbnb {
        PROGRAMADA,
        PROVEEDOR_ASIGNADO,
        EN_PROGRESO,
        COMPLETADA,
        CANCELADA
    }
}