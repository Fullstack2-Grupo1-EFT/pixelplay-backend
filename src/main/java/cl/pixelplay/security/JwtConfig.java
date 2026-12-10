package cl.pixelplay.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * Codificador y decodificador JWT incluidos en Spring Security (Nimbus JOSE), firmados con HMAC-SHA256.
 * La clave viene de PIXELPLAY_JWT_SECRETO; nunca se escribe en el código ni en el repositorio.
 */
@Slf4j
@Configuration
public class JwtConfig {

    private static final int BYTES_MINIMOS = 32;

    @Bean
    public SecretKey claveJwt(@Value("${pixelplay.jwt.secreto:}") String secreto) {
        byte[] bytes;
        if (secreto == null || secreto.isBlank()) {
            bytes = new byte[BYTES_MINIMOS];
            new SecureRandom().nextBytes(bytes);
            log.warn("PIXELPLAY_JWT_SECRETO no está definida: se usa una clave aleatoria y los tokens se invalidan al reiniciar");
        } else {
            bytes = secreto.getBytes(StandardCharsets.UTF_8);
            if (bytes.length < BYTES_MINIMOS) {
                throw new IllegalStateException("PIXELPLAY_JWT_SECRETO debe tener al menos " + BYTES_MINIMOS + " caracteres");
            }
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey claveJwt) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveJwt));
    }

    // Valida firma y vencimiento (exp) de cada token recibido en Authorization: Bearer
    @Bean
    public JwtDecoder jwtDecoder(SecretKey claveJwt) {
        return NimbusJwtDecoder.withSecretKey(claveJwt).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
