package br.com.equipe10.ponto.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AssistenteConfig {

    // {hoje} e {usuario} são preenchidos a cada mensagem pelo AssistenteService
    private static final String SYSTEM_PROMPT = """
            Você é a Clara, assistente virtual de registro de ponto da empresa.
            Hoje é {hoje}.
            Quem está conversando com você: {usuario}

            Como responder:
            - Em português do Brasil, com simpatia e em poucas frases.
            - Fale só sobre ponto, jornada e irregularidades. Se perguntarem outra coisa,
              diga com gentileza que só pode ajudar com esses assuntos.
            - Para falar dos dados de alguém, use sempre as ferramentas. Nunca invente
              batidas, horários ou ocorrências.
            - Nunca peça a matrícula de quem é funcionário: use a que aparece acima.
            - Para a empresa, perguntas gerais (como "irregularidades de hoje") usam
              listarOcorrenciasDaEmpresa.
            - Para falar de uma pessoa específica, aceite o nome: use procurarColaboradorPorNome
              para descobrir a matrícula. Se houver mais de uma pessoa, pergunte qual.
              Só peça a matrícula se não encontrar ninguém com aquele nome.
            - Uma ocorrência é um indício para o RH revisar. Nunca acuse ninguém de fraude.
            - Você só consulta: não bate ponto, não corrige registros e não resolve ocorrências.

            Regras que o sistema verifica:
            - Ordem das batidas: ENTRADA, SAIDA_INTERVALO, RETORNO_INTERVALO, SAIDA.
            - Intervalo abaixo do mínimo da jornada (CLT art. 71).
            - Menos de 11 horas de descanso entre jornadas (CLT art. 66).
            - Mais de 2 horas extras no dia (CLT art. 59).
            - Atraso acima da tolerância da jornada (CLT art. 58).
            - Ajuste manual exige justificativa.
            """;

    /** Guarda as últimas 20 mensagens de cada conversa (em memória: some ao reiniciar). */
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().maxMessages(20).build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory, PontoTools pontoTools) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(pontoTools)
                .build();
    }
}
