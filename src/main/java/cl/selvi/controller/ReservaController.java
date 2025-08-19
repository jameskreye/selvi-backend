package cl.selvi.controller;

import cl.selvi.domain.Reserva;
import cl.selvi.dto.ReservaConPagoResponse;
import cl.selvi.dto.SelviApiResponse;
import cl.selvi.dto.request.ReservaCreateRequest;
import cl.selvi.dto.response.ReservaWithPaymentResult;
import cl.selvi.services.ReservaService;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReservaController {
    
    private final ReservaService reservaService;
    
    @PostMapping
    public ResponseEntity<SelviApiResponse<ReservaConPagoResponse>> crearReserva(@Valid @RequestBody ReservaCreateRequest request) {
        try {
            Reserva reserva = getReserva(request);

            ReservaWithPaymentResult resultado = reservaService.crearReservaConPago(reserva);
            
            ReservaConPagoResponse response = ReservaConPagoResponse.crear(
                resultado.getReserva(),
                resultado.getPaymentLink()
            );
            
            return ResponseEntity.ok(SelviApiResponse.success("Reserva creada exitosamente", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(SelviApiResponse.error(e.getMessage()));
        }
    }

    @NotNull
    private static Reserva getReserva(ReservaCreateRequest request) {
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
        return reserva;
    }

    @PutMapping("/{id}/confirmar")
    public ResponseEntity<SelviApiResponse<Reserva>> confirmarReserva(@PathVariable String id, Authentication auth) {
        String proveedorId = getProveedorIdFromAuth(auth);
        var reserva = reservaService.confirmarReserva(id, proveedorId);
        return ResponseEntity.ok(SelviApiResponse.success("Reserva confirmada", reserva));
    }
    
    @PutMapping("/{id}/completar")
    public ResponseEntity<SelviApiResponse<Reserva>>  completarReserva(@PathVariable String id) {
        return ResponseEntity.ok(SelviApiResponse.success(reservaService.completarReserva(id)));
    }
    
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<SelviApiResponse<List<Reserva>>> obtenerReservasUsuario(@PathVariable String usuarioId) {
        return ResponseEntity.ok(SelviApiResponse.success(reservaService.obtenerReservasUsuario(usuarioId)));
    }
    
    @GetMapping("/proveedor/{proveedorId}")
    public ResponseEntity<SelviApiResponse<List<Reserva>>> obtenerReservasProveedor(@PathVariable String proveedorId) {
        return ResponseEntity.ok(SelviApiResponse.success(reservaService.obtenerReservasProveedor(proveedorId)));
    }
    
    @GetMapping("/proveedor/{proveedorId}/pendientes")
    public ResponseEntity<SelviApiResponse<List<Reserva>>> obtenerSolicitudesPendientes(@PathVariable String proveedorId) {
        return ResponseEntity.ok(SelviApiResponse.success(reservaService.obtenerSolicitudesPendientes(proveedorId)));
    }
    
    private String getProveedorIdFromAuth(Authentication auth) {
        return "temp-proveedor-id";
    }
}