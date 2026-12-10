package cl.pixelplay.config;

import cl.pixelplay.model.Categoria;
import cl.pixelplay.model.Producto;
import cl.pixelplay.model.Rol;
import cl.pixelplay.model.Usuario;
import cl.pixelplay.repository.CategoriaRepository;
import cl.pixelplay.repository.ProductoRepository;
import cl.pixelplay.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/**
 * Carga inicial: el catálogo de Pixel & Play (si no hay categorías) y un administrador (si no hay ninguno).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final CategoriaRepository categoriaRepo;
    private final ProductoRepository productoRepo;
    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${pixelplay.admin.email}")
    private String adminEmail;

    @Value("${pixelplay.admin.password:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        cargarCatalogo();
        crearAdministrador();
    }

    private void cargarCatalogo() {
        if (categoriaRepo.count() > 0) {
            return;
        }
        Categoria juegos = categoriaRepo.save(Categoria.builder().nombre("Juegos de mesa").build());
        Categoria accesorios = categoriaRepo.save(Categoria.builder().nombre("Accesorios de escritorio").build());

        productoRepo.saveAll(List.of(
                Producto.builder()
                        .nombre("Global Warning").precio(15990).stock(10).destacado(true).categoria(juegos)
                        .descripcion("Disfruta con tus amigos colaborando por un mundo más sano")
                        .imagen("/assets/img/JuegoTabla3.jpg")
                        .imagenes(new ArrayList<>(List.of("/assets/img/JuegoTabla1.jpg", "/assets/img/JuegoTabla2.jpg",
                                "/assets/img/JuegoTabla3.jpg")))
                        .build(),
                Producto.builder()
                        .nombre("Playmat").precio(12990).stock(20).destacado(true).categoria(accesorios)
                        .descripcion("Maximiza la precisión de tu ratón y protege tu escritorio")
                        .imagen("/assets/img/Playmat1.png")
                        .imagenes(new ArrayList<>(List.of("/assets/img/Playmat1.png", "/assets/img/Playmat2.png",
                                "/assets/img/Playmat3.png")))
                        .video("/assets/vid/PlaymatVideo1.mp4")
                        .build(),
                Producto.builder()
                        .nombre("Porta Lápices").precio(5990).stock(2).destacado(false).categoria(accesorios)
                        .descripcion("Mantén ordenado tu escritorio, y luce a la moda")
                        .imagen("/assets/img/Portalapices1.png")
                        .imagenes(new ArrayList<>(List.of("/assets/img/Portalapices1.png", "/assets/img/Portalapices2.png",
                                "/assets/img/Portalapices3.png")))
                        .build()));
        log.info("Catálogo inicial cargado: 2 categorías y 3 productos");
    }

    private void crearAdministrador() {
        if (usuarioRepo.countByRol(Rol.ADMIN) > 0) {
            return;
        }
        String password = adminPassword;
        if (password == null || password.isBlank()) {
            byte[] bytes = new byte[12];
            new SecureRandom().nextBytes(bytes);
            password = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            // Se muestra una sola vez: definir PIXELPLAY_ADMIN_PASSWORD para fijarla de antemano
            log.warn("Administrador creado: {} con contraseña generada {} (se muestra solo esta vez)", adminEmail, password);
        } else {
            log.info("Administrador creado: {}", adminEmail);
        }
        usuarioRepo.save(Usuario.builder()
                .nombre("Administrador")
                .email(adminEmail.trim().toLowerCase(Locale.ROOT))
                .passwordHash(passwordEncoder.encode(password))
                .rol(Rol.ADMIN)
                .build());
    }
}
