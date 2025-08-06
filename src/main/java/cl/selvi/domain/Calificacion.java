package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "calificaciones")
public class Calificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    private String reservaId;
    
    @NotBlank
    private String calificadorId; // quien califica
    
    @NotBlank
    private String calificadoId; // quien recibe la calificación
    
    @Enumerated(EnumType.STRING)
    private TipoCalificador tipoCalificador;
    
    @Min(1)
    @Max(5)
    private Integer puntuacion;
    
    private String comentario;
    
    private LocalDateTime fechaCalificacion = LocalDateTime.now();
    
    public enum TipoCalificador {
        USUARIO, PROVEEDOR
    }
}