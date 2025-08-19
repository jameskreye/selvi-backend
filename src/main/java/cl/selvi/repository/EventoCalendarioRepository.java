package cl.selvi.repository;

import cl.selvi.domain.EventoCalendario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventoCalendarioRepository extends JpaRepository<EventoCalendario, String> {
    
    Optional<EventoCalendario> findByPropiedadIdAndEventoId(String propiedadId, String eventoId);
    
    List<EventoCalendario> findByPropiedadIdAndFechaInicioAfter(String propiedadId, LocalDateTime fecha);
    
    @Query("SELECT e FROM EventoCalendario e WHERE e.propiedadId = :propiedadId AND e.fechaInicio > :fechaFin ORDER BY e.fechaInicio ASC LIMIT 1")
    Optional<EventoCalendario> findSiguienteEvento(@Param("propiedadId") String propiedadId, @Param("fechaFin") LocalDateTime fechaFin);
    
    List<EventoCalendario> findByPropiedadIdAndLimpiezaProgramadaFalse(String propiedadId);
}