package br.com.equipe10.ponto.dto;

/** Envie o mesmo conversationId na próxima mensagem para continuar a conversa. */
public record ChatResponse(String conversationId, String resposta) {
}
