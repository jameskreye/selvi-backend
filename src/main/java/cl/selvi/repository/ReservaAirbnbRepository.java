package cl.selvi.repository;

import cl.selvi.domain.ReservaAirbnb;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservaAirbnbRepository extends JpaRepository<ReservaAirbnb, String> {
    List<ReservaAirbnb> findByPropiedadId(String propiedadId);
    List<ReservaAirbnb> findByEstado(ReservaAirbnb.EstadoLimpiezaAirbnb estado);
}