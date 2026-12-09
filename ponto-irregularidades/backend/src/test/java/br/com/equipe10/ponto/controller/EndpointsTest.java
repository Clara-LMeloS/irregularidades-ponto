package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.ai.AssistenteService;
import br.com.equipe10.ponto.dto.ChatResponse;
import br.com.equipe10.ponto.security.Acesso;
import br.com.equipe10.ponto.security.SecurityConfig;
import br.com.equipe10.ponto.service.ColaboradorService;
import br.com.equipe10.ponto.service.RegistroPontoService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Permissões e códigos de erro da API. Sobe só a camada web: sem banco e sem Groq. */
@WebMvcTest(
        controllers = {ChatController.class, ColaboradorController.class, RegistroPontoController.class},
        properties = "JWT_SECRET=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
@Import(SecurityConfig.class)
class EndpointsTest {

    private static final String MENSAGEM = "{\"conversationId\":\"c1\",\"mensagem\":\"Oi\"}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AssistenteService assistente;
    @MockitoBean
    private ColaboradorService colaboradores;
    @MockitoBean
    private RegistroPontoService registros;
    @MockitoBean
    private Acesso acesso;

    private static RequestPostProcessor como(String perfil) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + perfil));
    }

    @Test
    void chatSemTokenDevolve401() throws Exception {
        mvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON).content(MENSAGEM))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(assistente);
    }

    @Test
    void funcionariaEEmpresaConversamComAClara() throws Exception {
        when(assistente.conversar("c1", "Oi")).thenReturn(new ChatResponse("c1", "Olá!"));

        for (String perfil : new String[]{"FUNCIONARIO", "EMPRESA"}) {
            mvc.perform(post("/api/chat").with(como(perfil))
                            .contentType(MediaType.APPLICATION_JSON).content(MENSAGEM))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.conversationId").value("c1"))
                    .andExpect(jsonPath("$.resposta").value("Olá!"));
        }
    }

    @Test
    void mensagemVaziaDevolve400() throws Exception {
        mvc.perform(post("/api/chat").with(como("EMPRESA"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"mensagem\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."));
        verifyNoInteractions(assistente);
    }

    @Test
    void groqForaDoArDevolve503() throws Exception {
        when(assistente.conversar(any(), any())).thenThrow(new TransientAiException("fora do ar"));

        mvc.perform(post("/api/chat").with(como("EMPRESA"))
                        .contentType(MediaType.APPLICATION_JSON).content(MENSAGEM))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void parametroAusenteDevolve400() throws Exception {
        mvc.perform(get("/api/registros").with(como("EMPRESA")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Informe o parâmetro 'colaboradorId'."));
    }

    @Test
    void idOuDataInvalidosDevolvem400() throws Exception {
        mvc.perform(get("/api/colaboradores/abc").with(como("EMPRESA")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/registros?colaboradorId=1&data=abc").with(como("EMPRESA")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void funcionariaNaoListaColaboradores() throws Exception {
        mvc.perform(get("/api/colaboradores").with(como("FUNCIONARIO"))).andExpect(status().isForbidden());
        verifyNoInteractions(colaboradores);
    }

    @Test
    void funcionariaNaoBatePontoPorOutra() throws Exception {
        when(acesso.limitar(8L)).thenThrow(new AccessDeniedException("Acesso negado"));

        mvc.perform(post("/api/registros").with(como("FUNCIONARIO")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"colaboradorId\":8,\"tipo\":\"ENTRADA\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(registros);
    }
}
