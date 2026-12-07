package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.Ocorrencia;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {

    // Ocorrências em aberto, da mais recente para a mais antiga
    List<Ocorrencia> findByResolvidaFalseOrderByCriadaEmDesc();

    // Ocorrências em aberto de um colaborador (navega por registro -> colaborador -> id)
    List<Ocorrencia> findByResolvidaFalseAndRegistroColaboradorIdOrderByCriadaEmDesc(Long colaboradorId);

    // Usado para não criar a mesma ocorrência duas vezes para a mesma batida
    Optional<Ocorrencia> findByRegistroIdAndTipo(Long registroId, TipoOcorrencia tipo);
}