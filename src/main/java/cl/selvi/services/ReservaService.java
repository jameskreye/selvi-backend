package cl.selvi.services;

import cl.selvi.domain.*;
import cl.selvi.dto.response.ReservaWithPaymentResult;
import cl.selvi.exception.BusinessRuleException;
import cl.selvi.exception.ResourceNotFoundException;
import cl.selvi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaService {
    
    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProveedorRepository proveedorRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final GeolocationService geolocationService;
    private final ReferidoService referidoService;
    private final MercadoPagoService mercadoPagoService;
    
    private static final Double COMISION_SELVI = 0.20; // 20%  agregar en app.yml
    
    /**
     * CREACIÓN DE RESERVA CON CÁLCULOS AUTOMÁTICOS
     * - Aplica todos los recargos (express, emergencia, nocturno, fin de semana)
     * - Aplica descuentos (suscripción, créditos acumulados)
     * - Calcula comisión del 20% para Selvi
     * - Genera link de pago MercadoPago automáticamente
     * - Activa bonos de referido si corresponde
     */
    public ReservaWithPaymentResult crearReservaConPago(Reserva reserva) {
        // CALCULAR MONTO FINAL CON TODOS LOS RECARGOS Y DESCUENTOS
        calcularMontoFinal(reserva);
        
        // Estado inicial: PENDIENTE hasta que se pague
        reserva.setEstado(Reserva.EstadoReserva.PENDIENTE);
        
        Reserva savedReserva = reservaRepository.save(reserva);
        
        // GENERAR LINK DE PAGO MERCADOPAGO
        String linkPago = mercadoPagoService.crearPreferenciaPago(savedReserva.getId());
        
        // ACTIVAR BONUS DE REFERIDO SI ES PRIMER SERVICIO
        referidoService.activarBonusReferido(Long.parseLong(reserva.getUsuarioId()), savedReserva.getId());
        
        return ReservaWithPaymentResult.create(savedReserva, linkPago);
    }
    
    /**
     * CÁLCULO INTELIGENTE DE PRECIOS
     * - Monto base + recargos - descuentos = Monto final
     * - Comisión 20% para Selvi
     * - Proveedor recibe: Monto final - comisión + propina completa
     */
    private void calcularMontoFinal(Reserva reserva) {
        Double montoBase = reserva.getMontoTotal();
        Double montoFinal = montoBase;
        
        // RECARGO EMERGENCIA: +50% (Servicio urgente)
        if (reserva.isEsEmergencia()) {
            double recargo = montoBase * 0.5;
            reserva.setRecargoPorEmergencia(recargo);
            montoFinal += recargo;
        }
        
        // RECARGO EXPRESS: +100% (Servicio en 2 horas)
        if (reserva.isEsExpress()) {
            double recargo = montoBase * 1.0;
            reserva.setRecargoExpress(recargo);
            montoFinal += recargo;
        }
        
        // RECARGO NOCTURNO: +30% (Después de las 20:00)
        LocalTime horaServicio = reserva.getFechaHoraServicio().toLocalTime();
        if (horaServicio.isAfter(LocalTime.of(20, 0))) {
            double recargo = montoBase * 0.3;
            reserva.setRecargoNocturno(recargo);
            montoFinal += recargo;
        }
        
        // Recargo fin de semana (20%)
        int diaSemana = reserva.getFechaHoraServicio().getDayOfWeek().getValue();
        if (diaSemana >= 6) { // Sábado o domingo
            double recargo = montoBase * 0.2;
            reserva.setRecargoFinDeSemana(recargo);
            montoFinal += recargo;
        }
        
        // Costo de traslado entre comunas

        String comunaProveedor = "Santiago"; // Simplificado cambiar despues
        Double costoTraslado = geolocationService.calcularCostoTraslado(comunaProveedor, reserva.getComuna());
        reserva.setCostoTraslado(costoTraslado);
        montoFinal += costoTraslado;
        
        // DESCUENTO SUSCRIPCIÓN: 10-35% según plan
        Long usuarioId = Long.parseLong(reserva.getUsuarioId());
        Suscripcion suscripcion = suscripcionRepository.findByUsuarioIdAndActivaTrue(usuarioId).orElse(null);
        if (suscripcion != null) {
            double descuento = montoFinal * suscripcion.getDescuento();
            montoFinal -= descuento;
        }
        
        // Aplicar crédito acumulado del usuario
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario != null && usuario.getCreditoAcumulado() > 0) {
            double creditoAUsar = Math.min(usuario.getCreditoAcumulado(), montoFinal * 0.5); // Max 50% del total
            montoFinal -= creditoAUsar;
            usuario.setCreditoAcumulado(usuario.getCreditoAcumulado() - creditoAUsar);
            usuarioRepository.save(usuario);
        }
        
        // Propina sugerida (10%)
        if (reserva.isPropinaSugerida()) {
            reserva.setPropina(montoBase * 0.1);
        }
        
        reserva.setMontoTotal(montoFinal + reserva.getPropina());
        
        // CÁLCULO FINAL DE COMISIONES
        // Selvi: 20% del monto final
        // Proveedor: 80% del monto + propina completa
        Double comision = montoFinal * COMISION_SELVI;
        reserva.setComisionSelvi(comision);
        reserva.setMontoProveedor(montoFinal - comision + reserva.getPropina()); // Proveedor recibe propina completa
    }
    
    public Reserva confirmarReserva(Long reservaId, String proveedorId) {
        Reserva reserva = reservaRepository.findById(reservaId)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva", reservaId));
        
        if (!reserva.getProveedorId().equals(proveedorId)) {
            throw new BusinessRuleException("Proveedor: " + proveedorId + " no esta autorizado");
        }
        
        reserva.setEstado(Reserva.EstadoReserva.CONFIRMADO);
        reserva.setFechaConfirmacion(LocalDateTime.now());
        
        return reservaRepository.save(reserva);
    }
    
    public Reserva completarReserva(Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva", reservaId));
        
        reserva.setEstado(Reserva.EstadoReserva.COMPLETADO);
        reserva.setFechaCompletado(LocalDateTime.now());
        
        return reservaRepository.save(reserva);
    }
    
    public List<Reserva> obtenerReservasUsuario(String usuarioId) {
        return reservaRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }
    
    public List<Reserva> obtenerReservasProveedor(String proveedorId) {
        return reservaRepository.findByProveedorIdOrderByFechaCreacionDesc(proveedorId);
    }
    
    public List<Reserva> obtenerSolicitudesPendientes(String proveedorId) {
        return reservaRepository.findByProveedorIdAndEstado(proveedorId, Reserva.EstadoReserva.PENDIENTE);
    }
}