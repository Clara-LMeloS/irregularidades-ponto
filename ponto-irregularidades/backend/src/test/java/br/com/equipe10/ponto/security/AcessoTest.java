package br.com.equipe10.ponto.security;

import org.junit.jupiter.api.*;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AcessoTest {

    AuthService auth = mock(AuthService.class);

    Acesso acesso = new Acesso(auth);

    void autenticar(String perfil) {

        var jwt = Jwt.withTokenValue("teste")
                .header("alg", "HS256")
                .subject("teste")
                .claim("colaboradorId", "7")
                .build();

        SecurityContextHolder.getContext()
                .setAuthentication(
                        new JwtAuthenticationToken(
                                jwt,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_" + perfil
                                        )
                                )
                        )
                );
    }

    @AfterEach
    void limpar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void funcionarioVeApenasPropriosDados() {

        autenticar("FUNCIONARIO");

        when(auth.ativo(7L)).thenReturn(true);

        assertEquals(7L, acesso.limitar(null));

        assertEquals(7L, acesso.limitar(7L));

        assertThrows(
                AccessDeniedException.class,
                () -> acesso.limitar(8L)
        );
    }

    @Test
    void empresaConsultaOutros() {

        autenticar("EMPRESA");

        assertEquals(8L, acesso.limitar(8L));
    }

    @Test
    void inativoBloqueado() {

        autenticar("FUNCIONARIO");

        assertThrows(
                AccessDeniedException.class,
                () -> acesso.limitar(7L)
        );
    }

    @Test
    void anonimoBloqueado() {

        assertThrows(
                AccessDeniedException.class,
                () -> acesso.limitar(7L)
        );
    }
}