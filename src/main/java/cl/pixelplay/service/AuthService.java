package cl.pixelplay.service;

import cl.pixelplay.dto.LoginRequest;
import cl.pixelplay.dto.LoginResponse;
import cl.pixelplay.dto.RegistroRequest;
import cl.pixelplay.dto.UsuarioDto;
import cl.pixelplay.exception.CredencialesInvalidasException;
import cl.pixelplay.exception.ReglaNegocioException;
import cl.pixelplay.model.Rol;
import cl.pixelplay.model.Usuario;
import cl.pixelplay.repository.UsuarioRepository;
import cl.pixelplay.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    // Mismo mensaje si el correo no existe o la contraseña no coincide: no revela qué cuentas existen
    public LoginResponse login(LoginRequest datos) {
        Usuario usuario = usuarioRepo.findByEmailIgnoreCase(datos.email().trim())
                .filter(u -> passwordEncoder.matches(datos.password(), u.getPasswordHash()))
                .orElseThrow(CredencialesInvalidasException::new);
        return new LoginResponse(tokenService.generar(usuario), tokenService.segundosVigencia(), UsuarioDto.de(usuario));
    }

    // El registro público siempre crea CLIENTE; solo un ADMIN puede cambiar roles
    @Transactional
    public UsuarioDto registrar(RegistroRequest datos) {
        String email = datos.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepo.existsByEmailIgnoreCase(email)) {
            throw new ReglaNegocioException("Ya existe una cuenta con el correo " + email);
        }
        Usuario usuario = Usuario.builder()
                .nombre(datos.nombre().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(datos.password()))
                .rol(Rol.CLIENTE)
                .build();
        return UsuarioDto.de(usuarioRepo.save(usuario));
    }
}
