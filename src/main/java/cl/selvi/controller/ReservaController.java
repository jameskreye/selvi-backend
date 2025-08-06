package cl.selvi.controller;

import cl.selvi.domain.Reserva;
import cl.selvi.dto.ApiResponse;
import cl.selvi.dto.ReservaConPagoResponse;
import cl.selvi.dto.request.ReservaCreateRequest;
import cl.selvi.dto.response.ReservaWithPaymentResult;
import cl.selvi.services.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReservaController {
    
    private final ReservaService reservaService;
    
    /**
     * CREAR RESERVA CON PAGO MERCADOPAGO
     * - Calcula monto final con recargos/descuentos
     * - Genera link de pago automáticamente
     * - Usuario debe pagar para confirmar reserva
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ReservaConPagoResponse>> crearReserva(@Valid @RequestBody ReservaCreateRequest request) {
        try {
            // Convertir DTO a entidad
            Reserva reserva = new Reserva();
            reserva.setUsuarioId(request.getUsuarioId().toString());
            reserva.setProveedorId(request.getProveedorId() != null ? request.getProveedorId().toString() : null);
            reserva.setServicioId(request.getServicioId().toString());
            reserva.setFechaHoraServicio(request.getFechaHoraServicio());
            reserva.setDuracionHoras(request.getDuracionHoras());
            reserva.setDireccionServicio(request.getDireccionServicio());
            reserva.setComuna(request.getComuna());
            reserva.setNotasCliente(request.getNotasCliente());
            reserva.setMontoTotal(request.getMontoTotal());
            reserva.setEsEmergencia(request.isEsEmergencia());
            reserva.setEsExpress(request.isEsExpress());
            reserva.setPropinaSugerida(request.isPropinaSugerida());
            
            ReservaWithPaymentResult resultado = reservaService.crearReservaConPago(reserva);
            
            ReservaConPagoResponse response = ReservaConPagoResponse.crear(
                resultado.getReserva(),
                resultado.getPaymentLink()
            );
            
            return ResponseEntity.ok(ApiResponse.success("Reserva creada exitosamente", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/confirmar")
    public ResponseEntity<?> confirmarReserva(@PathVariable Long id, Authentication auth) {
        try {
            String proveedorId = getProveedorIdFromAuth(auth);
            Reserva reserva = reservaService.confirmarReserva(id, proveedorId);
            return ResponseEntity.ok(reserva);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/completar")
    public ResponseEntity<?> completarReserva(@PathVariable Long id) {
        try {
            Reserva reserva = reservaService.completarReserva(id);
            return ResponseEntity.ok(reserva);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Reserva>> obtenerReservasUsuario(@PathVariable String usuarioId) {
        return ResponseEntity.ok(reservaService.obtenerReservasUsuario(usuarioId));
    }
    
    @GetMapping("/proveedor/{proveedorId}")
    public ResponseEntity<List<Reserva>> obtenerReservasProveedor(@PathVariable String proveedorId) {
        return ResponseEntity.ok(reservaService.obtenerReservasProveedor(proveedorId));
    }
    
    @GetMapping("/proveedor/{proveedorId}/pendientes")
    public ResponseEntity<List<Reserva>> obtenerSolicitudesPendientes(@PathVariable String proveedorId) {
        return ResponseEntity.ok(reservaService.obtenerSolicitudesPendientes(proveedorId));
    }
    
    private String getProveedorIdFromAuth(Authentication auth) {
        // Implementar lógica para obtener ID del proveedor desde el token
        return "temp-proveedor-id";
    }
}