package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.Ocorrencia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {
    // TODO: adicionar metodos de consulta quando o service precisar
}
