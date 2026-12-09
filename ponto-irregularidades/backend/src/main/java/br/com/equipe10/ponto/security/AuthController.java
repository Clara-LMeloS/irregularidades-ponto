package br.com.equipe10.ponto.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    public record Login(
            @NotBlank
            @Size(max = 100)
            String username,

            @NotBlank
            @Size(max = 72)
            String senha
    ) {
    }

    public record Cadastro(
            @NotBlank
            @Size(max = 100)
            String username,

            @NotBlank
            @Size(min = 12, max = 72)
            String senha,

            @NotNull
            Long colaboradorId
    ) {
    }

    @io.swagger.v3.oas.annotations.Operation(security = {})
    @PostMapping("/login")
    public AuthService.Token login(
            @Valid @RequestBody Login request) {

        return service.login(
                request.username(),
                request.senha()
        );
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public void criar(
            @Valid @RequestBody Cadastro request) {

        service.criarFuncionario(
                request.username(),
                request.senha(),
                request.colaboradorId()
        );
    }
}