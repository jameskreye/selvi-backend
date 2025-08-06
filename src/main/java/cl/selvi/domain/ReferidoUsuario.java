package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "referido_usuario")
public class ReferidoUsuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long usuarioReferidorId; // Quien refiere
    private Long usuarioReferidoId; // Quien fue referido
    private String codigoReferido;
    
    @Enumerated(EnumType.STRING)
    private EstadoReferido estado = EstadoReferido.PENDIENTE;
    
    private Double bonusReferidor = 5000.0; // $5.000 para quien refiere
    private Double bonusReferido = 3000.0; // $3.000 para el nuevo usuario
    
    private LocalDateTime fechaReferido = LocalDateTime.now();
    private LocalDateTime fechaPrimerServicio;
    private LocalDateTime fechaBonusAplicado;
    
    private Long reservaActivadoraId; // Primera reserva que activa el bonus
    
    public enum EstadoReferido {
        PENDIENTE, // Usuario registrado pero no ha usado servicio
        ACTIVADO, // Usuario usó primer servicio
        BONUS_APLICADO, // Bonus ya fue aplicado
        EXPIRADO // Pasó tiempo límite sin usar servicio
    }
}