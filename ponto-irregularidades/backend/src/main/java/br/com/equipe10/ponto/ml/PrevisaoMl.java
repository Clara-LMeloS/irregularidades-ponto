package br.com.equipe10.ponto.ml;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Resposta da API de ML. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PrevisaoMl(
        @JsonProperty("score_risco") double scoreRisco,
        @JsonProperty("irregular") boolean irregular
) {
}
