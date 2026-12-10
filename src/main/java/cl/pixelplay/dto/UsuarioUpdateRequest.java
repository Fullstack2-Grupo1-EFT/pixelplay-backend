package cl.pixelplay.dto;

import cl.pixelplay.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
        String nombre,

        @NotNull(message = "El rol es obligatorio (ADMIN o CLIENTE)")
        Rol rol) {
}
