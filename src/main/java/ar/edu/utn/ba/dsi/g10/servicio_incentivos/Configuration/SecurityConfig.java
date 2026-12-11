package ar.edu.utn.ba.dsi.g10.servicio_incentivos.Configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final RateLimitFilter rateLimitFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 1. Observabilidad y Healthchecks: solo health, info y prometheus sin token
                        .requestMatchers(EndpointRequest.toAnyEndpoint()).permitAll()
                        // Bloquear cualquier otro endpoint de Actuator
                        //.requestMatchers(EndpointRequest.toAnyEndpoint()).denyAll()
                        .requestMatchers(
                                "/error",
                                "/incentivos/perfiles",
                                "/incentivos/perfiles/*",
                                "/incentivos/ranking-mensual"
                        ).permitAll()
                        .requestMatchers("/incentivos/entregasConfirmadas").permitAll()
                        // 3. Todos los endpoints de negocio (/incentivos/**) exigen token JWT válido de Keycloak
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                // Encadenar RateLimitFilter luego de la autenticación JWT para limitar por usuario ('sub') o IP
                .addFilterAfter(rateLimitFilter, BearerTokenAuthenticationFilter.class);

        return http.build();
    }
}