package cl.selvi.controller;

import cl.selvi.domain.Servicio;
import cl.selvi.domain.Proveedor;

import cl.selvi.dto.SelviApiResponse;
import cl.selvi.repository.ServicioRepository;
import cl.selvi.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicios")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ServicioController {

    private final ServicioRepository servicioRepository;
    private final ProveedorRepository proveedorRepository;
    
    @GetMapping
    public ResponseEntity<SelviApiResponse<List<Servicio>>> obtenerServicios() {
        List<Servicio> servicios = servicioRepository.findByActivoTrue();
        return ResponseEntity.ok(SelviApiResponse.success("Servicios obtenidos", servicios));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SelviApiResponse<Servicio>> obtenerServicio(@PathVariable String id) {
        return servicioRepository.findById(id)
                .map(servicio -> ResponseEntity.ok(SelviApiResponse.success("Servicio obtenido", servicio)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<SelviApiResponse<List<Servicio>>> obtenerServiciosPorCategoria(@PathVariable String categoria) {
        Servicio.CategoriaServicio cat = Servicio.CategoriaServicio.valueOf(categoria.toUpperCase());
        List<Servicio> servicios = servicioRepository.findByCategoriaAndActivoTrue(cat);
        return ResponseEntity.ok(SelviApiResponse.success("Servicios por categoría", servicios));
    }
    
    @GetMapping("/buscar")
    public ResponseEntity<SelviApiResponse<List<Proveedor>>> buscarProveedores(
            @RequestParam String servicio,
            @RequestParam(required = false) String zona) {
        
        List<Proveedor> proveedores;
        if (zona != null && !zona.isEmpty()) {
            proveedores = proveedorRepository.findByServicioAndZona(servicio, zona);
        } else {
            proveedores = proveedorRepository.findByServiciosOfrecidosContainingAndActivoTrue(servicio);
        }
        
        return ResponseEntity.ok(SelviApiResponse.success("Proveedores encontrados", proveedores));
    }
    
    @PostMapping
    public ResponseEntity<SelviApiResponse<Servicio>> crearServicio(@RequestBody Servicio servicio) {
        try {
            Servicio saved = servicioRepository.save(servicio);
            return ResponseEntity.ok(SelviApiResponse.success("Servicio creado exitosamente", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(SelviApiResponse.error(e.getMessage()));
        }
    }
}