package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "airbnb_propiedades")
public class AirbnbPropiedad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long usuarioId; // Propietario del Airbnb (Host)
    
    // Información del Listing
    private String airbnbListingId; // ID único del listing en Airbnb
    private String nombre; // Nombre del listing
    private String direccion;
    private String comuna;
    private String codigoAcceso; // Código para ingresar al depto
    
    @Enumerated(EnumType.STRING)
    private TipoPropiedad tipo;
    
    private Integer habitaciones;
    private Integer banos;
    private Double metrosCuadrados;
    
    // Configuración de limpieza
    private Integer tiempoLimpiezaMinutos = 120; // 2 horas por defecto
    private Double precioLimpiezaBase = 25000.0; // $25.000 base
    
    // Configuración automática
    private boolean limpiezaAutomatica = true; // Programar limpieza automática
    private Integer horasAntesSiguienteHuesped = 4; // 4 horas antes del check-in
    
    // Integración iCal
    private String icalUrl; // URL del calendario iCal de Airbnb
    private String airbnbUrl; // URL pública del listing
    private LocalDateTime ultimaSincronizacion;
    private boolean sincronizacionActiva = true;
    
    // Instrucciones para el proveedor
    private String instruccionesAcceso; // Cómo ingresar al depto
    private String instruccionesLimpieza; // Qué limpiar específicamente
    private String contactoEmergencia; // Teléfono del host
    
    private LocalDateTime fechaRegistro = LocalDateTime.now();
    private boolean activa = true;
    
    public enum TipoPropiedad {
        DEPARTAMENTO,
        CASA,
        HABITACION_PRIVADA,
        HABITACION_COMPARTIDA,
        CASA_COMPLETA
    }
}