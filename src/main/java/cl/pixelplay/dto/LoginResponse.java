package cl.pixelplay.dto;

public record LoginResponse(String token, long expiraEnSegundos, UsuarioDto usuario) {
}
