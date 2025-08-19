package cl.selvi.services;

import cl.selvi.domain.ReferidoUsuario;
import cl.selvi.domain.Usuario;
import cl.selvi.repository.ReferidoUsuarioRepository;
import cl.selvi.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class ReferidoService {
    
    private final ReferidoUsuarioRepository referidoRepository;
    private final UsuarioRepository usuarioRepository;
    
    /**
     * GENERACIÓN DE CÓDIGO DE REFERIDO
     * - Formato: NOMBRE + 3 dígitos (ej: MARIA123)
     * - Verifica unicidad en base de datos
     * - Cada usuario tiene su código personal para compartir
     */
    public String generarCodigoReferido(String nombre) {
        String base = nombre.replaceAll("[^a-zA-Z]", "").toUpperCase();
        if (base.length() > 4) base = base.substring(0, 4);
        
        Random random = new Random();
        String codigo = base + random.nextInt(1000);
        
        // Verificar que no exista
        while (referidoRepository.findByCodigoReferido(codigo).isPresent()) {
            codigo = base + random.nextInt(1000);
        }
        
        return codigo;
    }
    
    public void procesarReferido(String usuarioReferidoId, String codigoReferido) {
        if (codigoReferido == null || codigoReferido.isEmpty()) return;
        
        Usuario usuarioReferidor = usuarioRepository.findByMiCodigoReferido(codigoReferido)
                .orElse(null);
        
        if (usuarioReferidor == null) return;
        
        ReferidoUsuario referido = new ReferidoUsuario();
        referido.setUsuarioReferidorId(usuarioReferidor.getId());
        referido.setUsuarioReferidoId(usuarioReferidoId);
        referido.setCodigoReferido(codigoReferido);
        
        referidoRepository.save(referido);
    }
    
    /**
     * ACTIVACIÓN DE BONUS POR REFERIDO
     * - Se activa cuando el usuario referido usa su PRIMER servicio
     * - Referidor recibe: $5.000 en crédito
     * - Referido recibe: $3.000 en crédito
     * - Créditos se aplican automáticamente en futuras reservas
     */
    public void activarBonusReferido(String usuarioReferidoId, String reservaId) {
        ReferidoUsuario referido = referidoRepository.findByUsuarioReferidoId(usuarioReferidoId)
                .orElse(null);
        
        // Solo activar si está pendiente (primer servicio)
        if (referido == null || referido.getEstado() != ReferidoUsuario.EstadoReferido.PENDIENTE) {
            return;
        }
        
        // Activar bonus
        referido.setEstado(ReferidoUsuario.EstadoReferido.ACTIVADO);
        referido.setFechaPrimerServicio(LocalDateTime.now());
        referido.setReservaActivadoraId(reservaId);
        
        // APLICAR CRÉDITOS A AMBOS USUARIOS
        Usuario referidor = usuarioRepository.findById(referido.getUsuarioReferidorId())
                .orElseThrow(() -> new RuntimeException("Usuario referidor no encontrado"));
        Usuario referidoUser = usuarioRepository.findById(usuarioReferidoId)
                .orElseThrow(() -> new RuntimeException("Usuario referido no encontrado"));
        
        referidor.setCreditoAcumulado(referidor.getCreditoAcumulado() + referido.getBonusReferidor());
        referidor.setReferidosExitosos(referidor.getReferidosExitosos() + 1);
        
        referidoUser.setCreditoAcumulado(referidoUser.getCreditoAcumulado() + referido.getBonusReferido());
        
        usuarioRepository.save(referidor);
        usuarioRepository.save(referidoUser);
        
        referido.setEstado(ReferidoUsuario.EstadoReferido.BONUS_APLICADO);
        referido.setFechaBonusAplicado(LocalDateTime.now());
        
        referidoRepository.save(referido);
    }
}