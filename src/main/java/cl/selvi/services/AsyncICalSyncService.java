package cl.selvi.services;

import cl.selvi.domain.*;
import cl.selvi.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SERVICIO ASÍNCRONO PARA SINCRONIZACIÓN iCAL
 * - Usa WebClient reactivo sin bloquear
 * - Procesamiento asíncrono de múltiples calendarios
 * - Mejor rendimiento para operaciones I/O
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncICalSyncService {
    
    private final AirbnbPropiedadRepository propiedadRepository;
    private final EventoCalendarioRepository eventoRepository;
    private final AirbnbAutomationService automationService;
    private final WebClient webClient;
    
    /**
     * SINCRONIZACIÓN ASÍNCRONA DE CALENDARIO
     * - No bloquea el hilo principal
     * - Manejo de errores reactivo
     * - Logging detallado
     */
    @Async
    public CompletableFuture<Void> sincronizarCalendarioAsync(AirbnbPropiedad propiedad) {
        return webClient.get()
                .uri(propiedad.getIcalUrl())
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(icalData -> {
                    if (icalData != null) {
                        procesarICalData(propiedad, icalData);
                        propiedad.setUltimaSincronizacion(LocalDateTime.now());
                        propiedadRepository.save(propiedad);
                        log.info("✅ Calendario sincronizado para propiedad: {}", propiedad.getId());
                    }
                })
                .doOnError(error -> {
                    log.error("❌ Error sincronizando calendario para propiedad {}: {}", 
                             propiedad.getId(), error.getMessage());
                })
                .then()
                .toFuture();
    }
    
    /**
     * SINCRONIZACIÓN MASIVA ASÍNCRONA
     * - Procesa múltiples calendarios en paralelo
     * - Mejor rendimiento que sincronización secuencial
     */
    @Async
    public CompletableFuture<Void> sincronizarTodosLosCalendariosAsync() {
        List<AirbnbPropiedad> propiedades = propiedadRepository.findByActivaTrue();
        
        List<Mono<Void>> syncTasks = propiedades.stream()
                .filter(p -> p.isSincronizacionActiva() && p.getIcalUrl() != null)
                .map(this::sincronizarCalendarioReactivo)
                .toList();
        
        return Mono.when(syncTasks)
                .doOnSuccess(unused -> log.info("✅ Sincronización masiva completada: {} calendarios", syncTasks.size()))
                .doOnError(error -> log.error("❌ Error en sincronización masiva: {}", error.getMessage()))
                .toFuture();
    }
    
    /**
     * SINCRONIZACIÓN REACTIVA PURA
     * - Sin bloqueo del flujo reactivo
     * - Composición de operaciones asíncronas
     */
    private Mono<Void> sincronizarCalendarioReactivo(AirbnbPropiedad propiedad) {
        return webClient.get()
                .uri(propiedad.getIcalUrl())
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(icalData -> {
                    if (icalData != null) {
                        return Mono.fromRunnable(() -> {
                            procesarICalData(propiedad, icalData);
                            propiedad.setUltimaSincronizacion(LocalDateTime.now());
                            propiedadRepository.save(propiedad);
                        });
                    }
                    return Mono.empty();
                })
                .onErrorResume(error -> {
                    log.error("Error sincronizando propiedad {}: {}", propiedad.getId(), error.getMessage());
                    return Mono.empty();
                }).then();
    }
    
    private void procesarICalData(AirbnbPropiedad propiedad, String icalData) {
        String[] eventos = icalData.split("BEGIN:VEVENT");
        
        for (String eventoData : eventos) {
            if (eventoData.contains("END:VEVENT")) {
                procesarEvento(propiedad, eventoData);
            }
        }
    }
    
    private void procesarEvento(AirbnbPropiedad propiedad, String eventoData) {
        try {
            String eventoId = extraerCampo(eventoData, "UID:");
            String titulo = extraerCampo(eventoData, "SUMMARY:");
            String descripcion = extraerCampo(eventoData, "DESCRIPTION:");
            String fechaInicioStr = extraerCampo(eventoData, "DTSTART:");
            String fechaFinStr = extraerCampo(eventoData, "DTEND:");
            
            if (eventoId == null || fechaInicioStr == null || fechaFinStr == null) return;
            
            LocalDateTime fechaInicio = parsearFechaICal(fechaInicioStr);
            LocalDateTime fechaFin = parsearFechaICal(fechaFinStr);
            
            EventoCalendario eventoExistente = eventoRepository.findByPropiedadIdAndEventoId(propiedad.getId(), eventoId)
                    .orElse(null);
            
            if (eventoExistente == null) {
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
                
                if (saved.getTipo() == EventoCalendario.TipoEvento.RESERVA_CONFIRMADA && propiedad.isLimpiezaAutomatica()) {
                    programarLimpiezaParaEvento(propiedad, saved);
                }
            }
            
        } catch (Exception e) {
            log.error("Error procesando evento: {}", e.getMessage());
        }
    }
    
    private void programarLimpiezaParaEvento(AirbnbPropiedad propiedad, EventoCalendario evento) {
        try {
            EventoCalendario siguienteEvento = eventoRepository.findSiguienteEvento(
                    propiedad.getId(), evento.getFechaFin()
            ).orElse(null);
            
            LocalDateTime checkIn = siguienteEvento != null ? 
                    siguienteEvento.getFechaInicio() : 
                    evento.getFechaFin().plusHours(4);
            
            automationService.programarLimpiezaAutomatica(
                    propiedad.getId(),
                    evento.getFechaFin(),
                    checkIn,
                    evento.getNombreHuesped()
            );
            
            evento.setLimpiezaProgramada(true);
            eventoRepository.save(evento);
            
        } catch (Exception e) {
            log.error("Error programando limpieza para evento: {}", e.getMessage());
        }
    }
    
    private String extraerCampo(String eventoData, String campo) {
        Pattern pattern = Pattern.compile(campo + "([^\\r\\n]+)");
        Matcher matcher = pattern.matcher(eventoData);
        return matcher.find() ? matcher.group(1).trim() : null;
    }
    
    private LocalDateTime parsearFechaICal(String fechaStr) {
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
        if (titulo != null && !titulo.toLowerCase().contains("blocked")) {
            return titulo.length() > 50 ? titulo.substring(0, 50) : titulo;
        }
        return "Huésped";
    }
}