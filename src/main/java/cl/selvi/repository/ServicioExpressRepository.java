package cl.selvi.repository;

import cl.selvi.domain.ServicioExpress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServicioExpressRepository extends JpaRepository<ServicioExpress, String> {
    Optional<ServicioExpress> findByReservaId(String reservaId);
    List<ServicioExpress> findByEstado(ServicioExpress.EstadoExpress estado);
}