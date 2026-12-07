package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.OcorrenciaResponse;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.model.Ocorrencia;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemDeteccao;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;
import br.com.equipe10.ponto.repository.OcorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OcorrenciaService {

    private final OcorrenciaRepository repository;

    public OcorrenciaService(OcorrenciaRepository repository) {
        this.repository = repository;
    }

    /** Lista as ocorrências em aberto. Se vier colaboradorId, lista só as dele. */
    @Transactional(readOnly = true)
    public List<OcorrenciaResponse> listarAbertas(Long colaboradorId) {
        List<Ocorrencia> abertas = (colaboradorId == null)
                ? repository.findByResolvidaFalseOrderByCriadaEmDesc()
                : repository.findByResolvidaFalseAndRegistroColaboradorIdOrderByCriadaEmDesc(colaboradorId);
        return abertas.stream().map(OcorrenciaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OcorrenciaResponse buscar(Long id) {
        return OcorrenciaResponse.from(buscarEntidade(id));
    }

    /** Marca a ocorrência como resolvida. Uma ocorrência já resolvida não pode ser resolvida de novo. */
    public OcorrenciaResponse resolver(Long id) {
        Ocorrencia ocorrencia = buscarEntidade(id);
        if (ocorrencia.isResolvida()) {
            throw new RegraNegocioException("A ocorrência " + id + " já foi resolvida.");
        }
        ocorrencia.setResolvida(true);
        return OcorrenciaResponse.from(repository.save(ocorrencia));
    }

    /**
     * Cria uma ocorrência para uma batida. Chamado pelo RegistroPontoService (regras)
     * e pela integração com o modelo de ML.
     * Se a batida já tem uma ocorrência do mesmo tipo, devolve a existente em vez de duplicar.
     */
    public Ocorrencia registrar(RegistroPonto registro, TipoOcorrencia tipo,
                                OrigemDeteccao origem, String descricao) {
        if (registro == null || registro.getId() == null) {
            throw new RegraNegocioException("A ocorrência precisa estar ligada a uma batida já salva.");
        }
        if (tipo == null || origem == null) {
            throw new RegraNegocioException("Informe o tipo e a origem da detecção da ocorrência.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new RegraNegocioException("Informe a descrição da ocorrência.");
        }
        return repository.findByRegistroIdAndTipo(registro.getId(), tipo).orElseGet(() -> {
            Ocorrencia nova = new Ocorrencia();
            nova.setRegistro(registro);
            nova.setTipo(tipo);
            nova.setOrigemDeteccao(origem);
            nova.setDescricao(descricao.trim());
            return repository.save(nova);
        });
    }

    private Ocorrencia buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada: " + id));
    }
}
