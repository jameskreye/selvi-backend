package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    private String nombre;
    
    @Email
    @Column(unique = true)
    private String email;
    
    @NotBlank
    private String password;
    
    private String telefono;
    private String direccion;
    private String comuna;
    private String region;
    
    @ElementCollection
    @CollectionTable(name = "usuario_historial_reservas")
    private List<String> historialReservas;
    private Double calificacionPromedio = 0.0;
    private Integer totalCalificaciones = 0;
    
    private LocalDateTime fechaRegistro = LocalDateTime.now();
    private boolean activo = true;
    
    // Sistema de Referencias
    private String codigoReferido; // Código que usó al registrarse
    private String miCodigoReferido; // Su código personal
    private Integer referidosExitosos = 0;
    private Double creditoAcumulado = 0.0;
    
    // Suscripciones
    private boolean tieneSuscripcion = false;
    private Double descuentoSuscripcion = 0.0;
}