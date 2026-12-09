package br.com.equipe10.ponto.ai;

import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.security.Acesso;
import br.com.equipe10.ponto.service.OcorrenciaService;
import br.com.equipe10.ponto.service.RegistroPontoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Consultas que a Clara faz no sistema. */
class PontoToolsTest {

    private final ColaboradorRepository colaboradores = mock(ColaboradorRepository.class);
    private final RegistroPontoService registros = mock(RegistroPontoService.class);
    private final OcorrenciaService ocorrencias = mock(OcorrenciaService.class);
    private final Acesso acesso = mock(Acesso.class);

    private final PontoTools tools = new PontoTools(colaboradores, registros, ocorrencias, acesso);

    private Colaborador ana;

    @BeforeEach
    void preparar() {
        Jornada jornada = new Jornada();
        jornada.setDescricao("Comercial");
        jornada.setHoraEntrada(LocalTime.of(8, 0));
        jornada.setHoraSaida(LocalTime.of(17, 0));
        jornada.setCargaHorariaDiariaMin(480);
        jornada.setIntervaloMinimoMin(60);
        jornada.setToleranciaMin(5);

        ana = new Colaborador();
        ana.setId(7L);
        ana.setNome("Ana Teste");
        ana.setMatricula("A001");
        ana.setCpf("12345678901");
        ana.setEmail("ana@empresa.com");
        ana.setJornada(jornada);
        when(colaboradores.findByMatricula("A001")).thenReturn(Optional.of(ana));
    }

    @Test
    void matriculaDeOutraPessoaEhNegadaEmTodasAsConsultas() {
        when(acesso.limitar(7L)).thenThrow(new AccessDeniedException("Acesso negado"));

        assertThrows(AccessDeniedException.class, () -> tools.buscarColaborador("A001"));
        assertThrows(AccessDeniedException.class, () -> tools.listarOcorrenciasAbertas("A001"));
        assertThrows(AccessDeniedException.class, () -> tools.listarBatidasDoDia("A001", null));

        verifyNoInteractions(registros, ocorrencias);
    }

    @Test
    void buscaPorNomeTrazAMatricula() {
        when(acesso.ehEmpresa()).thenReturn(true);
        when(colaboradores.findTop10ByNomeContainingIgnoreCaseOrderByNomeAsc("ana")).thenReturn(List.of(ana));

        List<PontoTools.ResumoColaborador> achados = tools.procurarColaboradorPorNome(" ana ");

        assertEquals("A001", achados.get(0).matricula());
    }

    @Test
    void funcionariaSoEncontraASiMesmaPeloNome() {
        Colaborador outra = new Colaborador();
        outra.setId(8L);
        outra.setNome("Ana Souza");
        when(acesso.limitar(null)).thenReturn(7L);
        when(colaboradores.findTop10ByNomeContainingIgnoreCaseOrderByNomeAsc("Ana")).thenReturn(List.of(ana, outra));

        List<PontoTools.ResumoColaborador> achados = tools.procurarColaboradorPorNome("Ana");

        assertEquals(1, achados.size());
        assertEquals("Ana Teste", achados.get(0).nome());
    }

    @Test
    void funcionariaNaoVeAsIrregularidadesDaEmpresa() {
        when(acesso.limitar(null)).thenReturn(7L);

        assertThrows(AccessDeniedException.class, () -> tools.listarOcorrenciasDaEmpresa());
        verifyNoInteractions(ocorrencias);
    }

    @Test
    void matriculaInexistenteAvisaQueNaoEncontrou() {
        RecursoNaoEncontradoException erro = assertThrows(RecursoNaoEncontradoException.class,
                () -> tools.listarOcorrenciasAbertas("X999"));

        assertTrue(erro.getMessage().contains("X999"));
        verifyNoInteractions(ocorrencias);
    }

    @Test
    void cadastroTrazAJornadaSemCpfNemEmail() {
        PontoTools.DadosColaborador dados = tools.buscarColaborador(" A001 ");

        assertEquals("Ana Teste", dados.nome());
        assertEquals("08:00", dados.horaEntrada());
        // tudo o que sai daqui é enviado ao Groq
        assertFalse(dados.toString().contains("12345678901"));
        assertFalse(dados.toString().contains("ana@empresa.com"));
    }
}
