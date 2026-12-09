package br.com.equipe10.ponto.security;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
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
    SecurityFilterChain filter(HttpSecurity http)
            throws Exception {

        var converter = new JwtGrantedAuthoritiesConverter();

        converter.setAuthoritiesClaimName("perfil");
        converter.setAuthorityPrefix("ROLE_");

        var authentication = new JwtAuthenticationConverter();

        authentication.setJwtGrantedAuthoritiesConverter(
                converter
        );

        return http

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
                        ).hasRole("FUNCIONARIO")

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
}