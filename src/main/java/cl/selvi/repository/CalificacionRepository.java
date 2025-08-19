package cl.selvi.repository;

import cl.selvi.domain.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalificacionRepository extends JpaRepository<Calificacion, String> {
    List<Calificacion> findByCalificadoId(String calificadoId);
    boolean existsByReservaIdAndCalificadorId(String reservaId, String calificadorId);
}