package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.ai.AssistenteService;
import br.com.equipe10.ponto.dto.ChatRequest;
import br.com.equipe10.ponto.dto.ChatResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "Assistente", description = "Conversa com a assistente virtual Clara")
public class ChatController {

    private final AssistenteService service;

    public ChatController(AssistenteService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Envia uma mensagem para a Clara",
            description = "Repita o conversationId da resposta para continuar a mesma conversa.")
    public ChatResponse conversar(@RequestBody @Valid ChatRequest request) {
        return service.conversar(request.conversationId(), request.mensagem());
    }
}
