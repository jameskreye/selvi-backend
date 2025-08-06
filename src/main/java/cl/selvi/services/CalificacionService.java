package cl.selvi.services;

import cl.selvi.domain.Calificacion;
import cl.selvi.domain.Usuario;
import cl.selvi.domain.Proveedor;
import cl.selvi.repository.CalificacionRepository;
import cl.selvi.repository.UsuarioRepository;
import cl.selvi.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CalificacionService {
    
    private final CalificacionRepository calificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProveedorRepository proveedorRepository;
    
    public Calificacion crearCalificacion(Calificacion calificacion) {
        if (calificacionRepository.existsByReservaIdAndCalificadorId(
                calificacion.getReservaId(), calificacion.getCalificadorId())) {
            throw new RuntimeException("Ya has calificado esta reserva");
        }
        
        Calificacion saved = calificacionRepository.save(calificacion);
        actualizarPromedioCalificaciones(calificacion.getCalificadoId(), calificacion.getTipoCalificador());
        
        return saved;
    }
    
    private void actualizarPromedioCalificaciones(String calificadoId, Calificacion.TipoCalificador tipoCalificado) {
        List<Calificacion> calificaciones = calificacionRepository.findByCalificadoId(calificadoId);
        
        if (!calificaciones.isEmpty()) {
            double promedio = calificaciones.stream()
                .mapToInt(Calificacion::getPuntuacion)
                .average()
                .orElse(0.0);
            
            if (tipoCalificado == Calificacion.TipoCalificador.USUARIO) {
                // El calificado es un proveedor
                Proveedor proveedor = proveedorRepository.findById(Long.parseLong(calificadoId))
                    .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
                proveedor.setCalificacionPromedio(promedio);
                proveedor.setTotalCalificaciones(calificaciones.size());
                proveedorRepository.save(proveedor);
            } else {
                // El calificado es un usuario
                Usuario usuario = usuarioRepository.findById(Long.parseLong(calificadoId))
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                usuario.setCalificacionPromedio(promedio);
                usuario.setTotalCalificaciones(calificaciones.size());
                usuarioRepository.save(usuario);
            }
        }
    }
    
    public List<Calificacion> obtenerCalificaciones(String calificadoId) {
        return calificacionRepository.findByCalificadoId(calificadoId);
    }
}