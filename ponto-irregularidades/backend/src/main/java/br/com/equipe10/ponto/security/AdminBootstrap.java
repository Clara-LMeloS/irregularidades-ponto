package br.com.equipe10.ponto.security;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {

    @Bean
    ApplicationRunner admin(
            UsuarioRepository repo,
            PasswordEncoder encoder,
            @Value("${ADMIN_USERNAME:}") String username,
            @Value("${ADMIN_PASSWORD:}") String senha) {

        return args -> {

            if (username.isBlank() && senha.isBlank()) {
                return;
            }

            if (username.isBlank()
                    || username.length() > 100
                    || senha.length() < 12
                    || senha.getBytes(
                    java.nio.charset.StandardCharsets.UTF_8
            ).length > 72) {

                throw new IllegalArgumentException(
                        "Configure ADMIN_USERNAME e ADMIN_PASSWORD (12 a 72 bytes)"
                );
            }

            if (!repo.existsById(username)) {

                repo.save(
                        new Usuario(
                                username,
                                encoder.encode(senha),
                                Usuario.Perfil.EMPRESA,
                                null
                        )
                );
            }
        };
    }
}