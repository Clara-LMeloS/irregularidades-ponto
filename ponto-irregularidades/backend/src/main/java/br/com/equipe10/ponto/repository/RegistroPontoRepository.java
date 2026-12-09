package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RegistroPontoRepository extends JpaRepository<RegistroPonto, Long> {

    Optional<RegistroPonto> findFirstByColaboradorIdAndDataHoraLessThanEqualOrderByDataHoraDesc(
            Long colaboradorId, LocalDateTime dataHora);

    Optional<RegistroPonto> findFirstByColaboradorIdAndDataHoraGreaterThanOrderByDataHoraAsc(
            Long colaboradorId, LocalDateTime dataHora);

    List<RegistroPonto> findByDataHoraBetweenOrderByDataHoraAsc(LocalDateTime inicio, LocalDateTime fim);

    List<RegistroPonto> findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(
            Long colaboradorId, LocalDateTime inicio, LocalDateTime fim);

    Optional<RegistroPonto> findFirstByColaboradorIdAndTipoAndDataHoraLessThanEqualOrderByDataHoraDesc(
            Long colaboradorId, TipoBatida tipo, LocalDateTime dataHora);

    Optional<RegistroPonto> findFirstByColaboradorIdAndTipoAndDataHoraLessThanOrderByDataHoraDesc(
            Long colaboradorId, TipoBatida tipo, LocalDateTime dataHora);
}
