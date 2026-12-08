package br.com.equipe10.ponto.dto;

import br.com.equipe10.ponto.model.enums.OrigemBatida;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record RegistroPontoRequest(
        @NotNull(message = "Informe o colaborador.")
        Long colaboradorId,

        @NotNull(message = "Informe o tipo da batida.")
        TipoBatida tipo,

        LocalDateTime dataHora,

        OrigemBatida origem,

        @Size(max = 500, message = "A justificativa pode ter no máximo 500 caracteres.")
        String justificativa
) {
}
