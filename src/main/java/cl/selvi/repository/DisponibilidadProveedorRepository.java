package cl.selvi.repository;

import cl.selvi.domain.DisponibilidadProveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface DisponibilidadProveedorRepository extends JpaRepository<DisponibilidadProveedor, String> {
    
    List<DisponibilidadProveedor> findByProveedorIdAndFecha(String proveedorId, LocalDate fecha);
    
    @Query("SELECT d FROM DisponibilidadProveedor d WHERE d.proveedorId = :proveedorId AND d.fecha = :fecha AND d.horaInicio <= :hora AND d.horaFin >= :hora AND d.disponible = true")
    List<DisponibilidadProveedor> findDisponibleEnHorario(@Param("proveedorId") String proveedorId, @Param("fecha") LocalDate fecha, @Param("hora") LocalTime hora);
    
    List<DisponibilidadProveedor> findByProveedorIdAndFechaBetween(String proveedorId, LocalDate fechaInicio, LocalDate fechaFin);
}