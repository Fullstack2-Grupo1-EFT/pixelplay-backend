package cl.pixelplay.service;

import cl.pixelplay.exception.RecursoNoEncontradoException;
import cl.pixelplay.exception.ReglaNegocioException;
import cl.pixelplay.model.Categoria;
import cl.pixelplay.repository.CategoriaRepository;
import cl.pixelplay.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepo;
    private final ProductoRepository productoRepo;

    public List<Categoria> listar() {
        return categoriaRepo.findAll();
    }

    public Categoria obtener(Long id) {
        return categoriaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada con ID: " + id));
    }

    @Transactional
    public Categoria crear(Categoria categoria) {
        String nombre = categoria.getNombre().trim();
        if (categoriaRepo.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe la categoría " + nombre);
        }
        return categoriaRepo.save(Categoria.builder().nombre(nombre).build());
    }

    @Transactional
    public Categoria actualizar(Long id, Categoria datos) {
        Categoria categoria = obtener(id);
        String nombre = datos.getNombre().trim();
        if (categoriaRepo.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe la categoría " + nombre);
        }
        categoria.setNombre(nombre);
        return categoriaRepo.save(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = obtener(id);
        if (productoRepo.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("La categoría " + categoria.getNombre()
                    + " tiene productos asociados; muévalos o elimínelos primero");
        }
        categoriaRepo.delete(categoria);
    }
}
