package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "verificacion_proveedor")
public class VerificacionProveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long proveedorId;
    
    @Enumerated(EnumType.STRING)
    private TipoVerificacion tipo;
    
    @Enumerated(EnumType.STRING)
    private EstadoVerificacion estado = EstadoVerificacion.PENDIENTE;
    
    private String documentoUrl;
    private String observaciones;
    
    private LocalDateTime fechaSolicitud = LocalDateTime.now();
    private LocalDateTime fechaVerificacion;
    private String verificadoPor; // Admin que verificó
    
    public enum TipoVerificacion {
        CEDULA_IDENTIDAD,
        ANTECEDENTES_COMERCIALES,
        ANTECEDENTES_PENALES,
        REFERENCIAS_LABORALES,
        CERTIFICADO_ESTUDIOS
    }
    
    public enum EstadoVerificacion {
        PENDIENTE,
        EN_REVISION,
        APROBADO,
        RECHAZADO,
        REQUIERE_DOCUMENTOS_ADICIONALES
    }
}