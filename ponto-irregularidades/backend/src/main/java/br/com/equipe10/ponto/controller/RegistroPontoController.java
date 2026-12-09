package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.RegistroPontoRequest;
import br.com.equipe10.ponto.dto.RegistroPontoResponse;
import br.com.equipe10.ponto.exception.RegraNegocioException;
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
            summary = "Bate o ponto ou lança uma batida",
            description = "Funcionário: usa o horário atual e origem WEB ou APP. "
                    + "Empresa: informa data, hora e justificativa, e a batida vira AJUSTE_MANUAL (RN10)."
    )
    public RegistroPontoResponse registrar(
            @RequestBody @Valid RegistroPontoRequest request) {

        if (acesso.ehEmpresa()) {
            if (request.dataHora() == null
                    || request.justificativa() == null
                    || request.justificativa().isBlank()) {
                throw new RegraNegocioException(
                        "Para lançar uma batida, informe a data, a hora e a justificativa.");
            }
            return service.registrar(new RegistroPontoRequest(
                    request.colaboradorId(), request.tipo(), request.dataHora(),
                    OrigemBatida.AJUSTE_MANUAL, request.justificativa().trim()));
        }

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

    @GetMapping("/periodo")
    @Operation(
            summary = "Lista as batidas de todos os colaboradores em um período",
            description = "Só para a empresa. Máximo de 62 dias. Formato das datas: aaaa-mm-dd."
    )
    public List<RegistroPontoResponse> listarPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {

        if (!acesso.ehEmpresa()) {
            throw new AccessDeniedException("Só a empresa pode ver as batidas de todos.");
        }
        return service.listarPeriodo(de, ate);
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