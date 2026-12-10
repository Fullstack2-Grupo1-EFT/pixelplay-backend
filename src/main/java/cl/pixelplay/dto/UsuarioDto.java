package cl.pixelplay.dto;

import cl.pixelplay.model.Rol;
import cl.pixelplay.model.Usuario;

// Vista pública del usuario: nunca incluye el hash de la contraseña
public record UsuarioDto(Long id, String nombre, String email, Rol rol) {

    public static UsuarioDto de(Usuario usuario) {
        return new UsuarioDto(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol());
    }
}
