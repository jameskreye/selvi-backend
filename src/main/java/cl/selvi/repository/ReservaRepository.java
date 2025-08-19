package cl.selvi.repository;

import cl.selvi.domain.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, String> {
    List<Reserva> findByUsuarioIdOrderByFechaCreacionDesc(String usuarioId);
    List<Reserva> findByProveedorIdOrderByFechaCreacionDesc(String proveedorId);
    List<Reserva> findByProveedorIdAndEstado(String proveedorId, Reserva.EstadoReserva estado);
}