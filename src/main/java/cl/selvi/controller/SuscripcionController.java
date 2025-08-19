package cl.selvi.controller;

import cl.selvi.domain.Suscripcion;
import cl.selvi.dto.SelviApiResponse;
import cl.selvi.dto.SuscripcionResponse;
import cl.selvi.dto.request.SuscripcionCreateRequest;
import cl.selvi.exception.BusinessRuleException;
import cl.selvi.exception.ResourceNotFoundException;
import cl.selvi.repository.SuscripcionRepository;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.Optional;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/suscripciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Suscripciones", description = "Planes de suscripción con descuentos: Semanal, Quincenal, Mensual y planes Airbnb")
public class SuscripcionController {
    
    private final SuscripcionRepository suscripcionRepository;
    
    @PostMapping("/crear")
    @Operation(
        summary = "Crear nueva suscripción",
        description = "Crea una suscripción para obtener descuentos en servicios. Tipos disponibles:\n" +
                     "- SEMANAL: 15% descuento, 4 servicios/mes\n" +
                     "- QUINCENAL: 20% descuento, 8 servicios/mes\n" +
                     "- MENSUAL: 25% descuento, 12 servicios/mes\n" +
                     "- AIRBNB_BASICO: 10% descuento, limpieza Airbnb\n" +
                     "- AIRBNB_PREMIUM: 15% descuento, limpieza + mantenimiento\n" +
                     "- AIRBNB_ENTERPRISE: 20% descuento, servicio completo"
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Suscripción creada exitosamente",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SelviApiResponse.class),
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Suscripción creada exitosamente\", \"data\": {\"id\": \"sub-123\", \"tipo\": \"MENSUAL\", \"descuento\": 25, \"serviciosIncluidos\": 12, \"montoMensual\": 600000}}"))),
        @ApiResponse(responseCode = "400", description = "Error: usuario ya tiene suscripción activa",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"success\": false, \"message\": \"Usuario ya tiene suscripción activa\"}"))),
        @ApiResponse(responseCode = "401", description = "No autorizado - Token requerido")
    })
    public ResponseEntity<SelviApiResponse<SuscripcionResponse>> crearSuscripcion(@Valid @RequestBody SuscripcionCreateRequest request) {
        if (suscripcionRepository.existsByUsuarioIdAndActivaTrue(request.getUsuarioId())) {
            throw new BusinessRuleException("Usuario ya tiene suscripción activa");
        }
        
        Suscripcion suscripcion = new Suscripcion();
        suscripcion.setUsuarioId(request.getUsuarioId());
        suscripcion.setTipo(request.getTipo());
        suscripcion.setDescuento(request.getTipo().getDescuentoBase());
        suscripcion.setServiciosIncluidos(request.getTipo().getServiciosPorMes());
        
        LocalDateTime vencimiento = switch (request.getTipo()) {
            case SEMANAL -> LocalDateTime.now().plusWeeks(1);
            case QUINCENAL -> LocalDateTime.now().plusWeeks(2);
            default -> LocalDateTime.now().plusMonths(1);
        };
        suscripcion.setFechaVencimiento(vencimiento);
        
        Double montoBase = switch (request.getTipo()) {
            case SEMANAL, QUINCENAL, MENSUAL -> 50000.0; // move these values in app.yaml
            case AIRBNB_BASICO -> 35000.0;
            case AIRBNB_PREMIUM -> 32000.0;
            case AIRBNB_ENTERPRISE -> 28000.0;
        };
        suscripcion.setMontoMensual(montoBase * request.getTipo().getServiciosPorMes());
        
        Suscripcion saved = suscripcionRepository.save(suscripcion);
        SuscripcionResponse response = SuscripcionResponse.crear(saved);
        
        return ResponseEntity.ok(SelviApiResponse.success("Suscripción creada exitosamente", response));
    }
    
    @GetMapping("/usuario/{usuarioId}")
    @Operation(
        summary = "Obtener suscripción del usuario",
        description = "Obtiene la suscripción activa de un usuario específico con detalles de descuentos y servicios incluidos."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Suscripción encontrada o usuario sin suscripción",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SelviApiResponse.class),
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Suscripción encontrada\", \"data\": {\"id\": \"sub-123\", \"tipo\": \"MENSUAL\", \"descuento\": 25, \"serviciosRestantes\": 8, \"fechaVencimiento\": \"2024-02-15T10:00:00\"}}"))),
        @ApiResponse(responseCode = "401", description = "No autorizado - Token requerido")
    })
    public ResponseEntity<SelviApiResponse<SuscripcionResponse>> obtenerSuscripcionUsuario(
        @Parameter(description = "ID del usuario", required = true) @PathVariable String usuarioId) {
        Optional<Suscripcion> suscripcion = suscripcionRepository.findByUsuarioIdAndActivaTrue(usuarioId);
        
        if (suscripcion.isPresent()) {
            SuscripcionResponse response = SuscripcionResponse.crear(suscripcion.get());
            return ResponseEntity.ok(SelviApiResponse.success("Suscripción encontrada", response));
        } else {
            return ResponseEntity.ok(SelviApiResponse.success("Usuario no tiene suscripción activa"));
        }
    }
    
    @PutMapping("/{id}/cancelar")
    @Operation(
        summary = "Cancelar suscripción",
        description = "Cancela una suscripción activa. El usuario perderá los descuentos pero mantendrá servicios ya pagados hasta el vencimiento."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Suscripción cancelada exitosamente",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Suscripción cancelada exitosamente\"}"))),
        @ApiResponse(responseCode = "404", description = "Suscripción no encontrada",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"success\": false, \"message\": \"Suscripción no encontrada\"}"))),
        @ApiResponse(responseCode = "401", description = "No autorizado - Token requerido")
    })
    public ResponseEntity<SelviApiResponse<Void>> cancelarSuscripcion(
        @Parameter(description = "ID de la suscripción", required = true) @PathVariable String id) {
        Suscripcion suscripcion = suscripcionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Suscripción", id));
        
        suscripcion.setActiva(false);
        suscripcionRepository.save(suscripcion);
        
        return ResponseEntity.ok(SelviApiResponse.success("Suscripción cancelada exitosamente"));
    }
}