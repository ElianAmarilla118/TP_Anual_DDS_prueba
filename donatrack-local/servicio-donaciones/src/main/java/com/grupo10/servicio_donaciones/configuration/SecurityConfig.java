package com.grupo10.servicio_donaciones.configuration;

import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(new RateLimitingFilter(), UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                                .requestMatchers(EndpointRequest.toAnyEndpoint()).permitAll()
                                .requestMatchers("/api/dev/limpiar-keycloak").permitAll()
                                .requestMatchers("/error", "/graphql", "/graphiql", "/graphql/**", "/graphiql/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/donantes", "/api/entidadesBeneficiarias").permitAll()
                                .anyRequest().authenticated() // Exige token para cualquier endpoint
                        // .anyRequest().permitAll() // Permite todas las peticiones sin autenticar
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }
}

