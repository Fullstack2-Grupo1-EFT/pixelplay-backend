package cl.pixelplay.service;

import cl.pixelplay.exception.RecursoNoEncontradoException;
import cl.pixelplay.model.Producto;
import cl.pixelplay.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepo;
    private final CategoriaService categoriaService;

    public List<Producto> listar(Long categoriaId, Boolean destacados) {
        if (Boolean.TRUE.equals(destacados)) {
            return productoRepo.findByDestacadoTrue();
        }
        if (categoriaId != null) {
            return productoRepo.findByCategoriaId(categoriaId);
        }
        return productoRepo.findAll();
    }

    public Producto obtener(Long id) {
        return productoRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con ID: " + id));
    }

    @Transactional
    public Producto crear(Producto producto) {
        producto.setId(null);
        copiarRelacionesYValores(producto, producto);
        return productoRepo.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, Producto datos) {
        Producto producto = obtener(id);
        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        producto.setImagen(datos.getImagen());
        producto.setVideo(datos.getVideo());
        copiarRelacionesYValores(datos, producto);
        return productoRepo.save(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        productoRepo.delete(obtener(id));
    }

    // La categoría llega solo con su id: se reemplaza por la entidad real (404 si no existe)
    private void copiarRelacionesYValores(Producto origen, Producto destino) {
        destino.setNombre(origen.getNombre().trim());
        destino.setCategoria(categoriaService.obtener(origen.getCategoria().getId()));
        destino.setDestacado(Boolean.TRUE.equals(origen.getDestacado()));
        destino.setImagenes(origen.getImagenes() == null ? new ArrayList<>() : new ArrayList<>(origen.getImagenes()));
    }
}
