package cl.selvi.domain;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "pago_mercadopago")
public class PagoMercadoPago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long reservaId;
    private Long usuarioId;
    
    // DATOS DE MERCADOPAGO
    private String mercadoPagoId; // ID del pago en MercadoPago
    private String preferenceId; // ID de la preferencia de pago
    private String paymentId; // ID del payment cuando se completa
    
    @Enumerated(EnumType.STRING)
    private EstadoPago estado = EstadoPago.PENDIENTE;
    
    @Enumerated(EnumType.STRING)
    private MetodoPago metodoPago;
    
    // MONTOS EN PESOS CHILENOS
    private Double montoTotal;
    private Double comisionMercadoPago; // ~2.9% + $30 CLP
    private Double comisionSelvi; // 20%
    private Double montoProveedor;
    
    // DATOS DEL PAGADOR
    private String emailPagador;
    private String nombrePagador;
    private String telefonoPagador;
    
    // TIMESTAMPS
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    private LocalDateTime fechaPago;
    private LocalDateTime fechaVencimiento;
    
    // DATOS ADICIONALES
    private String descripcion;
    private String notificationUrl;
    private String externalReference; // Referencia externa (reservaId)
    
    public enum EstadoPago {
        PENDIENTE,      // Pago creado, esperando
        APROBADO,       // Pago exitoso
        RECHAZADO,      // Pago rechazado
        CANCELADO,      // Pago cancelado
        REEMBOLSADO,    // Pago reembolsado
        EXPIRADO        // Pago expirado
    }
    
    public enum MetodoPago {
        CREDIT_CARD,    // Tarjeta de crédito
        DEBIT_CARD,     // Tarjeta de débito
        BANK_TRANSFER   // Transferencia bancaria
        // NO soportamos: efectivo, billeteras digitales
    }
}