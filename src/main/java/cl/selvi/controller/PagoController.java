package cl.selvi.controller;

import cl.selvi.domain.PagoMercadoPago;
import cl.selvi.dto.ApiResponse;
import cl.selvi.dto.PagoResponse;
import cl.selvi.dto.TransferenciaStatsResponse;
import cl.selvi.services.MercadoPagoService;
import cl.selvi.services.TransferenciaMonitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PagoController {
    
    private final MercadoPagoService mercadoPagoService;
    private final TransferenciaMonitorService transferenciaService;
    
    /**
     * CREAR PAGO CON MERCADOPAGO - TARJETAS Y TRANSFERENCIAS
     * - Genera link de pago para la reserva
     * - Acepta: tarjetas de crédito, débito y transferencias bancarias
     * - NO acepta: efectivo, cajeros, billeteras digitales
     * - Usuario es redirigido a MercadoPago
     * - Pago válido por 24 horas
     */
    @PostMapping("/crear")
    public ResponseEntity<ApiResponse<PagoResponse>> crearPago(@RequestBody Map<String, Object> request) {
        try {
            Long reservaId = Long.parseLong(request.get("reservaId").toString());
            
            String linkPago = mercadoPagoService.crearPreferenciaPago(reservaId);
            PagoResponse response = PagoResponse.crearPago(linkPago);
            
            return ResponseEntity.ok(ApiResponse.success("Link de pago generado", response));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * WEBHOOK MERCADOPAGO
     * - Recibe notificaciones automáticas de MercadoPago
     * - Actualiza estado del pago en tiempo real
     * - Confirma reserva si pago aprobado
     */
    @PostMapping("/webhook")
    public ResponseEntity<?> webhookMercadoPago(@RequestBody Map<String, Object> notification) {
        try {
            // MercadoPago envía diferentes tipos de notificaciones
            String type = notification.get("type").toString();
            
            if ("payment".equals(type)) {
                Map<String, Object> data = (Map<String, Object>) notification.get("data");
                String paymentId = data.get("id").toString();
                
                // Aquí deberías consultar la API de MercadoPago para obtener el estado
                // Por simplicidad, asumimos que viene en la notificación
                String status = "approved"; // En producción, consultar API
                
                mercadoPagoService.procesarWebhook(paymentId, status);
                
                return ResponseEntity.ok(Map.of("status", "processed"));
            }
            
            return ResponseEntity.ok(Map.of("status", "ignored"));
            
        } catch (Exception e) {
            System.err.println("Error en webhook: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * CONSULTAR ESTADO DE PAGO
     * - Verifica estado actual del pago
     * - Útil para frontend y verificaciones
     */
    @GetMapping("/estado/{reservaId}")
    public ResponseEntity<?> consultarEstadoPago(@PathVariable Long reservaId) {
        try {
            PagoMercadoPago pago = mercadoPagoService.obtenerEstadoPago(reservaId);
            
            return ResponseEntity.ok(Map.of(
                "estado", pago.getEstado(),
                "montoTotal", pago.getMontoTotal(),
                "fechaPago", pago.getFechaPago(),
                "metodoPago", pago.getMetodoPago(),
                "paymentId", pago.getPaymentId()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * PÁGINAS DE RETORNO MERCADOPAGO
     * - Usuario es redirigido aquí después del pago
     * - Mostrar resultado del pago
     */
    @GetMapping("/exitoso")
    public ResponseEntity<?> pagoExitoso(@RequestParam Long reservaId) {
        return ResponseEntity.ok(Map.of(
            "mensaje", "¡Pago exitoso! Tu reserva ha sido confirmada",
            "reservaId", reservaId,
            "siguientePaso", "Espera la confirmación del proveedor"
        ));
    }
    
    @GetMapping("/fallido")
    public ResponseEntity<?> pagoFallido(@RequestParam Long reservaId) {
        return ResponseEntity.ok(Map.of(
            "mensaje", "Pago rechazado. Intenta con otro método de pago",
            "reservaId", reservaId,
            "accion", "Crear nuevo link de pago"
        ));
    }
    
    @GetMapping("/pendiente")
    public ResponseEntity<?> pagoPendiente(@RequestParam Long reservaId) {
        return ResponseEntity.ok(Map.of(
            "mensaje", "Pago pendiente. Te notificaremos cuando se confirme",
            "reservaId", reservaId,
            "tiempo", "Puede tomar hasta 48 horas"
        ));
    }
    
    /**
     * MONITOREAR TRANSFERENCIAS MANUALMENTE
     * - Fuerza verificación de transferencias pendientes
     * - Útil para testing o verificaciones urgentes
     */
    @PostMapping("/verificar-transferencias")
    public ResponseEntity<?> verificarTransferencias() {
        try {
            transferenciaService.monitorearTransferenciasPendientes();
            return ResponseEntity.ok(Map.of("mensaje", "Verificación de transferencias ejecutada"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * ESTADÍSTICAS DE TRANSFERENCIAS
     * - Muestra estado actual de todas las transferencias
     * - Útil para dashboard administrativo
     */
    @GetMapping("/stats-transferencias")
    public ResponseEntity<?> estadisticasTransferencias() {
        try {
            TransferenciaMonitorService.TransferenciaStats stats = transferenciaService.obtenerEstadisticas();
            return ResponseEntity.ok(Map.of(
                "pendientes", stats.pendientes(),
                "aprobadas", stats.aprobadas(),
                "rechazadas", stats.rechazadas(),
                "total", stats.pendientes() + stats.aprobadas() + stats.rechazadas()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}