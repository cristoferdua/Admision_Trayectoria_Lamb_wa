package pe.edu.upeu.lamb.notificacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.lamb.notificacion.entity.Notificacion;

import java.util.List;
import java.util.Optional;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    boolean existsByReferencia(String referencia);

    Optional<Notificacion> findByReferencia(String referencia);

    List<Notificacion> findAllByOrderByIdDesc();
}
