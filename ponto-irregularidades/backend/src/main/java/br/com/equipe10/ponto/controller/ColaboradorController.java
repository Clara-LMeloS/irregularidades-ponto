
package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.ColaboradorRequest;
import br.com.equipe10.ponto.dto.ColaboradorResponse;
import br.com.equipe10.ponto.service.ColaboradorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/colaboradores")
public class ColaboradorController {

    private final ColaboradorService service;

    public ColaboradorController(ColaboradorService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ColaboradorResponse criar(@Valid @RequestBody ColaboradorRequest request) {
        return service.criar(request);
    }

    @GetMapping
    public List<ColaboradorResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ColaboradorResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ColaboradorResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ColaboradorRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@PathVariable Long id) {
        service.desativar(id);
    }
}
