package cl.selvi.controller;

import cl.selvi.domain.Servicio;
import cl.selvi.domain.Proveedor;
import cl.selvi.dto.ApiResponse;
import cl.selvi.repository.ServicioRepository;
import cl.selvi.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/servicios")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ServicioController {
    
    private final ServicioRepository servicioRepository;
    private final ProveedorRepository proveedorRepository;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Servicio>>> obtenerServicios() {
        List<Servicio> servicios = servicioRepository.findByActivoTrue();
        return ResponseEntity.ok(ApiResponse.success("Servicios obtenidos", servicios));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Servicio>> obtenerServicio(@PathVariable Long id) {
        Servicio servicio = servicioRepository.findById(id).get();
        return ResponseEntity.ok(ApiResponse.success("Servicio obtenidos", servicio));
    }
    
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<ApiResponse<List<Servicio>>> obtenerServiciosPorCategoria(@PathVariable String categoria) {
        Servicio.CategoriaServicio cat = Servicio.CategoriaServicio.valueOf(categoria.toUpperCase());
        List<Servicio> servicios = servicioRepository.findByCategoriaAndActivoTrue(cat);
        return ResponseEntity.ok(ApiResponse.success("Servicios por categoría", servicios));
    }
    
    @GetMapping("/buscar")
    public ResponseEntity<ApiResponse<List<Proveedor>>> buscarProveedores(
            @RequestParam String servicio,
            @RequestParam(required = false) String zona) {
        
        List<Proveedor> proveedores;
        if (zona != null && !zona.isEmpty()) {
            proveedores = proveedorRepository.findByServicioAndZona(servicio, zona);
        } else {
            proveedores = proveedorRepository.findByServiciosOfrecidosContainingAndActivoTrue(servicio);
        }
        
        return ResponseEntity.ok(ApiResponse.success("Proveedores encontrados", proveedores));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Servicio>> crearServicio(@RequestBody Servicio servicio) {
        try {
            Servicio saved = servicioRepository.save(servicio);
            return ResponseEntity.ok(ApiResponse.success("Servicio creado exitosamente", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}