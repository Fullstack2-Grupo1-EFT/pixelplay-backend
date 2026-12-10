package cl.pixelplay.repository;

import cl.pixelplay.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoriaId(Long categoriaId);

    List<Producto> findByDestacadoTrue();

    boolean existsByCategoriaId(Long categoriaId);
}
