package br.com.equipe10.ponto.ai;

import br.com.equipe10.ponto.dto.ChatResponse;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.security.Acesso;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class AssistenteService {

    private final ChatClient chatClient;
    private final Acesso acesso;
    private final ColaboradorRepository colaboradorRepository;

    public AssistenteService(ChatClient chatClient, Acesso acesso, ColaboradorRepository colaboradorRepository) {
        this.chatClient = chatClient;
        this.acesso = acesso;
        this.colaboradorRepository = colaboradorRepository;
    }

    public ChatResponse conversar(String conversationId, String mensagem) {
        String id = (conversationId == null || conversationId.isBlank())
                ? UUID.randomUUID().toString() : conversationId.trim();

        // A memória é separada por usuário: ninguém continua a conversa de outra pessoa
        String usuario = SecurityContextHolder.getContext().getAuthentication().getName();
        String chaveMemoria = usuario + ":" + id;

        String quem = descreverUsuario();

        String resposta = chatClient.prompt()
                .system(s -> s.param("hoje", LocalDate.now().toString()).param("usuario", quem))
                .user(mensagem)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, chaveMemoria))
                .call()
                .content();

        if (resposta == null || resposta.isBlank()) {
            resposta = "Desculpe, não consegui responder agora. Pode reformular a pergunta?";
        }
        return new ChatResponse(id, resposta);
    }

    /** Diz à Clara quem está logado, para ela não pedir a matrícula à toa. */
    private String descreverUsuario() {
        if (acesso.ehEmpresa()) {
            return "alguém da empresa (perfil EMPRESA), que pode consultar todos os colaboradores.";
        }
        Long proprioId = acesso.limitar(null);
        return colaboradorRepository.findById(proprioId)
                .map(c -> "o(a) funcionário(a) " + c.getNome() + ", matrícula " + c.getMatricula()
                        + ". Ele(a) só pode consultar os próprios dados.")
                .orElse("um(a) funcionário(a) sem cadastro encontrado.");
    }
}
