package cl.selvi.repository;

import cl.selvi.domain.PagoMercadoPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagoMercadoPagoRepository extends JpaRepository<PagoMercadoPago, String> {
    Optional<PagoMercadoPago> findByReservaId(String reservaId);
    Optional<PagoMercadoPago> findByPaymentId(String paymentId);
    Optional<PagoMercadoPago> findByPreferenceId(String preferenceId);
    List<PagoMercadoPago> findByUsuarioId(String usuarioId);
    List<PagoMercadoPago> findByEstado(PagoMercadoPago.EstadoPago estado);
    List<PagoMercadoPago> findByMetodoPago(PagoMercadoPago.MetodoPago metodoPago);
}