package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "disponibilidad_proveedor")
public class DisponibilidadProveedor {
    @Id
    private String id;
    
    private String proveedorId;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private boolean disponible = true;
    private String motivo; // Razón si no está disponible
    
    @Enumerated(EnumType.STRING)
    private TipoDisponibilidad tipo = TipoDisponibilidad.NORMAL;
    
    public enum TipoDisponibilidad {
        NORMAL, BLOQUEADO, RESERVADO, VACACIONES
    }
}