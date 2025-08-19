package cl.selvi.repository;

import cl.selvi.domain.AirbnbPropiedad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AirbnbPropiedadRepository extends JpaRepository<AirbnbPropiedad, String> {
    List<AirbnbPropiedad> findByUsuarioIdAndActivaTrue(String usuarioId);
    List<AirbnbPropiedad> findByActivaTrue();
}