package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.JornadaResponse;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.security.Acesso;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Meu perfil", description = "Dados de quem está logado")
public class MeuPerfilController {

    /** Para a empresa, só usuario e perfil vêm preenchidos. */
    public record MeuPerfil(String usuario, String perfil, Long colaboradorId, String nome,
                            String matricula, String cargo, JornadaResponse jornada) {
    }

    private final Acesso acesso;
    private final ColaboradorRepository colaboradorRepository;

    public MeuPerfilController(Acesso acesso, ColaboradorRepository colaboradorRepository) {
        this.acesso = acesso;
        this.colaboradorRepository = colaboradorRepository;
    }

    @GetMapping("/api/eu")
    @Transactional(readOnly = true)
    @Operation(summary = "Mostra quem está logado e, para o funcionário, a jornada dele")
    public MeuPerfil eu(Authentication autenticacao) {
        if (acesso.ehEmpresa()) {
            return new MeuPerfil(autenticacao.getName(), "EMPRESA", null, null, null, null, null);
        }
        Long id = acesso.limitar(null);
        Colaborador c = colaboradorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Colaborador não encontrado."));
        return new MeuPerfil(autenticacao.getName(), "FUNCIONARIO", c.getId(), c.getNome(), c.getMatricula(),
                c.getCargo(), c.getJornada() == null ? null : JornadaResponse.from(c.getJornada()));
    }
}
