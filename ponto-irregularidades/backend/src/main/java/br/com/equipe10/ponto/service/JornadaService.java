package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.JornadaRequest;
import br.com.equipe10.ponto.dto.JornadaResponse;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.repository.JornadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JornadaService {

    private final JornadaRepository jornadaRepository;

    public JornadaService(JornadaRepository jornadaRepository) {
        this.jornadaRepository = jornadaRepository;
    }

    @Transactional
    public JornadaResponse criar (JornadaRequest request) {
        Jornada j = new Jornada();
        preencher(j, request);
        return JornadaResponse.from(jornadaRepository.save(j));
    }

    @Transactional(readOnly = true)
    public List<JornadaResponse> listar() {
        return jornadaRepository.findAll().stream().map(JornadaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public JornadaResponse buscarPorId(Long id) {
        return JornadaResponse.from(buscarEntidade(id));
    }

    @Transactional
    public JornadaResponse atualizar(Long id, JornadaRequest request) {
        Jornada j = buscarEntidade(id);
        preencher(j, request);
        return JornadaResponse.from(j);
    }

    public Jornada buscarEntidade(Long id) {
        return jornadaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Jornada " + id + " não encontrada."));
    }

    private void preencher(Jornada j, JornadaRequest request) {
        j.setDescricao(request.descricao());
        j.setHoraEntrada(request.horaEntrada());
        j.setHoraSaida(request.horaSaida());
        j.setCargaHorariaDiariaMin(request.cargaHorariaDiariaMin());
        j.setIntervaloMinimoMin(request.intervaloMinimoMin());
        j.setToleranciaMin(request.toleranciaMin());
    }

}
