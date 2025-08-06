package cl.selvi.controller;

import cl.selvi.domain.AirbnbPropiedad;
import cl.selvi.domain.ReservaAirbnb;
import cl.selvi.domain.EventoCalendario;
import cl.selvi.dto.ApiResponse;
import cl.selvi.dto.AirbnbListingResponse;
import cl.selvi.repository.AirbnbPropiedadRepository;
import cl.selvi.repository.EventoCalendarioRepository;
import cl.selvi.services.AirbnbAutomationService;
import cl.selvi.services.ICalSyncService;
import cl.selvi.services.AsyncICalSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/airbnb")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AirbnbController {
    
    private final AirbnbPropiedadRepository propiedadRepository;
    private final EventoCalendarioRepository eventoRepository;
    private final AirbnbAutomationService automationService;
    private final ICalSyncService iCalSyncService;
    private final AsyncICalSyncService asyncICalSyncService;
    
    /**
     * REGISTRO DE LISTING AIRBNB
     * - Host registra su propiedad una sola vez
     * - Incluye URL iCal para sincronización automática
     * - Sistema programa limpiezas automáticamente desde este momento
     * - Requiere: ID listing, dirección, código acceso, iCal URL
     */
    @PostMapping("/registrar-listing")
    public ResponseEntity<ApiResponse<AirbnbListingResponse>> registrarListing(@RequestBody Map<String, Object> request) {
        try {
            // DATOS DEL HOST (Propietario del Airbnb)
            Long usuarioId = Long.parseLong(request.get("usuarioId").toString());
            String nombreHost = request.get("nombreHost").toString();
            String emailHost = request.get("emailHost").toString();
            String telefonoHost = request.get("telefonoHost").toString();
            
            // DATOS DEL LISTING (Información crítica para automatización)
            String airbnbListingId = request.get("airbnbListingId").toString(); // ID único de Airbnb
            String nombre = request.get("nombre").toString(); // Nombre del depto
            String direccion = request.get("direccion").toString(); // Dirección exacta
            String comuna = request.get("comuna").toString(); // Para asignar proveedores
            String icalUrl = request.get("icalUrl").toString(); // URL calendario .ics
            
            // Crear propiedad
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
            
            // INSTRUCCIONES PARA PROVEEDOR (Información crítica)
            propiedad.setCodigoAcceso((String) request.get("codigoAcceso")); // Cómo entrar
            propiedad.setInstruccionesAcceso((String) request.get("instruccionesAcceso")); // Portería, ascensor
            propiedad.setInstruccionesLimpieza((String) request.get("instruccionesLimpieza")); // Qué limpiar
            propiedad.setContactoEmergencia(telefonoHost); // Teléfono del host
            
            AirbnbPropiedad saved = propiedadRepository.save(propiedad);
            
            // SINCRONIZACIÓN INMEDIATA DEL CALENDARIO (ASÍNCRONA)
            // Descarga reservas existentes y programa limpiezas pendientes
            asyncICalSyncService.sincronizarCalendarioAsync(saved);
            
            AirbnbListingResponse response = AirbnbListingResponse.registroExitoso(saved);
            return ResponseEntity.ok(ApiResponse.success("Listing registrado exitosamente", response));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/propiedades/{usuarioId}")
    public ResponseEntity<List<AirbnbPropiedad>> obtenerPropiedades(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(propiedadRepository.findByUsuarioIdAndActivaTrue(usuarioId));
    }
    
    @PostMapping("/programar-limpieza")
    public ResponseEntity<?> programarLimpiezaAutomatica(@RequestBody Map<String, Object> request) {
        try {
            Long propiedadId = Long.parseLong(request.get("propiedadId").toString());
            String nombreHuesped = request.get("nombreHuesped").toString();
            
            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            LocalDateTime checkOut = LocalDateTime.parse(request.get("checkOut").toString(), formatter);
            LocalDateTime checkIn = LocalDateTime.parse(request.get("checkIn").toString(), formatter);
            
            ReservaAirbnb reserva = automationService.programarLimpiezaAutomatica(
                propiedadId, checkOut, checkIn, nombreHuesped
            );
            
            return ResponseEntity.ok(Map.of(
                "mensaje", "Limpieza programada automáticamente",
                "reservaAirbnb", reserva
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/webhook/reserva")
    public ResponseEntity<?> webhookReservaAirbnb(@RequestBody Map<String, Object> airbnbData) {
        // Webhook para recibir datos directamente de Airbnb
        try {
            // Procesar datos de Airbnb y programar limpieza automática
            System.out.println("Webhook Airbnb recibido: " + airbnbData);
            
            // Aquí procesarías los datos reales de Airbnb
            return ResponseEntity.ok(Map.of("status", "processed"));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/configurar-ical")
    public ResponseEntity<?> configurarICal(@RequestBody Map<String, Object> request) {
        try {
            Long propiedadId = Long.parseLong(request.get("propiedadId").toString());
            String icalUrl = request.get("icalUrl").toString();
            
            AirbnbPropiedad propiedad = propiedadRepository.findById(propiedadId)
                    .orElseThrow(() -> new RuntimeException("Propiedad no encontrada"));
            
            propiedad.setIcalUrl(icalUrl);
            propiedad.setSincronizacionActiva(true);
            propiedadRepository.save(propiedad);
            
            // Sincronizar inmediatamente
            iCalSyncService.sincronizarCalendario(propiedad);
            
            return ResponseEntity.ok(Map.of(
                "mensaje", "iCal configurado y sincronizado",
                "propiedad", propiedad
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/sincronizar-ical/{propiedadId}")
    public ResponseEntity<?> sincronizarICal(@PathVariable Long propiedadId) {
        try {
            AirbnbPropiedad propiedad = propiedadRepository.findById(propiedadId)
                    .orElseThrow(() -> new RuntimeException("Propiedad no encontrada"));
            
            iCalSyncService.sincronizarCalendario(propiedad);
            
            return ResponseEntity.ok(Map.of("mensaje", "Calendario sincronizado exitosamente"));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/calendario/{propiedadId}")
    public ResponseEntity<List<EventoCalendario>> obtenerCalendario(@PathVariable Long propiedadId) {
        List<EventoCalendario> eventos = eventoRepository.findByPropiedadIdAndFechaInicioAfter(
            propiedadId, LocalDateTime.now().minusDays(30)
        );
        return ResponseEntity.ok(eventos);
    }
}