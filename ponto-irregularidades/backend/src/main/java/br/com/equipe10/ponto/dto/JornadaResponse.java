package br.com.equipe10.ponto.dto;

import br.com.equipe10.ponto.model.Jornada;

import java.time.LocalTime;

public record JornadaResponse(Long id, String descricao, LocalTime horaEntrada, LocalTime horaSaida,
                              Integer cargaHorariaDiariaMin, Integer intervaloMinimoMin, Integer toleranciaMin) {

    public static JornadaResponse from(Jornada j) {
        return new JornadaResponse(j.getId(), j.getDescricao(), j.getHoraEntrada(), j.getHoraSaida(),
                j.getCargaHorariaDiariaMin(), j.getIntervaloMinimoMin(), j.getToleranciaMin());
    }
}
