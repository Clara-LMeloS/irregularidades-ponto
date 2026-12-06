package br.com.equipe10.ponto.exception;

import java.time.LocalDateTime;
import java.util.List;

/** Formato padrao de todo erro devolvido pela API. */
public record ErroResponse(int status, String mensagem, List<String> detalhes, LocalDateTime timestamp) {
}
