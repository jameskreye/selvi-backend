package cl.selvi.controller;

import cl.selvi.domain.PagoMercadoPago;
import cl.selvi.dto.SelviApiResponse;
import cl.selvi.dto.PagoResponse;
import cl.selvi.services.MercadoPagoService;
import cl.selvi.services.TransferenciaMonitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Pagos MercadoPago", description = "Procesamiento de pagos con tarjetas y transferencias bancarias (20% comisión)")
public class PagoController {
    
    private final MercadoPagoService mercadoPagoService;
    private final TransferenciaMonitorService transferenciaService;
    
    @PostMapping("/crear")
    @Operation(
        summary = "Crear link de pago MercadoPago",
        description = "Genera link de pago para una reserva. Acepta tarjetas de crédito/débito y transferencias bancarias. " +
                     "Comisión automática del 20%. Válido por 24 horas."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Link de pago generado exitosamente",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SelviApiResponse.class),
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Link de pago generado\", \"data\": {\"paymentLink\": \"https://mercadopago.com/pay/...\", \"expiresIn\": \"24 horas\"}}"))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Error en la generación del pago",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"success\": false, \"message\": \"Reserva no encontrada\"}")))
    })
    public ResponseEntity<SelviApiResponse<PagoResponse>> crearPago(@RequestBody Map<String, Object> request) {
        try {
            String reservaId = request.get("reservaId").toString();
            
            String linkPago = mercadoPagoService.crearPreferenciaPago(reservaId);
            PagoResponse response = PagoResponse.crearPago(linkPago);
            
            return ResponseEntity.ok(SelviApiResponse.success("Link de pago generado", response));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(SelviApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/webhook")
    @Operation(
        summary = "Webhook MercadoPago",
        description = "Recibe notificaciones automáticas de MercadoPago sobre cambios de estado de pagos. " +
                     "Confirma reservas automáticamente cuando el pago es aprobado."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Notificación procesada",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\": \"processed\"}"))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Error procesando webhook")
    })
    public ResponseEntity<?> webhookMercadoPago(@RequestBody Map<String, Object> notification) {
        try {
            String type = notification.get("type").toString();
            
            if ("payment".equals(type)) {
                Map<String, Object> data = (Map<String, Object>) notification.get("data");
                String paymentId = data.get("id").toString();
                
                String status = "approved";
                
                mercadoPagoService.procesarWebhook(paymentId, status);
                
                return ResponseEntity.ok(Map.of("status", "processed"));
            }
            
            return ResponseEntity.ok(Map.of("status", "ignored"));
            
        } catch (Exception e) {
            System.err.println("Error en webhook: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/estado/{reservaId}")
    @Operation(
        summary = "Consultar estado de pago",
        description = "Verifica el estado actual del pago de una reserva específica."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estado de pago obtenido",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"estado\": \"APROBADO\", \"montoTotal\": 24000, \"metodoPago\": \"CREDIT_CARD\", \"fechaPago\": \"2024-01-15T10:30:00\"}"))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Reserva no encontrada")
    })
    public ResponseEntity<?> consultarEstadoPago(
        @Parameter(description = "ID de la reserva", required = true) @PathVariable String reservaId) {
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
    
    @GetMapping("/exitoso")
    @Operation(
        summary = "Página de pago exitoso",
        description = "Página de retorno cuando el pago es exitoso. Usuario es redirigido aquí desde MercadoPago."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pago exitoso confirmado",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"mensaje\": \"¡Pago exitoso! Tu reserva ha sido confirmada\", \"reservaId\": 123, \"siguientePaso\": \"Espera la confirmación del proveedor\"}")))    
    })
    public ResponseEntity<?> pagoExitoso(
        @Parameter(description = "ID de la reserva", required = true) @RequestParam Long reservaId) {
        return ResponseEntity.ok(Map.of(
            "mensaje", "¡Pago exitoso! Tu reserva ha sido confirmada",
            "reservaId", reservaId,
            "siguientePaso", "Espera la confirmación del proveedor"
        ));
    }
    
    @GetMapping("/fallido")
    @Operation(
        summary = "Página de pago fallido",
        description = "Página de retorno cuando el pago es rechazado."
    )
    public ResponseEntity<?> pagoFallido(
        @Parameter(description = "ID de la reserva", required = true) @RequestParam Long reservaId) {
        return ResponseEntity.ok(Map.of(
            "mensaje", "Pago rechazado. Intenta con otro método de pago",
            "reservaId", reservaId,
            "accion", "Crear nuevo link de pago"
        ));
    }
    
    @PostMapping("/verificar-transferencias")
    @Operation(
        summary = "Verificar transferencias pendientes",
        description = "Fuerza la verificación manual de transferencias bancarias pendientes."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Verificación ejecutada"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autorizado - Token requerido")
    })
    public ResponseEntity<?> verificarTransferencias() {
        try {
            transferenciaService.monitorearTransferenciasPendientes();
            return ResponseEntity.ok(Map.of("mensaje", "Verificación de transferencias ejecutada"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}