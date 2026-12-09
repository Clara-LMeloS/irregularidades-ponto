package br.com.equipe10.ponto.ml;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Resumo de um dia de trabalho, no formato que a API de ML espera em POST /predict. */
public record JornadaMl(
        @JsonProperty("dia_semana") int diaSemana,
        @JsonProperty("minutos_atraso") double minutosAtraso,
        @JsonProperty("desvio_entrada_habitual") double desvioEntradaHabitual,
        @JsonProperty("duracao_intervalo_min") double duracaoIntervaloMin,
        @JsonProperty("horas_trabalhadas") double horasTrabalhadas,
        @JsonProperty("horas_interjornada") double horasInterjornada,
        @JsonProperty("ajuste_manual") int ajusteManual,
        @JsonProperty("segundos_zerados") int segundosZerados,
        @JsonProperty("origem") String origem
) {
}
