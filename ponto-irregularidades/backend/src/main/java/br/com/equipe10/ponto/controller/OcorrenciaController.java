package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.OcorrenciaResponse;
import br.com.equipe10.ponto.service.OcorrenciaService;
import br.com.equipe10.ponto.security.Acesso;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ocorrencias")
@Tag(
        name = "Ocorrências",
        description = "Irregularidades detectadas nas batidas de ponto"
)
public class OcorrenciaController {

    private final OcorrenciaService service;
    private final Acesso acesso;

    public OcorrenciaController(
            OcorrenciaService service,
            Acesso acesso) {

        this.service = service;
        this.acesso = acesso;
    }

    @GetMapping
    @Operation(
            summary = "Lista as ocorrências em aberto",
            description = "Use colaboradorId para ver só as de um colaborador."
    )
    public List<OcorrenciaResponse> listarAbertas(
            @RequestParam(required = false)
            Long colaboradorId) {

        return service.listarAbertas(
                acesso.limitar(colaboradorId)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma ocorrência pelo id")
    public OcorrenciaResponse buscar(
            @PathVariable Long id) {

        var ocorrencia = service.buscar(id);

        acesso.limitar(ocorrencia.colaboradorId());

        return ocorrencia;
    }

    @PatchMapping("/{id}/resolver")
    @Operation(summary = "Marca a ocorrência como resolvida")
    public OcorrenciaResponse resolver(
            @PathVariable Long id) {

        return service.resolver(id);
    }
}