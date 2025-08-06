package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Entity
@Table(name = "proveedores")
public class Proveedor {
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
    private String foto;
    private String descripcion;
    
    @ElementCollection
    @CollectionTable(name = "proveedor_servicios")
    private List<String> serviciosOfrecidos;
    
    @ElementCollection
    @CollectionTable(name = "proveedor_precios_hora")
    @MapKeyColumn(name = "servicio")
    @Column(name = "precio")
    private Map<String, Double> preciosPorHora;
    
    @ElementCollection
    @CollectionTable(name = "proveedor_precios_fijos")
    @MapKeyColumn(name = "servicio")
    @Column(name = "precio")
    private Map<String, Double> preciosFijos;
    
    @ElementCollection
    @CollectionTable(name = "proveedor_zonas")
    private List<String> zonasDisponibles;
    
    @ElementCollection
    @CollectionTable(name = "proveedor_disponibilidad")
    @MapKeyColumn(name = "dia")
    @Column(name = "horas")
    private Map<String, String> disponibilidadHoraria;
    
    @ElementCollection
    @CollectionTable(name = "proveedor_historial")
    private List<String> historialTrabajos;
    private Double calificacionPromedio = 0.0;
    private Integer totalCalificaciones = 0;
    
    private LocalDateTime fechaRegistro = LocalDateTime.now();
    private boolean activo = true;
    private boolean verificado = false;
    
    // Sistema de Verificación
    private boolean cedulaVerificada = false;
    private boolean antecedentesVerificados = false;
    private LocalDateTime fechaVerificacion;
    
    // Geolocalización
    private Double latitud;
    private Double longitud;
    private Integer radioServicioKm = 10; // km por defecto
    
    // Disponibilidad específica
    private boolean disponibleFinDeSemana = true;
    private boolean disponibleFeriados = false;
    private Double recargoNocturno = 0.3; // 30% después 20:00
    private Double recargoFinDeSemana = 0.2; // 20% fines de semana
}