package cl.pixelplay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CompraRequest(
        @NotEmpty(message = "El carrito está vacío")
        List<@Valid Item> items) {

    public record Item(
            @NotNull(message = "Falta el producto")
            @Schema(example = "1")
            Long productoId,

            @NotNull(message = "Falta la cantidad")
            @Min(value = 1, message = "La cantidad mínima es 1")
            @Schema(example = "2")
            Integer cantidad) {
    }
}
