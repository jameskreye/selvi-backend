package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "suscripciones")
public class Suscripcion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long usuarioId;
    
    @Enumerated(EnumType.STRING)
    private TipoSuscripcion tipo;
    
    private Double descuento; // 10-20%
    private boolean activa = true;
    
    private LocalDateTime fechaInicio = LocalDateTime.now();
    private LocalDateTime fechaVencimiento;
    private LocalDateTime proximoServicio;
    
    private Integer serviciosIncluidos;
    private Integer serviciosUsados = 0;
    
    private Double montoMensual;
    
    public enum TipoSuscripcion {
        // PLANES USUARIOS REGULARES
        SEMANAL(0.10, 4),    // 10% descuento, 4 servicios/mes - Familias activas
        QUINCENAL(0.15, 2),  // 15% descuento, 2 servicios/mes - Uso moderado
        MENSUAL(0.20, 1),    // 20% descuento, 1 servicio/mes - Uso ocasional
        
        // PLANES AIRBNB (Mayor volumen = Mayor descuento)
        AIRBNB_BASICO(0.25, 8),      // 25% desc, 8 limpiezas/mes - 1-2 propiedades
        AIRBNB_PREMIUM(0.30, 15),    // 30% desc, 15 limpiezas/mes - 3-5 propiedades  
        AIRBNB_ENTERPRISE(0.35, 30); // 35% desc, 30+ limpiezas/mes - 6+ propiedades
        
        private final double descuentoBase;
        private final int serviciosPorMes;
        
        TipoSuscripcion(double descuentoBase, int serviciosPorMes) {
            this.descuentoBase = descuentoBase;
            this.serviciosPorMes = serviciosPorMes;
        }
        
        public double getDescuentoBase() { return descuentoBase; }
        public int getServiciosPorMes() { return serviciosPorMes; }
    }
}