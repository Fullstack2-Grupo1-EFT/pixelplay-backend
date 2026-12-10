package cl.pixelplay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Mismas reglas que las validaciones de la página (Sumativa 1 y P&P)
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñ\\s]{3,100}$",
                message = "Ingresa un nombre válido (solo letras, mínimo 3 caracteres)")
        @Schema(example = "Ana Rojas")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Pattern(regexp = "^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$",
                message = "Solo se aceptan correos @duoc.cl, @profesor.duoc.cl o @gmail.com")
        @Schema(example = "ana@duoc.cl")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).{8,72}$",
                message = "Debe tener entre 8 y 72 caracteres, una mayúscula y un número")
        String password) {
}
