package br.com.equipe10.ponto.security;

import br.com.equipe10.ponto.repository.ColaboradorRepository;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final ColaboradorRepository colaboradores;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwt;

    public AuthService(
            UsuarioRepository usuarios,
            ColaboradorRepository colaboradores,
            PasswordEncoder encoder,
            JwtEncoder jwt) {

        this.usuarios = usuarios;
        this.colaboradores = colaboradores;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public Token login(String username, String senha) {

        if (senha.getBytes(
                java.nio.charset.StandardCharsets.UTF_8
        ).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciais invalidas"
            );
        }

        Usuario u = usuarios.findById(username).orElse(null);

        if (u == null
                || !encoder.matches(senha, u.senhaHash)
                || (u.perfil == Usuario.Perfil.FUNCIONARIO
                && !ativo(u.colaboradorId))) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciais invalidas"
            );
        }

        Instant agora = Instant.now();

        var claims = JwtClaimsSet.builder()
                .issuer("ponto-irregularidades")
                .subject(u.username)
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(3600))
                .claim("perfil", u.perfil.name());

        if (u.colaboradorId != null) {
            claims.claim(
                    "colaboradorId",
                    u.colaboradorId.toString()
            );
        }

        String token = jwt.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(),
                        claims.build()
                )
        ).getTokenValue();

        return new Token(
                token,
                "Bearer",
                3600,
                u.perfil.name(),
                u.colaboradorId
        );
    }

    public boolean ativo(Long id) {
        return id != null
                && colaboradores.findById(id)
                .map(c -> c.isAtivo())
                .orElse(false);
    }

    public void criarFuncionario(
            String username,
            String senha,
            Long id) {

        if (senha.getBytes(
                java.nio.charset.StandardCharsets.UTF_8
        ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Senha excede 72 bytes"
            );
        }

        if (!ativo(id)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Colaborador inexistente ou inativo"
            );
        }

        if (usuarios.existsById(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Usuario existente"
            );
        }

        usuarios.save(
                new Usuario(
                        username,
                        encoder.encode(senha),
                        Usuario.Perfil.FUNCIONARIO,
                        id
                )
        );
    }

    public record Token(
            String token,
            String tokenType,
            long expiresIn,
            String perfil,
            Long colaboradorId
    ) {
    }
}