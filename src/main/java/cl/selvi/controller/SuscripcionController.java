package cl.selvi.controller;

import cl.selvi.domain.Suscripcion;
import cl.selvi.dto.ApiResponse;
import cl.selvi.dto.SuscripcionResponse;
import cl.selvi.dto.request.SuscripcionCreateRequest;
import cl.selvi.exception.BusinessRuleException;
import cl.selvi.exception.ResourceNotFoundException;
import cl.selvi.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/suscripciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SuscripcionController {
    
    private final SuscripcionRepository suscripcionRepository;
    
    @PostMapping("/crear")
    public ResponseEntity<ApiResponse<SuscripcionResponse>> crearSuscripcion(@Valid @RequestBody SuscripcionCreateRequest request) {
        if (suscripcionRepository.existsByUsuarioIdAndActivaTrue(request.getUsuarioId())) {
            throw new BusinessRuleException("Usuario ya tiene suscripción activa");
        }
        
        Suscripcion suscripcion = new Suscripcion();
        suscripcion.setUsuarioId(request.getUsuarioId());
        suscripcion.setTipo(request.getTipo());
        suscripcion.setDescuento(request.getTipo().getDescuentoBase());
        suscripcion.setServiciosIncluidos(request.getTipo().getServiciosPorMes());
        
        LocalDateTime vencimiento = switch (request.getTipo()) {
            case SEMANAL -> LocalDateTime.now().plusWeeks(1);
            case QUINCENAL -> LocalDateTime.now().plusWeeks(2);
            case MENSUAL -> LocalDateTime.now().plusMonths(1);
            default -> LocalDateTime.now().plusMonths(1);
        };
        suscripcion.setFechaVencimiento(vencimiento);
        
        Double montoBase = switch (request.getTipo()) {
            case SEMANAL, QUINCENAL, MENSUAL -> 50000.0;
            case AIRBNB_BASICO -> 35000.0;
            case AIRBNB_PREMIUM -> 32000.0;
            case AIRBNB_ENTERPRISE -> 28000.0;
        };
        suscripcion.setMontoMensual(montoBase * request.getTipo().getServiciosPorMes());
        
        Suscripcion saved = suscripcionRepository.save(suscripcion);
        SuscripcionResponse response = SuscripcionResponse.crear(saved);
        
        return ResponseEntity.ok(ApiResponse.success("Suscripción creada exitosamente", response));
    }
    
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ApiResponse<SuscripcionResponse>> obtenerSuscripcionUsuario(@PathVariable Long usuarioId) {
        Optional<Suscripcion> suscripcion = suscripcionRepository.findByUsuarioIdAndActivaTrue(usuarioId);
        
        if (suscripcion.isPresent()) {
            SuscripcionResponse response = SuscripcionResponse.crear(suscripcion.get());
            return ResponseEntity.ok(ApiResponse.success("Suscripción encontrada", response));
        } else {
            return ResponseEntity.ok(ApiResponse.success("Usuario no tiene suscripción activa"));
        }
    }
    
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<ApiResponse<Void>> cancelarSuscripcion(@PathVariable Long id) {
        Suscripcion suscripcion = suscripcionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Suscripción", id));
        
        suscripcion.setActiva(false);
        suscripcionRepository.save(suscripcion);
        
        return ResponseEntity.ok(ApiResponse.success("Suscripción cancelada exitosamente"));
    }
}