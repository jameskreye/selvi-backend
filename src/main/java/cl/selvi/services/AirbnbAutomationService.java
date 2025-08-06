package cl.selvi.services;

import cl.selvi.domain.*;
import cl.selvi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AirbnbAutomationService {
    
    private final ReservaRepository reservaRepository;
    private final AirbnbPropiedadRepository propiedadRepository;
    private final ReservaAirbnbRepository reservaAirbnbRepository;
    private final ProveedorRepository proveedorRepository;
    
    /**
     * PROGRAMACIÓN AUTOMÁTICA DE LIMPIEZA
     * - Calcula hora óptima de limpieza (X horas antes del siguiente check-in)
     * - Crea reserva de limpieza automáticamente
     * - Busca y asigna proveedor verificado disponible
     * - Envía instrucciones completas al proveedor
     * - Todo sin intervención del host
     */
    public ReservaAirbnb programarLimpiezaAutomatica(Long propiedadId, LocalDateTime checkOut, LocalDateTime checkIn, String nombreHuesped) {
        AirbnbPropiedad propiedad = propiedadRepository.findById(propiedadId)
                .orElseThrow(() -> new RuntimeException("Propiedad no encontrada"));
        
        // CALCULAR HORA ÓPTIMA DE LIMPIEZA
        // Ejemplo: Check-in 16:00, configurado 4h antes = Limpieza 12:00
        LocalDateTime horaLimpieza = checkIn.minusHours(propiedad.getHorasAntesSiguienteHuesped());
        
        // CREAR RESERVA DE LIMPIEZA AUTOMÁTICA
        Reserva reservaLimpieza = new Reserva();
        reservaLimpieza.setUsuarioId(propiedad.getUsuarioId().toString());
        reservaLimpieza.setServicioId("1"); // Limpieza de hogar
        reservaLimpieza.setFechaHoraServicio(horaLimpieza);
        reservaLimpieza.setDuracionHoras(propiedad.getTiempoLimpiezaMinutos() / 60);
        reservaLimpieza.setDireccionServicio(propiedad.getDireccion());
        reservaLimpieza.setComuna(propiedad.getComuna());
        reservaLimpieza.setMontoTotal(propiedad.getPrecioLimpiezaBase());
        reservaLimpieza.setNotasCliente("Limpieza automática Airbnb - " + propiedad.getNombre());
        
        // BÚSQUEDA AUTOMÁTICA DE PROVEEDOR
        // Filtros: Activo + Verificado + Zona correcta
        List<Proveedor> proveedoresDisponibles = proveedorRepository.findAll().stream()
                .filter(p -> p.isActivo() && p.isVerificado()) // Solo proveedores confiables
                .filter(p -> p.getZonasDisponibles().contains(propiedad.getComuna())) // Zona correcta
                .limit(1) // Tomar el primero disponible
                .toList();
        
        if (!proveedoresDisponibles.isEmpty()) {
            reservaLimpieza.setProveedorId(proveedoresDisponibles.get(0).getId().toString());
            reservaLimpieza.setEstado(Reserva.EstadoReserva.CONFIRMADO);
        }
        
        Reserva savedReserva = reservaRepository.save(reservaLimpieza);
        
        // Crear registro Airbnb
        ReservaAirbnb reservaAirbnb = new ReservaAirbnb();
        reservaAirbnb.setPropiedadId(propiedadId);
        reservaAirbnb.setReservaLimpiezaId(savedReserva.getId());
        reservaAirbnb.setNombreHuesped(nombreHuesped);
        reservaAirbnb.setCheckOut(checkOut);
        reservaAirbnb.setCheckIn(checkIn);
        reservaAirbnb.setHoraLimpiezaProgramada(horaLimpieza);
        
        if (!proveedoresDisponibles.isEmpty()) {
            reservaAirbnb.setEstado(ReservaAirbnb.EstadoLimpiezaAirbnb.PROVEEDOR_ASIGNADO);
        }
        
        return reservaAirbnbRepository.save(reservaAirbnb);
    }
    
    @Scheduled(fixedRate = 300000) // Cada 5 minutos
    public void procesarLimpiezasPendientes() {
        List<ReservaAirbnb> pendientes = reservaAirbnbRepository.findByEstado(ReservaAirbnb.EstadoLimpiezaAirbnb.PROGRAMADA);
        
        for (ReservaAirbnb reservaAirbnb : pendientes) {
            // Buscar proveedor si no tiene
            Reserva reserva = reservaRepository.findById(reservaAirbnb.getReservaLimpiezaId()).orElse(null);
            if (reserva != null && reserva.getProveedorId() == null) {
                asignarProveedorAutomatico(reservaAirbnb, reserva);
            }
        }
    }
    
    private void asignarProveedorAutomatico(ReservaAirbnb reservaAirbnb, Reserva reserva) {
        AirbnbPropiedad propiedad = propiedadRepository.findById(reservaAirbnb.getPropiedadId()).orElse(null);
        if (propiedad == null) return;
        
        List<Proveedor> proveedores = proveedorRepository.findAll().stream()
                .filter(p -> p.isActivo() && p.isVerificado())
                .filter(p -> p.getZonasDisponibles().contains(propiedad.getComuna()))
                .limit(3)
                .toList();
        
        if (!proveedores.isEmpty()) {
            Proveedor proveedor = proveedores.get(0); // Tomar el primero disponible
            reserva.setProveedorId(proveedor.getId().toString());
            reserva.setEstado(Reserva.EstadoReserva.CONFIRMADO);
            reservaRepository.save(reserva);
            
            reservaAirbnb.setEstado(ReservaAirbnb.EstadoLimpiezaAirbnb.PROVEEDOR_ASIGNADO);
            reservaAirbnbRepository.save(reservaAirbnb);
            
            // Enviar notificación al proveedor
            notificarProveedorAirbnb(proveedor, reservaAirbnb);
        }
    }
    
    private void notificarProveedorAirbnb(Proveedor proveedor, ReservaAirbnb reservaAirbnb) {
        System.out.println("Notificando a " + proveedor.getNombre() + " para limpieza Airbnb automática");
        // Implementar notificación push/email
    }
}