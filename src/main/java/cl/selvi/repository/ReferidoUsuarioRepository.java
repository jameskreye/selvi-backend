package cl.selvi.repository;

import cl.selvi.domain.ReferidoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReferidoUsuarioRepository extends JpaRepository<ReferidoUsuario, Long> {
    List<ReferidoUsuario> findByUsuarioReferidorId(Long usuarioReferidorId);
    Optional<ReferidoUsuario> findByUsuarioReferidoId(Long usuarioReferidoId);
    Optional<ReferidoUsuario> findByCodigoReferido(String codigoReferido);
    List<ReferidoUsuario> findByEstado(ReferidoUsuario.EstadoReferido estado);
}