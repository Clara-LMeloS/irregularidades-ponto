package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.RegistroPonto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroPontoRepository extends JpaRepository<RegistroPonto, Long> {
    // TODO: adicionar metodos de consulta quando o service precisar
}
