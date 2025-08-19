package cl.selvi.services;

import cl.selvi.domain.*;
import cl.selvi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpressService {
    
    private final ServicioExpressRepository servicioExpressRepository;
    private final ReservaRepository reservaRepository;
    private final ProveedorRepository proveedorRepository;
    private final GeolocationService geolocationService;
    
    public ServicioExpress crearServicioExpress(String reservaId, String motivoUrgencia) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        
        ServicioExpress express = new ServicioExpress();
        express.setReservaId(reservaId);
        express.setTiempoLimite(LocalDateTime.now().plusHours(2));
        express.setMotivoUrgencia(motivoUrgencia);
        
        // Actualizar reserva
        reserva.setEsExpress(true);
        reserva.setRecargoExpress(reserva.getMontoTotal() * 1.0); // 100% recargo
        reserva.setTiempoLimiteExpress(express.getTiempoLimite());
        
        reservaRepository.save(reserva);
        return servicioExpressRepository.save(express);
    }
    
    public void buscarProveedorExpress(String servicioExpressId) {
        ServicioExpress express = servicioExpressRepository.findById(servicioExpressId)
                .orElseThrow(() -> new RuntimeException("Servicio express no encontrado"));
        
        Reserva reserva = reservaRepository.findById(express.getReservaId())
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        
        // Buscar proveedores cercanos disponibles
        // Lógica simplificada - en producción sería más compleja
        List<Proveedor> proveedoresCercanos = proveedorRepository.findAll().stream()
                .filter(p -> p.isActivo() && p.isVerificado())
                .limit(5) // Top 5 más cercanos
                .toList();
        
        if (!proveedoresCercanos.isEmpty()) {
            express.setEstado(ServicioExpress.EstadoExpress.PROVEEDOR_ASIGNADO);
            express.setFechaAsignacion(LocalDateTime.now());
            servicioExpressRepository.save(express);
            
            // Aquí se enviarían notificaciones push a los proveedores
            notificarProveedoresExpress(proveedoresCercanos, express);
        }
    }
    
    private void notificarProveedoresExpress(List<Proveedor> proveedores, ServicioExpress express) {
        // Implementar notificaciones push
        System.out.println("Notificando a " + proveedores.size() + " proveedores para servicio express");
    }
    
    public List<ServicioExpress> obtenerServiciosExpressPendientes() {
        return servicioExpressRepository.findByEstado(ServicioExpress.EstadoExpress.BUSCANDO_PROVEEDOR);
    }
}