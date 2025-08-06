package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "servicios")
public class Servicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    private String nombre;
    
    private String descripcion;
    @Enumerated(EnumType.STRING)
    private CategoriaServicio categoria;
    
    @Enumerated(EnumType.STRING)
    private TipoPrecio tipoPrecio;
    
    private Double precioBase;
    private String unidad; // "hora", "casa", "habitacion", etc.
    
    @ElementCollection
    @CollectionTable(name = "servicio_imagenes")
    private List<String> imagenes;
    private boolean activo = true;
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    
    public enum CategoriaServicio {
        LIMPIEZA, BABYSITTING, JARDINERIA
    }
    
    public enum TipoPrecio {
        POR_HORA, PRECIO_FIJO
    }
}