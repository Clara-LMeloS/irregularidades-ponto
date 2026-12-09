package br.com.equipe10.ponto.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class Acesso {

    private final AuthService auth;

    public Acesso(AuthService auth) {
        this.auth = auth;
    }

    /** Diz se quem está logado tem o perfil EMPRESA. */
    public boolean ehEmpresa() {
        var a = SecurityContextHolder.getContext().getAuthentication();
        return a != null && a.getAuthorities().stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_EMPRESA"));
    }

    public Long limitar(Long solicitado) {

        var a = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (a != null && a.getAuthorities()
                .stream()
                .anyMatch(x -> x.getAuthority()
                        .equals("ROLE_EMPRESA"))) {

            return solicitado;
        }

        if (a == null
                || a.getAuthorities()
                .stream()
                .noneMatch(x -> x.getAuthority()
                        .equals("ROLE_FUNCIONARIO"))
                || !(a.getPrincipal() instanceof Jwt jwt)) {

            throw new AccessDeniedException("Acesso negado");
        }

        Long id;

        try {
            id = Long.valueOf(
                    jwt.getClaimAsString("colaboradorId")
            );

        } catch (RuntimeException e) {
            throw new AccessDeniedException("Acesso negado");
        }

        if (!auth.ativo(id)
                || (solicitado != null
                && !Objects.equals(id, solicitado))) {

            throw new AccessDeniedException("Acesso negado");
        }

        return id;
    }
}