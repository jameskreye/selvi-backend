package cl.selvi.controller;

import cl.selvi.domain.AirbnbPropiedad;
import cl.selvi.domain.ReservaAirbnb;
import cl.selvi.domain.EventoCalendario;
import cl.selvi.dto.SelviApiResponse;
import cl.selvi.dto.AirbnbListingResponse;
import cl.selvi.repository.AirbnbPropiedadRepository;
import cl.selvi.repository.EventoCalendarioRepository;
import cl.selvi.services.AirbnbAutomationService;
import cl.selvi.services.ICalSyncService;
import cl.selvi.services.AsyncICalSyncService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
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
@RequestMapping("/api/airbnb")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Airbnb Automation", description = "Automatización completa de limpiezas Airbnb con sincronización iCal")
public class AirbnbController {
    
    private final AirbnbPropiedadRepository propiedadRepository;
    private final EventoCalendarioRepository eventoRepository;
    private final AirbnbAutomationService automationService;
    private final ICalSyncService iCalSyncService;
    private final AsyncICalSyncService asyncICalSyncService;
    
    @PostMapping("/registrar-listing")
    @Operation(
        summary = "Registrar propiedad Airbnb",
        description = "Registra una propiedad Airbnb para automatización completa de limpiezas. " +
                     "Incluye sincronización iCal automática y programación de servicios."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Propiedad registrada exitosamente",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SelviApiResponse.class),
                examples = @ExampleObject(value = "{\"success\": true, \"message\": \"Listing registrado exitosamente\", \"data\": {\"id\": \"prop-123\", \"airbnbListingId\": \"12345\", \"sincronizacionActiva\": true}}"))),
        @ApiResponse(responseCode = "400", description = "Error en el registro",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"success\": false, \"message\": \"URL iCal inválida\"}")))    
    })
    public ResponseEntity<SelviApiResponse<AirbnbListingResponse>> registrarListing(@RequestBody Map<String, Object> request) {
        try {
            String usuarioId = request.get("usuarioId").toString();
            String nombreHost = request.get("nombreHost").toString();
            String emailHost = request.get("emailHost").toString();
            String telefonoHost = request.get("telefonoHost").toString();
            
            String airbnbListingId = request.get("airbnbListingId").toString();
            String nombre = request.get("nombre").toString();
            String direccion = request.get("direccion").toString();
            String comuna = request.get("comuna").toString();
            String icalUrl = request.get("icalUrl").toString();
            
            AirbnbPropiedad propiedad = new AirbnbPropiedad();
            propiedad.setUsuarioId(usuarioId);
            propiedad.setAirbnbListingId(airbnbListingId);
            propiedad.setNombre(nombre);
            propiedad.setDireccion(direccion);
            propiedad.setComuna(comuna);
            propiedad.setIcalUrl(icalUrl);
            propiedad.setTipo(AirbnbPropiedad.TipoPropiedad.valueOf(request.get("tipo").toString()));
            propiedad.setHabitaciones(Integer.parseInt(request.get("habitaciones").toString()));
            propiedad.setBanos(Integer.parseInt(request.get("banos").toString()));
            
            propiedad.setCodigoAcceso((String) request.get("codigoAcceso"));
            propiedad.setInstruccionesAcceso((String) request.get("instruccionesAcceso"));
            propiedad.setInstruccionesLimpieza((String) request.get("instruccionesLimpieza"));
            propiedad.setContactoEmergencia(telefonoHost);
            
            AirbnbPropiedad saved = propiedadRepository.save(propiedad);
            asyncICalSyncService.sincronizarCalendarioAsync(saved);
            
            AirbnbListingResponse response = AirbnbListingResponse.registroExitoso(saved);
            return ResponseEntity.ok(SelviApiResponse.success("Listing registrado exitosamente", response));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(SelviApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/propiedades/{usuarioId}")
    @Operation(
        summary = "Obtener propiedades del host",
        description = "Lista todas las propiedades Airbnb registradas por un host específico."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Propiedades obtenidas exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado - Token requerido")
    })
    public ResponseEntity<SelviApiResponse<List<AirbnbPropiedad>>> obtenerPropiedades(
        @Parameter(description = "ID del usuario host", required = true) @PathVariable String usuarioId) {
        return ResponseEntity.ok(SelviApiResponse.success("Propiedades obtenidas",
            propiedadRepository.findByUsuarioIdAndActivaTrue(usuarioId)));
    }
    
    @PostMapping("/programar-limpieza")
    @Operation(
        summary = "Programar limpieza automática",
        description = "Programa automáticamente una limpieza entre check-out y check-in de huéspedes."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Limpieza programada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error en la programación")
    })
    public ResponseEntity<?> programarLimpiezaAutomatica(@RequestBody Map<String, Object> request) {
        try {
            String propiedadId = request.get("propiedadId").toString();
            String nombreHuesped = request.get("nombreHuesped").toString();
            
            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            LocalDateTime checkOut = LocalDateTime.parse(request.get("checkOut").toString(), formatter);
            LocalDateTime checkIn = LocalDateTime.parse(request.get("checkIn").toString(), formatter);
            
            ReservaAirbnb reserva = automationService.programarLimpiezaAutomatica(
                propiedadId, checkOut, checkIn, nombreHuesped
            );

            return ResponseEntity.ok(SelviApiResponse.success("Limpieza programada automáticamente", reserva));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(SelviApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/configurar-ical")
    @Operation(
        summary = "Configurar sincronización iCal",
        description = "Configura la URL iCal de Airbnb para sincronización automática de reservas."
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "iCal configurado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error en la configuración")
    })
    public ResponseEntity<SelviApiResponse<AirbnbPropiedad>> configurarICal(@RequestBody Map<String, Object> request) {
        try {
            String propiedadId = request.get("propiedadId").toString();
            String icalUrl = request.get("icalUrl").toString();
            
            AirbnbPropiedad propiedad = propiedadRepository.findById(propiedadId)
                    .orElseThrow(() -> new RuntimeException("Propiedad no encontrada"));
            
            propiedad.setIcalUrl(icalUrl);
            propiedad.setSincronizacionActiva(true);
            propiedadRepository.save(propiedad);
            
            iCalSyncService.sincronizarCalendario(propiedad);

            return ResponseEntity.ok(SelviApiResponse.success(propiedad));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(SelviApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/calendario/{propiedadId}")
    @Operation(
        summary = "Obtener calendario de la propiedad",
        description = "Obtiene los eventos del calendario de una propiedad Airbnb específica."
    )
    public ResponseEntity<SelviApiResponse<List<EventoCalendario>>> obtenerCalendario(
        @Parameter(description = "ID de la propiedad", required = true) @PathVariable String propiedadId) {
        List<EventoCalendario> eventos = eventoRepository.findByPropiedadIdAndFechaInicioAfter(
            propiedadId, LocalDateTime.now().minusDays(30)
        );
        return ResponseEntity.ok(SelviApiResponse.success(eventos));
    }
}