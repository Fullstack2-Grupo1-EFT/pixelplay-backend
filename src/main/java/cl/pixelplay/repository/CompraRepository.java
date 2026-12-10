package cl.pixelplay.repository;

import cl.pixelplay.model.Compra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompraRepository extends JpaRepository<Compra, Long> {
    List<Compra> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    List<Compra> findAllByOrderByFechaDesc();

    boolean existsByUsuarioId(Long usuarioId);
}
