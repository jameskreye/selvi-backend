package cl.selvi.services;

import cl.selvi.domain.PagoMercadoPago;
import cl.selvi.domain.Reserva;
import cl.selvi.domain.Usuario;
import cl.selvi.exception.PaymentException;
import cl.selvi.exception.ResourceNotFoundException;
import cl.selvi.repository.PagoMercadoPagoRepository;
import cl.selvi.repository.ReservaRepository;
import cl.selvi.repository.UsuarioRepository;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.*;
import com.mercadopago.client.preference.PreferencePaymentMethodsRequest;
import com.mercadopago.client.preference.PreferencePaymentTypeRequest;
import com.mercadopago.resources.preference.Preference;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MercadoPagoService {
    
    private final PagoMercadoPagoRepository pagoRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    
    @Value("${mercadopago.access.token}")
    private String accessToken;
    
    @Value("${mercadopago.success.url}")
    private String successUrl;
    
    @Value("${mercadopago.failure.url}")
    private String failureUrl;
    
    @Value("${mercadopago.pending.url}")
    private String pendingUrl;
    
    /**
     * CREAR PREFERENCIA DE PAGO MERCADOPAGO
     * - Genera link de pago para la reserva
     * - Acepta: tarjetas de crédito, débito y transferencias bancarias
     * - Excluye: efectivo, cajeros, billeteras digitales
     * - Configura URLs de retorno (éxito, fallo, pendiente)
     * - Calcula comisiones automáticamente
     * - Válido por 24 horas
     */
    public String crearPreferenciaPago(Long reservaId) {
        try {
            // Configurar MercadoPago
            MercadoPagoConfig.setAccessToken(accessToken);
            
            Reserva reserva = reservaRepository.findById(reservaId)
                    .orElseThrow(() -> new ResourceNotFoundException("Reserva", reservaId));
            
            Usuario usuario = usuarioRepository.findById(Long.parseLong(reserva.getUsuarioId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario", Long.parseLong(reserva.getUsuarioId())));
            
            // CREAR ITEM DE PAGO
            PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                    .id("SELVI_" + reservaId)
                    .title("Servicio Selvi - " + reserva.getNotasCliente())
                    .description("Pago por servicio de limpieza/cuidado")
                    .pictureUrl("https://selvi.cl/logo.png")
                    .categoryId("services")
                    .quantity(1)
                    .currencyId("CLP") // Pesos chilenos
                    .unitPrice(BigDecimal.valueOf(reserva.getMontoTotal()))
                    .build();
            
            List<PreferenceItemRequest> items = new ArrayList<>();
            items.add(itemRequest);
            
            // CONFIGURAR URLs DE RETORNO
            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success(successUrl + "?reservaId=" + reservaId)
                    .failure(failureUrl + "?reservaId=" + reservaId)
                    .pending(pendingUrl + "?reservaId=" + reservaId)
                    .build();
            
            // CREAR PREFERENCIA - SOLO TARJETAS
            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .items(items)
                    .backUrls(backUrls)
                    .autoReturn("approved") // Retorno automático si aprobado
                    .externalReference("RESERVA_" + reservaId)
                    .notificationUrl("https://selvi.cl/api/pagos/webhook") // Webhook
                    .expires(true)
                    .expirationDateFrom(OffsetDateTime.now())
                    .expirationDateTo(OffsetDateTime.now().plusHours(24)) // Expira en 24h
                    // RESTRICCIÓN: TARJETAS Y TRANSFERENCIAS SOLAMENTE
                    .paymentMethods(PreferencePaymentMethodsRequest.builder()
                        .excludedPaymentTypes(List.of(
                            PreferencePaymentTypeRequest.builder().id("ticket").build(), // Sin efectivo
                            PreferencePaymentTypeRequest.builder().id("atm").build() // Sin cajeros
                        ))
                        .installments(12) // Máximo 12 cuotas
                        .defaultInstallments(1) // Por defecto 1 cuota
                        .build())
                    .build();
            
            PreferenceClient client = new PreferenceClient();
            Preference preference = client.create(preferenceRequest);
            
            // GUARDAR PAGO EN BD
            PagoMercadoPago pago = new PagoMercadoPago();
            pago.setReservaId(reservaId);
            pago.setUsuarioId(Long.parseLong(reserva.getUsuarioId()));
            pago.setPreferenceId(preference.getId());
            pago.setMontoTotal(reserva.getMontoTotal());
            pago.setComisionSelvi(reserva.getComisionSelvi());
            pago.setMontoProveedor(reserva.getMontoProveedor());
            pago.setEmailPagador(usuario.getEmail());
            pago.setNombrePagador(usuario.getNombre());
            pago.setTelefonoPagador(usuario.getTelefono());
            pago.setDescripcion("Pago servicio Selvi - Reserva #" + reservaId);
            pago.setExternalReference("RESERVA_" + reservaId);
            pago.setFechaVencimiento(LocalDateTime.now().plusHours(24));
            
            // Calcular comisión MercadoPago (2.9% + $30 CLP aprox)
            Double comisionMP = (reserva.getMontoTotal() * 0.029) + 30;
            pago.setComisionMercadoPago(comisionMP);
            
            pagoRepository.save(pago);
            
            // RETORNAR URL DE PAGO
            return preference.getInitPoint(); // URL para redirigir al usuario
            
        } catch (Exception e) {
            throw new PaymentException("Error creando preferencia MercadoPago", e);
        }
    }
    
    /**
     * PROCESAR NOTIFICACIÓN WEBHOOK DE MERCADOPAGO
     * - Recibe notificaciones de cambios de estado
     * - Actualiza estado del pago en BD
     * - Confirma reserva si pago aprobado
     * - Maneja transferencias pendientes automáticamente
     */
    public void procesarWebhook(String paymentId, String status) {
        try {
            PagoMercadoPago pago = pagoRepository.findByPaymentId(paymentId)
                    .orElse(null);
            
            if (pago == null) {
                // Buscar por preference si no existe payment
                System.out.println("Pago no encontrado para paymentId: " + paymentId);
                return;
            }
            
            // ACTUALIZAR ESTADO SEGÚN MERCADOPAGO
            PagoMercadoPago.EstadoPago nuevoEstado = switch (status.toLowerCase()) {
                case "approved" -> PagoMercadoPago.EstadoPago.APROBADO;
                case "rejected" -> PagoMercadoPago.EstadoPago.RECHAZADO;
                case "cancelled" -> PagoMercadoPago.EstadoPago.CANCELADO;
                case "refunded" -> PagoMercadoPago.EstadoPago.REEMBOLSADO;
                default -> PagoMercadoPago.EstadoPago.PENDIENTE;
            };
            
            pago.setEstado(nuevoEstado);
            pago.setPaymentId(paymentId);
            
            if (nuevoEstado == PagoMercadoPago.EstadoPago.APROBADO) {
                pago.setFechaPago(LocalDateTime.now());
                
                // CONFIRMAR RESERVA AUTOMÁTICAMENTE
                Reserva reserva = reservaRepository.findById(pago.getReservaId())
                        .orElse(null);
                if (reserva != null) {
                    reserva.setEstado(Reserva.EstadoReserva.CONFIRMADO);
                    reserva.setPagoId(paymentId);
                    reserva.setFechaConfirmacion(LocalDateTime.now());
                    reservaRepository.save(reserva);
                    
                    System.out.println("✅ Pago confirmado - Reserva " + reserva.getId() + " activada");
                }
            } else if (nuevoEstado == PagoMercadoPago.EstadoPago.PENDIENTE) {
                // TRANSFERENCIA PENDIENTE - Esperar confirmación bancaria
                System.out.println("⏳ Transferencia pendiente - Reserva " + pago.getReservaId() + " esperando confirmación");
            }
            
            pagoRepository.save(pago);
            
        } catch (Exception e) {
            System.err.println("Error procesando webhook MercadoPago: " + e.getMessage());
        }
    }
    
    /**
     * OBTENER ESTADO DE PAGO
     * - Consulta estado actual del pago
     * - Útil para verificaciones manuales
     */
    public PagoMercadoPago obtenerEstadoPago(Long reservaId) {
        return pagoRepository.findByReservaId(reservaId)
                .orElseThrow(() -> new ResourceNotFoundException("Pago para reserva", reservaId));
    }
}