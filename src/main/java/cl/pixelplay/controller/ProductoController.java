package cl.pixelplay.controller;

import cl.pixelplay.model.Producto;
import cl.pixelplay.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "3. Productos", description = "Catálogo: lectura pública; CRUD completo solo ADMIN")
public class ProductoController {

    private final ProductoService productoService;

    @Operation(summary = "Listar productos", description = "Filtros opcionales: categoriaId o destacados=true")
    @GetMapping
    public ResponseEntity<List<Producto>> listar(
            @Parameter(example = "1") @RequestParam(required = false) Long categoriaId,
            @Parameter(example = "true") @RequestParam(required = false) Boolean destacados) {
        return ResponseEntity.ok(productoService.listar(categoriaId, destacados));
    }

    @Operation(summary = "Obtener producto por ID")
    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtener(@Parameter(example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtener(id));
    }

    @Operation(summary = "Crear producto", description = "La categoría se envía anidada: { \"categoria\": { \"id\": 1 } }",
            security = @SecurityRequirement(name = "bearer"))
    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(producto));
    }

    @Operation(summary = "Actualizar producto", security = @SecurityRequirement(name = "bearer"))
    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto) {
        return ResponseEntity.ok(productoService.actualizar(id, producto));
    }

    @Operation(summary = "Eliminar producto", security = @SecurityRequirement(name = "bearer"))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
