package cl.pixelplay.service;

import cl.pixelplay.dto.CompraRequest;
import cl.pixelplay.exception.ReglaNegocioException;
import cl.pixelplay.model.Compra;
import cl.pixelplay.model.CompraItem;
import cl.pixelplay.model.Producto;
import cl.pixelplay.model.Usuario;
import cl.pixelplay.repository.CompraRepository;
import cl.pixelplay.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CompraService {

    private final CompraRepository compraRepo;
    private final ProductoRepository productoRepo;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;

    /**
     * Regla de negocio transaccional (equivale al CU-04 de AndesDrive): valida el stock de cada producto,
     * lo descuenta y calcula el total con los precios de la base. Si un producto no alcanza, no se guarda nada.
     */
    @Transactional
    public Compra comprar(String emailUsuario, CompraRequest pedido) {
        Usuario usuario = usuarioService.obtenerPorEmail(emailUsuario);

        // Si el mismo producto viene dos veces, se suman las cantidades
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        pedido.items().forEach(i -> cantidades.merge(i.productoId(), i.cantidad(), Integer::sum));

        Compra compra = Compra.builder().usuario(usuario).build();
        int total = 0;
        int unidades = 0;

        for (Map.Entry<Long, Integer> entrada : cantidades.entrySet()) {
            Producto producto = productoService.obtener(entrada.getKey());
            int cantidad = entrada.getValue();
            if (producto.getStock() < cantidad) {
                throw new ReglaNegocioException("Stock insuficiente para " + producto.getNombre()
                        + " (disponible: " + producto.getStock() + ", solicitado: " + cantidad + ")");
            }
            producto.setStock(producto.getStock() - cantidad);
            productoRepo.save(producto);

            int subtotal = producto.getPrecio() * cantidad;
            compra.agregarItem(CompraItem.builder()
                    .productoId(producto.getId())
                    .nombre(producto.getNombre())
                    .precioUnitario(producto.getPrecio())
                    .cantidad(cantidad)
                    .subtotal(subtotal)
                    .build());
            total += subtotal;
            unidades += cantidad;
        }

        compra.setTotal(total);
        compra.setUnidades(unidades);
        return compraRepo.save(compra);
    }

    public List<Compra> listarDelUsuario(String emailUsuario) {
        Usuario usuario = usuarioService.obtenerPorEmail(emailUsuario);
        return compraRepo.findByUsuarioIdOrderByFechaDesc(usuario.getId());
    }

    public List<Compra> listarTodas() {
        return compraRepo.findAllByOrderByFechaDesc();
    }
}
