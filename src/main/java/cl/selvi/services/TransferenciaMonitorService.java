package cl.selvi.services;

import cl.selvi.domain.PagoMercadoPago;
import cl.selvi.domain.Reserva;
import cl.selvi.repository.PagoMercadoPagoRepository;
import cl.selvi.repository.ReservaRepository;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.resources.payment.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransferenciaMonitorService {
    
    private final PagoMercadoPagoRepository pagoRepository;
    private final ReservaRepository reservaRepository;
    
    @Value("${mercadopago.access.token}")
    private String accessToken;
    
    /**
     * MONITOREO AUTOMÁTICO DE TRANSFERENCIAS PENDIENTES
     * - Ejecuta cada 30 minutos
     * - Consulta estado de transferencias en MercadoPago
     * - Confirma reservas cuando transferencia se aprueba
     * - Cancela reservas si transferencia expira (72h)
     */
    @Scheduled(fixedRate = 1800000) // Cada 30 minutos
    public void monitorearTransferenciasPendientes() {
        try {
            MercadoPagoConfig.setAccessToken(accessToken);
            
            // Buscar pagos pendientes por transferencia
            List<PagoMercadoPago> pagosPendientes = pagoRepository.findByEstado(PagoMercadoPago.EstadoPago.PENDIENTE);
            
            for (PagoMercadoPago pago : pagosPendientes) {
                if (pago.getPaymentId() != null) {
                    verificarEstadoTransferencia(pago);
                }
                
                // Cancelar si pasaron más de 72 horas (3 días)
                if (pago.getFechaCreacion().isBefore(LocalDateTime.now().minusHours(72))) {
                    cancelarTransferenciaExpirada(pago);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error monitoreando transferencias: " + e.getMessage());
        }
    }
    
    /**
     * VERIFICAR ESTADO DE TRANSFERENCIA EN MERCADOPAGO
     * - Consulta API de MercadoPago directamente
     * - Actualiza estado en base de datos
     * - Confirma reserva si transferencia aprobada
     */
    private void verificarEstadoTransferencia(PagoMercadoPago pago) {
        try {
            PaymentClient client = new PaymentClient();
            Payment payment = client.get(Long.parseLong(pago.getPaymentId()));
            
            String estadoMP = payment.getStatus();
            
            switch (estadoMP.toLowerCase()) {
                case "approved" -> {
                    // TRANSFERENCIA CONFIRMADA POR EL BANCO
                    pago.setEstado(PagoMercadoPago.EstadoPago.APROBADO);
                    pago.setFechaPago(LocalDateTime.now());
                    pago.setMetodoPago(PagoMercadoPago.MetodoPago.BANK_TRANSFER);
                    
                    // Confirmar reserva automáticamente
                    confirmarReservaPorTransferencia(pago);
                    
                    System.out.println("✅ Transferencia confirmada para reserva: " + pago.getReservaId());
                }
                case "rejected" -> {
                    // TRANSFERENCIA RECHAZADA POR EL BANCO
                    pago.setEstado(PagoMercadoPago.EstadoPago.RECHAZADO);
                    cancelarReservaPorPagoRechazado(pago);
                    
                    System.out.println("❌ Transferencia rechazada para reserva: " + pago.getReservaId());
                }
                case "cancelled" -> {
                    // TRANSFERENCIA CANCELADA POR EL USUARIO
                    pago.setEstado(PagoMercadoPago.EstadoPago.CANCELADO);
                    cancelarReservaPorPagoRechazado(pago);
                    
                    System.out.println("🚫 Transferencia cancelada para reserva: " + pago.getReservaId());
                }
                // "pending" -> Sigue esperando, no hacer nada
            }
            
            pagoRepository.save(pago);
            
        } catch (Exception e) {
            System.err.println("Error verificando transferencia " + pago.getPaymentId() + ": " + e.getMessage());
        }
    }
    
    /**
     * CONFIRMAR RESERVA CUANDO TRANSFERENCIA ES APROBADA
     * - Cambia estado de reserva a CONFIRMADO
     * - Notifica al proveedor (implementar)
     * - Envía confirmación al usuario (implementar)
     */
    private void confirmarReservaPorTransferencia(PagoMercadoPago pago) {
        try {
            Reserva reserva = reservaRepository.findById(pago.getReservaId()).orElse(null);
            if (reserva != null) {
                reserva.setEstado(Reserva.EstadoReserva.CONFIRMADO);
                reserva.setPagoId(pago.getPaymentId());
                reserva.setFechaConfirmacion(LocalDateTime.now());
                reservaRepository.save(reserva);
                
                // TODO: Enviar notificación al proveedor
                // TODO: Enviar confirmación por email al usuario
                
                System.out.println("🎉 Reserva " + reserva.getId() + " confirmada por transferencia");
            }
        } catch (Exception e) {
            System.err.println("Error confirmando reserva: " + e.getMessage());
        }
    }
    
    /**
     * CANCELAR RESERVA POR PAGO RECHAZADO O EXPIRADO
     * - Cambia estado a CANCELADO
     * - Libera disponibilidad del proveedor
     * - Notifica al usuario
     */
    private void cancelarReservaPorPagoRechazado(PagoMercadoPago pago) {
        try {
            Reserva reserva = reservaRepository.findById(pago.getReservaId()).orElse(null);
            if (reserva != null) {
                reserva.setEstado(Reserva.EstadoReserva.CANCELADO);
                reservaRepository.save(reserva);
                
                // TODO: Notificar al usuario sobre cancelación
                // TODO: Liberar horario del proveedor
                
                System.out.println("❌ Reserva " + reserva.getId() + " cancelada por pago rechazado");
            }
        } catch (Exception e) {
            System.err.println("Error cancelando reserva: " + e.getMessage());
        }
    }
    
    /**
     * CANCELAR TRANSFERENCIA EXPIRADA (72 HORAS)
     * - MercadoPago expira transferencias después de 3 días
     * - Cancelamos automáticamente para liberar recursos
     */
    private void cancelarTransferenciaExpirada(PagoMercadoPago pago) {
        pago.setEstado(PagoMercadoPago.EstadoPago.EXPIRADO);
        pagoRepository.save(pago);
        
        cancelarReservaPorPagoRechazado(pago);
        
        System.out.println("⏰ Transferencia expirada para reserva: " + pago.getReservaId());
    }
    
    /**
     * OBTENER ESTADÍSTICAS DE TRANSFERENCIAS
     * - Útil para dashboard administrativo
     */
    public TransferenciaStats obtenerEstadisticas() {
        List<PagoMercadoPago> transferencias = pagoRepository.findByMetodoPago(PagoMercadoPago.MetodoPago.BANK_TRANSFER);
        
        long pendientes = transferencias.stream().mapToLong(p -> p.getEstado() == PagoMercadoPago.EstadoPago.PENDIENTE ? 1 : 0).sum();
        long aprobadas = transferencias.stream().mapToLong(p -> p.getEstado() == PagoMercadoPago.EstadoPago.APROBADO ? 1 : 0).sum();
        long rechazadas = transferencias.stream().mapToLong(p -> p.getEstado() == PagoMercadoPago.EstadoPago.RECHAZADO ? 1 : 0).sum();
        
        return new TransferenciaStats(pendientes, aprobadas, rechazadas);
    }
    
    public record TransferenciaStats(long pendientes, long aprobadas, long rechazadas) {}
}