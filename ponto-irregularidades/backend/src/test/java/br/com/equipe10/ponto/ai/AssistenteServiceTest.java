package br.com.equipe10.ponto.ai;

import br.com.equipe10.ponto.dto.ChatResponse;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.security.Acesso;
import br.com.equipe10.ponto.service.OcorrenciaService;
import br.com.equipe10.ponto.service.RegistroPontoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Conversa com a Clara usando um modelo de mentira: não chama o Groq nem precisa de chave. */
class AssistenteServiceTest {

    /** Responde sempre o mesmo texto e guarda o último pedido que recebeu. */
    private static class ModeloFalso implements ChatModel {
        private String resposta = "Olá!";
        private Prompt ultimoPedido;

        @Override
        public org.springframework.ai.chat.model.ChatResponse call(Prompt prompt) {
            ultimoPedido = prompt;
            return new org.springframework.ai.chat.model.ChatResponse(
                    List.of(new Generation(new AssistantMessage(resposta))));
        }

        @Override
        public ChatOptions getDefaultOptions() {
            return ToolCallingChatOptions.builder().build();
        }

        private String textoDoPedido() {
            return ultimoPedido.getInstructions().stream()
                    .map(Message::getText).collect(Collectors.joining("\n"));
        }
    }

    private final ModeloFalso modelo = new ModeloFalso();
    private AssistenteService service;
    private final Acesso acesso = mock(Acesso.class);
    private final ColaboradorRepository colaboradores = mock(ColaboradorRepository.class);

    @BeforeEach
    void preparar() {
        PontoTools tools = new PontoTools(mock(ColaboradorRepository.class),
                mock(RegistroPontoService.class), mock(OcorrenciaService.class), mock(Acesso.class));
        AssistenteConfig config = new AssistenteConfig();
        service = new AssistenteService(
                config.chatClient(ChatClient.builder(modelo), config.chatMemory(), tools), acesso, colaboradores);
        entrarComo("ana");
    }

    @AfterEach
    void limpar() {
        SecurityContextHolder.clearContext();
    }

    private void entrarComo(String usuario) {
        SecurityContextHolder.getContext()
                .setAuthentication(new TestingAuthenticationToken(usuario, "x"));
    }

    @Test
    void empresaNaoPrecisaInformarMatricula() {
        when(acesso.ehEmpresa()).thenReturn(true);

        service.conversar("conversa-1", "Quais são as irregularidades de hoje?");

        assertTrue(modelo.textoDoPedido().contains("perfil EMPRESA"));
    }

    @Test
    void funcionariaJaChegaComAMatriculaDela() {
        Colaborador ana = new Colaborador();
        ana.setNome("Ana Teste");
        ana.setMatricula("A001");
        when(acesso.limitar(null)).thenReturn(7L);
        when(colaboradores.findById(7L)).thenReturn(Optional.of(ana));

        service.conversar("conversa-1", "Fiz algo errado no meu ponto?");

        assertTrue(modelo.textoDoPedido().contains("matrícula A001"));
    }

    @Test
    void semConversationIdCriaUmNovo() {
        String id1 = service.conversar(null, "Oi").conversationId();
        String id2 = service.conversar("  ", "Oi").conversationId();

        assertDoesNotThrow(() -> UUID.fromString(id1));
        assertDoesNotThrow(() -> UUID.fromString(id2));
        assertNotEquals(id1, id2);
    }

    @Test
    void lembraDaMensagemAnteriorNaMesmaConversa() {
        service.conversar("conversa-1", "Minha matrícula é A001");
        service.conversar("conversa-1", "Qual é o meu horário?");

        assertTrue(modelo.textoDoPedido().contains("Minha matrícula é A001"));
    }

    @Test
    void outraUsuariaComOMesmoIdNaoVeAConversa() {
        service.conversar("conversa-1", "Minha matrícula é A001");

        entrarComo("maria");
        service.conversar("conversa-1", "Qual é a matrícula que eu falei?");

        assertFalse(modelo.textoDoPedido().contains("Minha matrícula é A001"));
    }

    @Test
    void respostaVaziaViraMensagemPadrao() {
        modelo.resposta = "";

        assertTrue(service.conversar("conversa-1", "Oi").resposta().contains("não consegui responder"));
    }
}
