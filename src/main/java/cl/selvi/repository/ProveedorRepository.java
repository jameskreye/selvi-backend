package cl.selvi.repository;

import cl.selvi.domain.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, String> {
    Optional<Proveedor> findByEmail(String email);
    boolean existsByEmail(String email);
    
    @Query("SELECT p FROM Proveedor p JOIN p.serviciosOfrecidos s JOIN p.zonasDisponibles z WHERE s = :servicio AND z = :zona AND p.activo = true")
    List<Proveedor> findByServicioAndZona(@Param("servicio") String servicio, @Param("zona") String zona);
    
    @Query("SELECT p FROM Proveedor p JOIN p.serviciosOfrecidos s WHERE s = :servicio AND p.activo = true")
    List<Proveedor> findByServiciosOfrecidosContainingAndActivoTrue(@Param("servicio") String servicio);
}