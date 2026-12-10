package cl.pixelplay.controller;

import cl.pixelplay.dto.LoginRequest;
import cl.pixelplay.dto.LoginResponse;
import cl.pixelplay.dto.RegistroRequest;
import cl.pixelplay.dto.UsuarioDto;
import cl.pixelplay.service.AuthService;
import cl.pixelplay.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "1. Autenticación", description = "Inicio de sesión con JWT y registro de clientes")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    @Operation(summary = "Iniciar sesión", description = "Devuelve un JWT firmado (HS256) con el rol del usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token emitido"),
            @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest datos) {
        return ResponseEntity.ok(authService.login(datos));
    }

    @Operation(summary = "Registrar cliente", description = "Crea una cuenta con rol CLIENTE; la contraseña se guarda con BCrypt")
    @PostMapping("/registro")
    public ResponseEntity<UsuarioDto> registrar(@Valid @RequestBody RegistroRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(datos));
    }

    @Operation(summary = "Usuario de la sesión actual", security = @SecurityRequirement(name = "bearer"))
    @GetMapping("/yo")
    public ResponseEntity<UsuarioDto> yo(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(UsuarioDto.de(usuarioService.obtenerPorEmail(jwt.getSubject())));
    }
}
