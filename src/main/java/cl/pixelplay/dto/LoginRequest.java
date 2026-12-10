package cl.pixelplay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Schema(example = "cliente@duoc.cl")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        String password) {
}
