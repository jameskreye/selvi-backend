package cl.selvi.repository;

import cl.selvi.domain.Suscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SuscripcionRepository extends JpaRepository<Suscripcion, Long> {
    Optional<Suscripcion> findByUsuarioIdAndActivaTrue(Long usuarioId);
    boolean existsByUsuarioIdAndActivaTrue(Long usuarioId);
}