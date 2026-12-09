package br.com.equipe10.ponto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Sem conversationId, o sistema começa uma conversa nova. */
public record ChatRequest(
        @Size(max = 100, message = "O conversationId pode ter no máximo 100 caracteres.")
        String conversationId,

        @NotBlank(message = "Escreva uma mensagem.")
        @Size(max = 2000, message = "A mensagem pode ter no máximo 2000 caracteres.")
        String mensagem
) {
}
