package cl.selvi.services;

import cl.selvi.domain.*;
import cl.selvi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ICalSyncService {
    
    private final AirbnbPropiedadRepository propiedadRepository;
    private final EventoCalendarioRepository eventoRepository;
    private final AirbnbAutomationService automationService;
    private final WebClient webClient;
    
    /**
     * SINCRONIZACIÓN AUTOMÁTICA CADA 30 MINUTOS
     * - Descarga calendarios iCal de todas las propiedades activas
     * - Detecta nuevas reservas automáticamente
     * - Programa limpiezas entre check-out y check-in
     * - Funciona 24/7 sin intervención manual
     */
    @Scheduled(fixedRate = 1800000) // Cada 30 minutos
    public void sincronizarTodosLosCalendarios() {
        List<AirbnbPropiedad> propiedades = propiedadRepository.findByActivaTrue();
        
        for (AirbnbPropiedad propiedad : propiedades) {
            if (propiedad.isSincronizacionActiva() && propiedad.getIcalUrl() != null) {
                sincronizarCalendario(propiedad);
            }
        }
    }
    
    /**
     * SINCRONIZACIÓN INDIVIDUAL DE CALENDARIO
     * - Descarga el archivo .ics desde la URL de Airbnb
     * - Parsea eventos en formato iCal estándar
     * - Actualiza base de datos con nuevas reservas
     * - Registra timestamp de última sincronización
     */
    public void sincronizarCalendario(AirbnbPropiedad propiedad) {
        try {
            // Descargar archivo .ics desde Airbnb usando WebClient
            String icalData = webClient.get()
                    .uri(propiedad.getIcalUrl())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(); // Bloquear para mantener compatibilidad con método síncrono
            
            if (icalData != null) {
                procesarICalData(propiedad, icalData);
                propiedad.setUltimaSincronizacion(LocalDateTime.now());
                propiedadRepository.save(propiedad);
            }
            
        } catch (Exception e) {
            System.err.println("Error sincronizando calendario para propiedad " + propiedad.getId() + ": " + e.getMessage());
        }
    }
    
    private void procesarICalData(AirbnbPropiedad propiedad, String icalData) {
        String[] eventos = icalData.split("BEGIN:VEVENT");
        
        for (String eventoData : eventos) {
            if (eventoData.contains("END:VEVENT")) {
                procesarEvento(propiedad, eventoData);
            }
        }
    }
    
    /**
     * PROCESAMIENTO DE EVENTO iCAL
     * - Extrae datos clave: UID, SUMMARY, DTSTART, DTEND
     * - Convierte fechas de formato iCal a LocalDateTime
     * - Detecta si es reserva nueva o existente
     * - Programa limpieza automática si es reserva confirmada
     */
    private void procesarEvento(AirbnbPropiedad propiedad, String eventoData) {
        try {
            // Extraer campos estándar de iCal
            String eventoId = extraerCampo(eventoData, "UID:");
            String titulo = extraerCampo(eventoData, "SUMMARY:");
            String descripcion = extraerCampo(eventoData, "DESCRIPTION:");
            String fechaInicioStr = extraerCampo(eventoData, "DTSTART:");
            String fechaFinStr = extraerCampo(eventoData, "DTEND:");
            
            if (eventoId == null || fechaInicioStr == null || fechaFinStr == null) return;
            
            LocalDateTime fechaInicio = parsearFechaICal(fechaInicioStr);
            LocalDateTime fechaFin = parsearFechaICal(fechaFinStr);
            
            // Verificar si el evento ya existe
            EventoCalendario eventoExistente = eventoRepository.findByPropiedadIdAndEventoId(propiedad.getId(), eventoId)
                    .orElse(null);
            
            if (eventoExistente == null) {
                // Crear nuevo evento
                EventoCalendario nuevoEvento = new EventoCalendario();
                nuevoEvento.setPropiedadId(propiedad.getId());
                nuevoEvento.setEventoId(eventoId);
                nuevoEvento.setTitulo(titulo);
                nuevoEvento.setDescripcion(descripcion);
                nuevoEvento.setFechaInicio(fechaInicio);
                nuevoEvento.setFechaFin(fechaFin);
                nuevoEvento.setTipo(determinarTipoEvento(titulo, descripcion));
                nuevoEvento.setNombreHuesped(extraerNombreHuesped(titulo, descripcion));
                
                EventoCalendario saved = eventoRepository.save(nuevoEvento);
                
                // Programar limpieza automática si es una reserva
                if (saved.getTipo() == EventoCalendario.TipoEvento.RESERVA_CONFIRMADA && propiedad.isLimpiezaAutomatica()) {
                    programarLimpiezaParaEvento(propiedad, saved);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error procesando evento: " + e.getMessage());
        }
    }
    
    private void programarLimpiezaParaEvento(AirbnbPropiedad propiedad, EventoCalendario evento) {
        try {
            // Buscar el siguiente evento para determinar el check-in
            EventoCalendario siguienteEvento = eventoRepository.findSiguienteEvento(
                    propiedad.getId(), evento.getFechaFin()
            ).orElse(null);
            
            LocalDateTime checkIn = siguienteEvento != null ? 
                    siguienteEvento.getFechaInicio() : 
                    evento.getFechaFin().plusHours(4); // Default 4 horas después
            
            automationService.programarLimpiezaAutomatica(
                    propiedad.getId(),
                    evento.getFechaFin(), // check-out
                    checkIn, // check-in siguiente
                    evento.getNombreHuesped()
            );
            
            evento.setLimpiezaProgramada(true);
            eventoRepository.save(evento);
            
        } catch (Exception e) {
            System.err.println("Error programando limpieza para evento: " + e.getMessage());
        }
    }
    
    private String extraerCampo(String eventoData, String campo) {
        Pattern pattern = Pattern.compile(campo + "([^\\r\\n]+)");
        Matcher matcher = pattern.matcher(eventoData);
        return matcher.find() ? matcher.group(1).trim() : null;
    }
    
    private LocalDateTime parsearFechaICal(String fechaStr) {
        // Formato típico: 20240115T100000Z
        fechaStr = fechaStr.replaceAll("[TZ]", "");
        if (fechaStr.length() >= 14) {
            return LocalDateTime.parse(fechaStr.substring(0, 14), DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        }
        return LocalDateTime.now();
    }
    
    private EventoCalendario.TipoEvento determinarTipoEvento(String titulo, String descripcion) {
        if (titulo != null) {
            String tituloLower = titulo.toLowerCase();
            if (tituloLower.contains("blocked") || tituloLower.contains("bloqueado")) {
                return EventoCalendario.TipoEvento.BLOQUEO_MANUAL;
            }
            if (tituloLower.contains("maintenance") || tituloLower.contains("mantenimiento")) {
                return EventoCalendario.TipoEvento.MANTENIMIENTO;
            }
        }
        return EventoCalendario.TipoEvento.RESERVA_CONFIRMADA;
    }
    
    private String extraerNombreHuesped(String titulo, String descripcion) {
        // Lógica simple para extraer nombre del huésped
        if (titulo != null && !titulo.toLowerCase().contains("blocked")) {
            return titulo.length() > 50 ? titulo.substring(0, 50) : titulo;
        }
        return "Huésped";
    }
}