package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "evento_calendario")
public class EventoCalendario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long propiedadId;
    private String eventoId; // ID único del evento en iCal
    
    private String titulo;
    private String descripcion;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    
    @Enumerated(EnumType.STRING)
    private TipoEvento tipo;
    
    private String nombreHuesped;
    private boolean limpiezaProgramada = false;
    private Long reservaLimpiezaId;
    
    private LocalDateTime fechaSincronizacion = LocalDateTime.now();
    
    public enum TipoEvento {
        RESERVA_CONFIRMADA,
        BLOQUEO_MANUAL,
        MANTENIMIENTO,
        DISPONIBLE
    }
}