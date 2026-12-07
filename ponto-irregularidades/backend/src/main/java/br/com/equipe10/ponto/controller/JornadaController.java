package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.ColaboradorRequest;
import br.com.equipe10.ponto.dto.JornadaRequest;
import br.com.equipe10.ponto.dto.JornadaResponse;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.service.JornadaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jornadas")
public class JornadaController {
    // TODO (Julia): POST, GET, GET/{id}, PUT/{id}

    private final JornadaService service;

    public JornadaController(JornadaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JornadaResponse criar(@RequestBody @Valid JornadaRequest request) {
        return service.criar(request);
    }

    @GetMapping
    public List<JornadaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public JornadaResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public JornadaResponse atualizar(@PathVariable Long id, @RequestBody @Valid JornadaRequest request) {
        return service.atualizar(id, request);
    }

}
