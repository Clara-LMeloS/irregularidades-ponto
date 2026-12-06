package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.Jornada;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JornadaRepository extends JpaRepository<Jornada, Long> {
    // TODO: adicionar metodos de consulta quando o service precisar
}
