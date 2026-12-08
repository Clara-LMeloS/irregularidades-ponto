
package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.ColaboradorRequest;
import br.com.equipe10.ponto.dto.ColaboradorResponse;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.repository.JornadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ColaboradorService {

    private final ColaboradorRepository repository;
    private final JornadaRepository jornadaRepository;

    public ColaboradorService(
            ColaboradorRepository repository,
            JornadaRepository jornadaRepository) {
        this.repository = repository;
        this.jornadaRepository = jornadaRepository;
    }

    public ColaboradorResponse criar(ColaboradorRequest request) {
        validarUnicidade(request.matricula(), request.cpf());

        Jornada jornada = buscarJornada(request.jornadaId());

        Colaborador colaborador = new Colaborador();
        colaborador.setNome(request.nome());
        colaborador.setMatricula(request.matricula());
        colaborador.setCpf(request.cpf());
        colaborador.setEmail(request.email());
        colaborador.setCargo(request.cargo());
        colaborador.setDepartamento(request.departamento());
        colaborador.setJornada(jornada);

        return ColaboradorResponse.from(repository.save(colaborador));
    }

    @Transactional(readOnly = true)
    public List<ColaboradorResponse> listar() {
        return repository.findAll()
                .stream()
                .map(ColaboradorResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ColaboradorResponse buscarPorId(Long id) {
        return ColaboradorResponse.from(buscarColaborador(id));
    }

    public ColaboradorResponse atualizar(Long id, ColaboradorRequest request) {
        Colaborador colaborador = buscarColaborador(id);

        if (repository.existsByMatriculaAndIdNot(request.matricula(), id)) {
            throw new RegraNegocioException("Matrícula já cadastrada.");
        }

        if (repository.existsByCpfAndIdNot(request.cpf(), id)) {
            throw new RegraNegocioException("CPF já cadastrado.");
        }

        Jornada jornada = buscarJornada(request.jornadaId());

        colaborador.setNome(request.nome());
        colaborador.setMatricula(request.matricula());
        colaborador.setCpf(request.cpf());
        colaborador.setEmail(request.email());
        colaborador.setCargo(request.cargo());
        colaborador.setDepartamento(request.departamento());
        colaborador.setJornada(jornada);

        return ColaboradorResponse.from(repository.save(colaborador));
    }

    public void desativar(Long id) {
        Colaborador colaborador = buscarColaborador(id);
        colaborador.setAtivo(false);
        repository.save(colaborador);
    }

    private void validarUnicidade(String matricula, String cpf) {
        if (repository.existsByMatricula(matricula)) {
            throw new RegraNegocioException("Matrícula já cadastrada.");
        }

        if (repository.existsByCpf(cpf)) {
            throw new RegraNegocioException("CPF já cadastrado.");
        }
    }

    private Colaborador buscarColaborador(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Colaborador não encontrado."));
    }

    private Jornada buscarJornada(Long id) {
        return jornadaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Jornada não encontrada."));
    }
}
