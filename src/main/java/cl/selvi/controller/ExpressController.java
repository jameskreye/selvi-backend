package cl.selvi.controller;

import cl.selvi.domain.ServicioExpress;
import cl.selvi.dto.SelviApiResponse;
import cl.selvi.dto.request.CrearServicioExpressRequest;
import cl.selvi.services.ExpressService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
@RequestMapping("/api/express")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Selvi Express", description = "Servicios urgentes en 2 horas con recargo del 100%. Sistema de búsqueda automática de proveedores.")
public class ExpressController {
    
    private final ExpressService expressService;
    
    @PostMapping("/crear")
    @Operation(
        summary = "Crear servicio express",
        description = "Convierte una reserva existente en servicio express (2 horas). " +
                     "Aplica recargo del 100% y busca proveedores disponibles automáticamente."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Servicio express creado exitosamente",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SelviApiResponse.class),
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Servicio express creado\", \"data\": {\"id\": \"exp-123\", \"reservaId\": \"res-456\", \"estado\": \"BUSCANDO_PROVEEDOR\", \"recargoExpress\": 100}}"))),
        @ApiResponse(responseCode = "400", description = "Error: reserva no válida para express",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"success\": false, \"message\": \"Reserva ya tiene proveedor asignado\"}"))),
        @ApiResponse(responseCode = "401", description = "No autorizado - Token requerido")
    })
    public ResponseEntity<SelviApiResponse<ServicioExpress>> crearServicioExpress(@Valid @RequestBody CrearServicioExpressRequest request) {
        try {
            ServicioExpress express = expressService.crearServicioExpress(request.getReservaId(), request.getMotivoUrgencia());
            expressService.buscarProveedorExpress(express.getId());
            
            return ResponseEntity.ok(SelviApiResponse.success("Servicio express creado", express));
        } catch (Exception e) {
            // Optionally log the exception here
            return ResponseEntity.badRequest().body(SelviApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/pendientes")
    @Operation(
        summary = "Servicios express pendientes",
        description = "Lista todos los servicios express que están buscando proveedor o pendientes de confirmación."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de servicios express pendientes",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SelviApiResponse.class),
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Servicios express pendientes\", \"data\": [{\"id\": \"exp-123\", \"estado\": \"BUSCANDO_PROVEEDOR\", \"tiempoLimite\": \"2024-01-15T14:00:00\"}]}"))),
        @ApiResponse(responseCode = "401", description = "No autorizado - Token requerido")
    })
    public ResponseEntity<SelviApiResponse<List<ServicioExpress>>> obtenerServiciosPendientes() {
        List<ServicioExpress> servicios = expressService.obtenerServiciosExpressPendientes();
        return ResponseEntity.ok(SelviApiResponse.success("Servicios express pendientes", servicios));
    }
    
    @PostMapping("/{id}/buscar-proveedor")
    @Operation(
        summary = "Buscar proveedor para express",
        description = "Inicia búsqueda manual de proveedor para servicio express. " +
                     "El sistema busca proveedores en radio creciente hasta encontrar uno disponible."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Búsqueda de proveedor iniciada",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Búsqueda de proveedor iniciada\"}"))),
        @ApiResponse(responseCode = "400", description = "Error: servicio express no válido",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"success\": false, \"message\": \"Servicio express ya tiene proveedor\"}"))),
        @ApiResponse(responseCode = "401", description = "No autorizado - Token requerido")
    })
    public ResponseEntity<SelviApiResponse<Void>> buscarProveedor(
        @Parameter(description = "ID del servicio express", required = true) @PathVariable String id) {
        try {
            expressService.buscarProveedorExpress(id);
            return ResponseEntity.ok(SelviApiResponse.success("Búsqueda de proveedor iniciada"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(SelviApiResponse.error(e.getMessage()));
        }
    }
}