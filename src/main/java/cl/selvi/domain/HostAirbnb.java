package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "host_airbnb")
public class HostAirbnb {
    @Id
    private String id;
    
    private String usuarioId; // Usuario en sistema Selvi
    
    // Información del Host
    private String nombreHost;
    private String emailHost;
    private String telefonoHost;
    
    // Configuración general
    private boolean notificacionesActivas = true;
    private String zonaHoraria = "America/Santiago";
    
    @ElementCollection
    @CollectionTable(name = "host_listings")
    private List<String> airbnbListingIds; // IDs de todos sus listings
    
    private LocalDateTime fechaRegistro = LocalDateTime.now();
    private boolean activo = true;
}