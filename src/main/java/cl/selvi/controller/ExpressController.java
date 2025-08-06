package cl.selvi.controller;

import cl.selvi.domain.ServicioExpress;
import cl.selvi.dto.ApiResponse;
import cl.selvi.dto.request.CrearServicioExpressRequest;
import cl.selvi.services.ExpressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/express")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ExpressController {
    
    private final ExpressService expressService;
    
    @PostMapping("/crear")
    public ResponseEntity<ApiResponse<ServicioExpress>> crearServicioExpress(@Valid @RequestBody CrearServicioExpressRequest request) {
        try {
            ServicioExpress express = expressService.crearServicioExpress(request.getReservaId(), request.getMotivoUrgencia());
            expressService.buscarProveedorExpress(express.getId());
            
            return ResponseEntity.ok(ApiResponse.success("Servicio express creado", express));
        } catch (Exception e) {
            // Optionally log the exception here
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/pendientes")
    public ResponseEntity<ApiResponse<List<ServicioExpress>>> obtenerServiciosPendientes() {
        List<ServicioExpress> servicios = expressService.obtenerServiciosExpressPendientes();
        return ResponseEntity.ok(ApiResponse.success("Servicios express pendientes", servicios));
    }
    
    @PostMapping("/{id}/buscar-proveedor")
    public ResponseEntity<ApiResponse<Void>> buscarProveedor(@PathVariable Long id) {
        try {
            expressService.buscarProveedorExpress(id);
            return ResponseEntity.ok(ApiResponse.success("Búsqueda de proveedor iniciada"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}