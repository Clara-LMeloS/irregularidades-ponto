package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.Colaborador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {
    Optional<Colaborador> findByMatricula(String matricula);
    boolean existsByMatricula(String matricula);
    boolean existsByCpf(String cpf);
    boolean existsByMatriculaAndIdNot(String matricula, Long id);
    boolean existsByCpfAndIdNot(String cpf, Long id);

}
