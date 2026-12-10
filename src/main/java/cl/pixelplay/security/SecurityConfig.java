package cl.pixelplay.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.time.LocalDateTime;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String API = "/api/v1";

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        http
                // API sin estado con token Bearer: no hay cookie de sesión que proteger con CSRF
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                        // Autenticación
                        .requestMatchers(API + "/auth/yo").authenticated()
                        .requestMatchers(HttpMethod.POST, API + "/auth/login", API + "/auth/registro").permitAll()
                        // Catálogo: lectura pública, escritura solo ADMIN
                        .requestMatchers(HttpMethod.GET, API + "/productos/**", API + "/categorias/**").permitAll()
                        .requestMatchers(API + "/productos/**", API + "/categorias/**").hasRole("ADMIN")
                        // Usuarios: solo ADMIN
                        .requestMatchers(API + "/usuarios/**").hasRole("ADMIN")
                        // Compras: comprar y ver las propias con sesión; listado completo solo ADMIN
                        .requestMatchers(HttpMethod.POST, API + "/compras").authenticated()
                        .requestMatchers(HttpMethod.GET, API + "/compras/mias").authenticated()
                        .requestMatchers(API + "/compras/**").hasRole("ADMIN")
                        // Todo lo demás se niega
                        .anyRequest().denyAll())
                .oauth2ResourceServer(rs -> rs
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorRoles()))
                        .authenticationEntryPoint((req, res, ex) ->
                                escribirError(res, HttpServletResponse.SC_UNAUTHORIZED, "No autenticado",
                                        "Debe iniciar sesión o su sesión expiró"))
                        .accessDeniedHandler((req, res, ex) ->
                                escribirError(res, HttpServletResponse.SC_FORBIDDEN, "Acceso denegado",
                                        "No tiene permisos para esta operación")))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                                escribirError(res, HttpServletResponse.SC_UNAUTHORIZED, "No autenticado",
                                        "Debe iniciar sesión o su sesión expiró"))
                        .accessDeniedHandler((req, res, ex) ->
                                escribirError(res, HttpServletResponse.SC_FORBIDDEN, "Acceso denegado",
                                        "No tiene permisos para esta operación")));
        return http.build();
    }

    // Lee el claim "rol" del JWT y lo convierte en la autoridad ROLE_ADMIN o ROLE_CLIENTE
    @Bean
    public JwtAuthenticationConverter convertidorRoles() {
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName(TokenService.CLAIM_ROL);
        autoridades.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(autoridades);
        return convertidor;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Mismo formato JSON que GlobalExceptionHandler; los mensajes son fijos, así que no requieren escape
    private static void escribirError(HttpServletResponse res, int estado, String error, String mensaje) throws IOException {
        res.setStatus(estado);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"timestamp\":\"" + LocalDateTime.now() + "\",\"status\":" + estado
                + ",\"error\":\"" + error + "\",\"mensaje\":\"" + mensaje + "\"}");
    }
}
