package cl.pixelplay.service;

import cl.pixelplay.dto.UsuarioDto;
import cl.pixelplay.dto.UsuarioUpdateRequest;
import cl.pixelplay.exception.RecursoNoEncontradoException;
import cl.pixelplay.exception.ReglaNegocioException;
import cl.pixelplay.model.Rol;
import cl.pixelplay.model.Usuario;
import cl.pixelplay.repository.CompraRepository;
import cl.pixelplay.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepo;
    private final CompraRepository compraRepo;

    public List<UsuarioDto> listar() {
        return usuarioRepo.findAll().stream().map(UsuarioDto::de).toList();
    }

    public Usuario obtener(Long id) {
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con ID: " + id));
    }

    public Usuario obtenerPorEmail(String email) {
        return usuarioRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + email));
    }

    @Transactional
    public UsuarioDto actualizar(Long id, UsuarioUpdateRequest datos) {
        Usuario usuario = obtener(id);
        if (usuario.getRol() == Rol.ADMIN && datos.rol() != Rol.ADMIN && esUltimoAdmin()) {
            throw new ReglaNegocioException("No se puede quitar el rol al último administrador");
        }
        usuario.setNombre(datos.nombre().trim());
        usuario.setRol(datos.rol());
        return UsuarioDto.de(usuarioRepo.save(usuario));
    }

    @Transactional
    public void eliminar(Long id, String emailSolicitante) {
        Usuario usuario = obtener(id);
        if (usuario.getEmail().equalsIgnoreCase(emailSolicitante)) {
            throw new ReglaNegocioException("No puede eliminar su propia cuenta");
        }
        if (usuario.getRol() == Rol.ADMIN && esUltimoAdmin()) {
            throw new ReglaNegocioException("No se puede eliminar al último administrador");
        }
        if (compraRepo.existsByUsuarioId(id)) {
            throw new ReglaNegocioException("El usuario tiene compras registradas y no se puede eliminar");
        }
        usuarioRepo.delete(usuario);
    }

    private boolean esUltimoAdmin() {
        return usuarioRepo.countByRol(Rol.ADMIN) <= 1;
    }
}
