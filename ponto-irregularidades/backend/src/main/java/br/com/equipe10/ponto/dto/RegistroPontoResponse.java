package br.com.equipe10.ponto.dto;

import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemBatida;
import br.com.equipe10.ponto.model.enums.StatusRegistro;
import br.com.equipe10.ponto.model.enums.TipoBatida;

import java.time.LocalDateTime;

public record RegistroPontoResponse(
        Long id,
        Long colaboradorId,
        String colaboradorNome,
        String matricula,
        LocalDateTime dataHora,
        TipoBatida tipo,
        OrigemBatida origem,
        String justificativa,
        Double scoreRisco,
        StatusRegistro status
) {
    public static RegistroPontoResponse from(RegistroPonto registro) {
        Colaborador colaborador = registro.getColaborador();
        return new RegistroPontoResponse(
                registro.getId(),
                colaborador.getId(),
                colaborador.getNome(),
                colaborador.getMatricula(),
                registro.getDataHora(),
                registro.getTipo(),
                registro.getOrigem(),
                registro.getJustificativa(),
                registro.getScoreRisco(),
                registro.getStatus()
        );
    }
}
