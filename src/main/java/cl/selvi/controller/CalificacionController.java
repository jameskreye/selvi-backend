package cl.selvi.controller;

import cl.selvi.domain.Calificacion;
import cl.selvi.dto.ApiResponse;
import cl.selvi.services.CalificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/calificaciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CalificacionController {
    
    private final CalificacionService calificacionService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<Calificacion>> crearCalificacion(@Valid @RequestBody Calificacion calificacion) {
        try {
            Calificacion saved = calificacionService.crearCalificacion(calificacion);
            return ResponseEntity.ok(ApiResponse.success("Calificación creada exitosamente", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/{calificadoId}")
    public ResponseEntity<ApiResponse<List<Calificacion>>> obtenerCalificaciones(@PathVariable String calificadoId) {
        List<Calificacion> calificaciones = calificacionService.obtenerCalificaciones(calificadoId);
        return ResponseEntity.ok(ApiResponse.success("Calificaciones obtenidas", calificaciones));
    }
}