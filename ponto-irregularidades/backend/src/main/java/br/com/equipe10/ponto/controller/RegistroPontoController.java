package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.RegistroPontoRequest;
import br.com.equipe10.ponto.dto.RegistroPontoResponse;
import br.com.equipe10.ponto.service.RegistroPontoService;
import br.com.equipe10.ponto.security.Acesso;
import br.com.equipe10.ponto.model.enums.OrigemBatida;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/registros")
@Tag(
        name = "Registros de ponto",
        description = "Batidas de ponto dos colaboradores"
)
public class RegistroPontoController {

    private final RegistroPontoService service;
    private final Acesso acesso;

    public RegistroPontoController(
            RegistroPontoService service,
            Acesso acesso) {

        this.service = service;
        this.acesso = acesso;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Bate o ponto",
            description = "Registra o ponto utilizando o horário atual e origem WEB ou APP."
    )
    public RegistroPontoResponse registrar(
            @RequestBody @Valid RegistroPontoRequest request) {

        acesso.limitar(request.colaboradorId());

        if (request.dataHora() != null
                || request.justificativa() != null
                || (request.origem() != null
                && request.origem() != OrigemBatida.WEB
                && request.origem() != OrigemBatida.APP)) {

            throw new AccessDeniedException(
                    "Batida deve usar o horário atual e origem WEB ou APP."
            );
        }

        return service.registrar(request);
    }

    @GetMapping
    @Operation(
            summary = "Lista as batidas do dia de um colaborador",
            description = "Sem data usa o dia de hoje. Formato da data: aaaa-mm-dd."
    )
    public List<RegistroPontoResponse> listarDoDia(
            @RequestParam Long colaboradorId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate data) {

        return service.listarDoDia(
                acesso.limitar(colaboradorId),
                data
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma batida pelo id")
    public RegistroPontoResponse buscar(
            @PathVariable Long id) {

        var registro = service.buscarPorId(id);

        acesso.limitar(registro.colaboradorId());

        return registro;
    }
}