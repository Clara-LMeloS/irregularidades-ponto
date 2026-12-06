package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.Colaborador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {
    // TODO: adicionar metodos de consulta quando o service precisar
}
