package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.OcorrenciaResponse;
import br.com.equipe10.ponto.service.OcorrenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ocorrencias")
@Tag(name = "Ocorrências", description = "Irregularidades detectadas nas batidas de ponto")
public class OcorrenciaController {

    private final OcorrenciaService service;

    public OcorrenciaController(OcorrenciaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista as ocorrências em aberto",
            description = "Use colaboradorId para ver só as de um colaborador.")
    public List<OcorrenciaResponse> listarAbertas(@RequestParam(required = false) Long colaboradorId) {
        return service.listarAbertas(colaboradorId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma ocorrência pelo id")
    public OcorrenciaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PatchMapping("/{id}/resolver")
    @Operation(summary = "Marca a ocorrência como resolvida")
    public OcorrenciaResponse resolver(@PathVariable Long id) {
        return service.resolver(id);
    }
}
