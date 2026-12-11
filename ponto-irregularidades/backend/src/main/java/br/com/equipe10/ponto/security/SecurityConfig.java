package br.com.equipe10.ponto.security;

import javax.crypto.spec.SecretKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecretKeySpec jwtKey(
            @Value("${JWT_SECRET}") String secret) {

        byte[] bytes = Base64.getDecoder().decode(secret);

        if (bytes.length < 32) {
            throw new IllegalArgumentException(
                    "JWT_SECRET deve ter pelo menos 32 bytes em Base64"
            );
        }

        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKeySpec key) {
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(key)
        );
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKeySpec key) {

        var decoder = NimbusJwtDecoder
                .withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(
                        "ponto-irregularidades"
                )
        );

        return decoder;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filter(
            HttpSecurity http,
            // O DevTools liga o console do H2 só no ambiente local.
            // No Docker e no Render ele fica desligado, e o caminho continua fechado.
            @Value("${spring.h2.console.enabled:false}") boolean consoleH2)
            throws Exception {

        var converter = new JwtGrantedAuthoritiesConverter();

        converter.setAuthoritiesClaimName("perfil");
        converter.setAuthorityPrefix("ROLE_");

        var authentication = new JwtAuthenticationConverter();

        authentication.setJwtGrantedAuthoritiesConverter(
                converter
        );

        if (consoleH2) {
            http.authorizeHttpRequests(a -> a.requestMatchers("/h2-console/**").permitAll());
        }

        return http

                .cors(Customizer.withDefaults())
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                .csrf(c -> c.disable())

                .sessionManagement(s -> s.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                ))

                .authorizeHttpRequests(a -> a
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        .requestMatchers(
                                "/api/auth/usuarios",
                                "/api/colaboradores/**",
                                "/api/jornadas/**"
                        ).hasRole("EMPRESA")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/ocorrencias/**"
                        ).hasRole("EMPRESA")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/registros"
                        ).hasAnyRole(
                                "EMPRESA",
                                "FUNCIONARIO"
                        )

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/eu"
                        ).hasAnyRole(
                                "EMPRESA",
                                "FUNCIONARIO"
                        )

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/registros/**",
                                "/api/ocorrencias/**"
                        ).hasAnyRole(
                                "EMPRESA",
                                "FUNCIONARIO"
                        )

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/chat"
                        ).hasAnyRole(
                                "EMPRESA",
                                "FUNCIONARIO"
                        )

                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(o -> o.jwt(
                        j -> j.jwtAuthenticationConverter(
                                authentication
                        )
                ))

                .build();
    }

    /**
     * Libera o front aberto em um servidor local (qualquer porta) e os endereços
     * de CORS_ORIGINS, separados por vírgula (ex.: o front publicado no Render).
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${CORS_ORIGINS:}") String outrasOrigens) {
        List<String> origens = new ArrayList<>(List.of("http://localhost:[*]", "http://127.0.0.1:[*]"));
        for (String origem : outrasOrigens.split(",")) {
            if (!origem.isBlank()) {
                origens.add(origem.trim().replaceAll("/+$", "")); // o navegador envia a origem sem "/" no fim
            }
        }

        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOriginPatterns(origens);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/api/**", cors);
        return fonte;
    }
}