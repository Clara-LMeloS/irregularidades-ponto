package br.com.equipe10.ponto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalTime;

public record JornadaRequest(@NotBlank(message = "A descrição é obrigatória") String descricao,
                             @NotNull(message = "A hora de entrada é obrigatória") LocalTime horaEntrada,
                             @NotNull(message = "A hora de saída é obrigatória") LocalTime horaSaida,
                             @NotNull(message = "A carga horária diária é obrigatória")
                             @Positive(message = "A carga horária deve ser maior que zero") Integer cargaHorariaDiariaMin,
                             @NotNull(message = "O intervalo mínimo é obrigatório")
                             @PositiveOrZero(message = "O intervalo não pode ser negativo") Integer intervaloMinimoMin,
                             @NotNull(message = "A tolerância é obrigatória")
                             @PositiveOrZero(message = "A tolerância não pode ser negativa") Integer toleranciaMin) {

}
