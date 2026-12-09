package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.service.JornadaService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {
    Optional<Colaborador> findByMatricula(String matricula);
    List<Colaborador> findTop10ByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);
    boolean existsByMatricula(String matricula);
    boolean existsByCpf(String cpf);
    boolean existsByMatriculaAndIdNot(String matricula, Long id);
    boolean existsByCpfAndIdNot(String cpf, Long id);
    //Optional<Colaborador> findByMatricula(String matricula);

}
