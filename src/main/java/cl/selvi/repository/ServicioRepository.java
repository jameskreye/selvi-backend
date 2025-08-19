package cl.selvi.repository;

import cl.selvi.domain.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, String> {

    List<Servicio> findByCategoriaAndActivoTrue(Servicio.CategoriaServicio categoria);
    List<Servicio> findByActivoTrue();
}