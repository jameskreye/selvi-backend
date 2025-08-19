package cl.selvi.controller;

import cl.selvi.domain.Calificacion;
import cl.selvi.dto.SelviApiResponse;
import cl.selvi.services.CalificacionService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/calificaciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Calificaciones", description = "Sistema de reseñas mutuas entre usuarios y proveedores (1-5 estrellas)")
public class CalificacionController {
    
    private final CalificacionService calificacionService;
    
    @PostMapping
    @Operation(
        summary = "Crear nueva calificación",
        description = "Permite a usuarios y proveedores calificarse mutuamente después de completar un servicio. " +
                     "Escala de 1-5 estrellas con comentarios opcionales."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Calificación creada exitosamente",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SelviApiResponse.class),
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Calificación creada exitosamente\", \"data\": {\"id\": \"cal-123\", \"puntuacion\": 5, \"comentario\": \"Excelente servicio\", \"calificadorId\": \"user-456\", \"calificadoId\": \"prov-789\"}}"))),
            @ApiResponse(responseCode = "400", description = "Error: calificación inválida o duplicada",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"success\": false, \"message\": \"Ya calificaste este servicio\"}"))),
            @ApiResponse(responseCode = "401", description = "No autorizado - Token requerido")
    })
    public ResponseEntity<SelviApiResponse<Calificacion>> crearCalificacion(@Valid @RequestBody Calificacion calificacion) {
        try {
            Calificacion saved = calificacionService.crearCalificacion(calificacion);
            return ResponseEntity.ok(SelviApiResponse.success("Calificación creada exitosamente", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(SelviApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/{calificadoId}")
    @Operation(
        summary = "Obtener calificaciones de usuario/proveedor",
        description = "Obtiene todas las calificaciones recibidas por un usuario o proveedor específico. " +
                     "Incluye promedio de puntuación y comentarios."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Calificaciones obtenidas exitosamente",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SelviApiResponse.class),
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Calificaciones obtenidas\", \"data\": [{\"id\": \"cal-123\", \"puntuacion\": 5, \"comentario\": \"Muy profesional\", \"fecha\": \"2024-01-15T10:30:00\"}]}")))
    })
    public ResponseEntity<SelviApiResponse<List<Calificacion>>> obtenerCalificaciones(
        @Parameter(description = "ID del usuario o proveedor calificado", required = true) @PathVariable String calificadoId) {
        List<Calificacion> calificaciones = calificacionService.obtenerCalificaciones(calificadoId);
        return ResponseEntity.ok(SelviApiResponse.success("Calificaciones obtenidas", calificaciones));
    }
}