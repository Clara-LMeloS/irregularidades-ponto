package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.OcorrenciaResponse;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Ocorrencia;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemDeteccao;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;
import br.com.equipe10.ponto.repository.OcorrenciaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OcorrenciaServiceTest {

    @Mock
    private OcorrenciaRepository repository;

    @InjectMocks
    private OcorrenciaService service;

    private RegistroPonto registro(Long id) {
        Colaborador colaborador = new Colaborador();
        colaborador.setId(7L);
        colaborador.setNome("Ana Ribeiro");
        colaborador.setMatricula("1001");

        RegistroPonto registro = mock(RegistroPonto.class);
        lenient().when(registro.getId()).thenReturn(id);
        lenient().when(registro.getColaborador()).thenReturn(colaborador);
        lenient().when(registro.getTipo()).thenReturn(TipoBatida.RETORNO_INTERVALO);
        lenient().when(registro.getDataHora()).thenReturn(LocalDateTime.of(2026, 12, 7, 12, 15));
        return registro;
    }

    private Ocorrencia ocorrencia(Long id, boolean resolvida) {
        Ocorrencia o = new Ocorrencia();
        o.setId(id);
        o.setRegistro(registro(10L));
        o.setTipo(TipoOcorrencia.INTERVALO_INSUFICIENTE);
        o.setOrigemDeteccao(OrigemDeteccao.REGRA);
        o.setDescricao("Intervalo de 15 minutos; o mínimo é 60.");
        o.setResolvida(resolvida);
        return o;
    }

    @Test
    void listarAbertasSemFiltroDevolveTodasAsAbertas() {

        Ocorrencia aberta = ocorrencia(1L, false);

        when(repository.findByResolvidaFalseOrderByCriadaEmDesc())
                .thenReturn(List.of(aberta));

        List<OcorrenciaResponse> resultado =
                service.listarAbertas(null);

        assertEquals(1, resultado.size());
        assertEquals("Ana Ribeiro", resultado.get(0).colaboradorNome());
        assertEquals("1001", resultado.get(0).matricula());

        verify(repository, never())
                .findByResolvidaFalseAndRegistroColaboradorIdOrderByCriadaEmDesc(any());
    }

    @Test
    void listarAbertasComColaboradorUsaAConsultaFiltrada() {

        Ocorrencia aberta = ocorrencia(1L, false);

        when(repository.findByResolvidaFalseAndRegistroColaboradorIdOrderByCriadaEmDesc(7L))
                .thenReturn(List.of(aberta));

        assertEquals(1, service.listarAbertas(7L).size());
    }

    @Test
    void resolverMarcaAOcorrenciaComoResolvida() {
        Ocorrencia aberta = ocorrencia(1L, false);
        when(repository.findById(1L)).thenReturn(Optional.of(aberta));
        when(repository.save(aberta)).thenReturn(aberta);

        OcorrenciaResponse resposta = service.resolver(1L);

        assertTrue(resposta.resolvida());
        verify(repository).save(aberta);
    }

    @Test
    void resolverIdInexistenteLancaNaoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.resolver(99L));
    }

    @Test
    void resolverOcorrenciaJaResolvidaLancaRegraDeNegocio() {

        Ocorrencia resolvida = ocorrencia(1L, true);

        when(repository.findById(1L))
                .thenReturn(Optional.of(resolvida));

        RegraNegocioException erro = assertThrows(
                RegraNegocioException.class,
                () -> service.resolver(1L)
        );

        assertTrue(erro.getMessage().contains("já foi resolvida"));

        verify(repository, never()).save(any());
    }

    @Test
    void registrarCriaAOcorrenciaQuandoAindaNaoExiste() {
        RegistroPonto registro = registro(10L);
        when(repository.findByRegistroIdAndTipo(10L, TipoOcorrencia.ATRASO)).thenReturn(Optional.empty());
        when(repository.save(any(Ocorrencia.class))).thenAnswer(i -> i.getArgument(0));

        service.registrar(registro, TipoOcorrencia.ATRASO, OrigemDeteccao.REGRA, "  Entrada às 09:47.  ");

        ArgumentCaptor<Ocorrencia> captor = ArgumentCaptor.forClass(Ocorrencia.class);
        verify(repository).save(captor.capture());
        assertEquals(TipoOcorrencia.ATRASO, captor.getValue().getTipo());
        assertEquals(OrigemDeteccao.REGRA, captor.getValue().getOrigemDeteccao());
        assertEquals("Entrada às 09:47.", captor.getValue().getDescricao());
        assertFalse(captor.getValue().isResolvida());
    }

    @Test
    void registrarNaoDuplicaOcorrenciaDoMesmoTipoNaMesmaBatida() {
        Ocorrencia existente = ocorrencia(1L, false);
        when(repository.findByRegistroIdAndTipo(10L, TipoOcorrencia.INTERVALO_INSUFICIENTE))
                .thenReturn(Optional.of(existente));

        Ocorrencia resultado = service.registrar(registro(10L), TipoOcorrencia.INTERVALO_INSUFICIENTE,
                OrigemDeteccao.REGRA, "Intervalo curto.");

        assertSame(existente, resultado);
        verify(repository, never()).save(any());
    }

    @Test
    void registrarSemDescricaoLancaRegraDeNegocio() {
        assertThrows(RegraNegocioException.class, () ->
                service.registrar(registro(10L), TipoOcorrencia.ATRASO, OrigemDeteccao.REGRA, "   "));
    }

    @Test
    void registrarComBatidaNaoSalvaLancaRegraDeNegocio() {
        assertThrows(RegraNegocioException.class, () ->
                service.registrar(registro(null), TipoOcorrencia.ATRASO, OrigemDeteccao.ML, "Padrão suspeito."));
    }
}
