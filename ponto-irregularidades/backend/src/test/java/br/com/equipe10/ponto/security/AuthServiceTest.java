package br.com.equipe10.ponto.security;

import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.model.Colaborador;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    UsuarioRepository usuarios =
            mock(UsuarioRepository.class);

    ColaboradorRepository colaboradores =
            mock(ColaboradorRepository.class);

    BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    SecurityConfig config = new SecurityConfig();

    javax.crypto.spec.SecretKeySpec key =
            config.jwtKey(
                    Base64.getEncoder()
                            .encodeToString(new byte[32])
            );

    AuthService service = new AuthService(
            usuarios,
            colaboradores,
            encoder,
            config.jwtEncoder(key)
    );

    @Test
    void loginValidoEmiteTokenAssinado() {

        when(usuarios.findById("empresa"))
                .thenReturn(
                        Optional.of(
                                new Usuario(
                                        "empresa",
                                        encoder.encode("senha-teste-123"),
                                        Usuario.Perfil.EMPRESA,
                                        null
                                )
                        )
                );

        var token = service.login(
                "empresa",
                "senha-teste-123"
        );

        var jwt = config.jwtDecoder(key)
                .decode(token.token());

        assertEquals("empresa", jwt.getSubject());

        assertEquals(
                "EMPRESA",
                jwt.getClaimAsString("perfil")
        );

        assertEquals(3600, token.expiresIn());
    }

    @Test
    void senhaIncorretaRetorna401() {

        when(usuarios.findById("empresa"))
                .thenReturn(
                        Optional.of(
                                new Usuario(
                                        "empresa",
                                        encoder.encode("senha-teste-123"),
                                        Usuario.Perfil.EMPRESA,
                                        null
                                )
                        )
                );

        assertEquals(
                401,
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.login("empresa", "errada")
                ).getStatusCode().value()
        );
    }

    @Test
    void funcionarioInativoNaoEntra() {

        when(usuarios.findById("func"))
                .thenReturn(
                        Optional.of(
                                new Usuario(
                                        "func",
                                        encoder.encode("senha-teste-123"),
                                        Usuario.Perfil.FUNCIONARIO,
                                        1L
                                )
                        )
                );

        Colaborador c = new Colaborador();

        c.setAtivo(false);

        when(colaboradores.findById(1L))
                .thenReturn(Optional.of(c));

        assertEquals(
                401,
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.login(
                                "func",
                                "senha-teste-123"
                        )
                ).getStatusCode().value()
        );
    }
}