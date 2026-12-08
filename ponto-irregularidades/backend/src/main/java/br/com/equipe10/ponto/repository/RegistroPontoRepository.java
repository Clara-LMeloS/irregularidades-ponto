package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.RegistroPonto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RegistroPontoRepository extends JpaRepository<RegistroPonto, Long> {

    Optional<RegistroPonto> findFirstByColaboradorIdAndDataHoraLessThanEqualOrderByDataHoraDesc(
            Long colaboradorId, LocalDateTime dataHora);

    List<RegistroPonto> findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(
            Long colaboradorId, LocalDateTime inicio, LocalDateTime fim);
}
