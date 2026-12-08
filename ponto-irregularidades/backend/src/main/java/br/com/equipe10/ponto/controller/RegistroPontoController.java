package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.RegistroPontoRequest;
import br.com.equipe10.ponto.dto.RegistroPontoResponse;
import br.com.equipe10.ponto.service.RegistroPontoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/registros")
@Tag(name = "Registros de ponto", description = "Batidas de ponto dos colaboradores")
public class RegistroPontoController {

    private final RegistroPontoService service;

    public RegistroPontoController(RegistroPontoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Bate o ponto",
            description = "Sem dataHora usa o horário atual; sem origem usa WEB. "
                    + "Ajuste manual exige justificativa.")
    public RegistroPontoResponse registrar(@RequestBody @Valid RegistroPontoRequest request) {
        return service.registrar(request);
    }

    @GetMapping
    @Operation(summary = "Lista as batidas do dia de um colaborador",
            description = "Sem data usa o dia de hoje. Formato da data: aaaa-mm-dd.")
    public List<RegistroPontoResponse> listarDoDia(
            @RequestParam Long colaboradorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.listarDoDia(colaboradorId, data);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma batida pelo id")
    public RegistroPontoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }
}
