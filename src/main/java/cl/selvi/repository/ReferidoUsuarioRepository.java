package cl.selvi.repository;

import cl.selvi.domain.ReferidoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReferidoUsuarioRepository extends JpaRepository<ReferidoUsuario, String> {
    List<ReferidoUsuario> findByUsuarioReferidorId(String usuarioReferidorId);
    Optional<ReferidoUsuario> findByUsuarioReferidoId(String usuarioReferidoId);
    Optional<ReferidoUsuario> findByCodigoReferido(String codigoReferido);
    List<ReferidoUsuario> findByEstado(ReferidoUsuario.EstadoReferido estado);
}