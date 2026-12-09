package br.com.equipe10.ponto.ai;

import br.com.equipe10.ponto.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class AssistenteService {

    private final ChatClient chatClient;

    public AssistenteService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public ChatResponse conversar(String conversationId, String mensagem) {
        String id = (conversationId == null || conversationId.isBlank())
                ? UUID.randomUUID().toString() : conversationId.trim();

        String resposta = chatClient.prompt()
                .system(s -> s.param("hoje", LocalDate.now().toString()))
                .user(mensagem)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id))
                .call()
                .content();

        if (resposta == null || resposta.isBlank()) {
            resposta = "Desculpe, não consegui responder agora. Pode reformular a pergunta?";
        }
        return new ChatResponse(id, resposta);
    }
}
