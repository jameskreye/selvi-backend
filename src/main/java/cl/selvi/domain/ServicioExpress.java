package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "servicio_express")
public class ServicioExpress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long reservaId;
    private LocalDateTime tiempoLimite; // 2 horas máximo
    private Double recargoExpress = 1.0; // 100% recargo
    
    @Enumerated(EnumType.STRING)
    private EstadoExpress estado = EstadoExpress.BUSCANDO_PROVEEDOR;
    
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    private LocalDateTime fechaAsignacion;
    private LocalDateTime fechaCompletado;
    
    private String motivoUrgencia;
    private Integer intentosAsignacion = 0;
    
    public enum EstadoExpress {
        BUSCANDO_PROVEEDOR,
        PROVEEDOR_ASIGNADO,
        EN_CAMINO,
        COMPLETADO,
        FALLIDO_SIN_PROVEEDOR
    }
}