package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.RegistroPontoRequest;
import br.com.equipe10.ponto.dto.RegistroPontoResponse;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.ml.AnaliseMlService;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemBatida;
import br.com.equipe10.ponto.model.enums.StatusRegistro;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.repository.RegistroPontoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import br.com.equipe10.ponto.model.Jornada;
import java.time.LocalTime;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistroPontoServiceTest {

    private static final LocalDateTime OITO_HORAS = LocalDateTime.of(2026, 1, 15, 8, 0);

    @Mock
    private RegistroPontoRepository repository;

    @Mock
    private ColaboradorRepository colaboradorRepository;

    @Mock
    private OcorrenciaService ocorrenciaService;

    @Mock
    private AnaliseMlService analiseMlService;

    @InjectMocks
    private RegistroPontoService service;

    private Colaborador colaborador(boolean ativo) {

        Jornada jornada = new Jornada();

        jornada.setId(1L);
        jornada.setDescricao("Jornada padrão de testes");
        jornada.setHoraEntrada(LocalTime.of(8, 0));
        jornada.setHoraSaida(LocalTime.of(17, 0));
        jornada.setCargaHorariaDiariaMin(480);
        jornada.setIntervaloMinimoMin(60);
        jornada.setToleranciaMin(5);

        Colaborador c = new Colaborador();

        c.setId(1L);
        c.setNome("Isabela Souza");
        c.setMatricula("1003");
        c.setAtivo(ativo);
        c.setJornada(jornada);

        return c;
    }

    private RegistroPonto batida(TipoBatida tipo, LocalDateTime dataHora) {
        RegistroPonto r = new RegistroPonto();
        r.setColaborador(colaborador(true));
        r.setTipo(tipo);
        r.setDataHora(dataHora);
        r.setOrigem(OrigemBatida.APP);
        return r;
    }

    private RegistroPontoRequest request(TipoBatida tipo, LocalDateTime dataHora) {
        return new RegistroPontoRequest(1L, tipo, dataHora, null, null);
    }

    private void prepararHistorico(boolean ativo, RegistroPonto... anteriores) {
        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(colaborador(ativo)));
        if (!ativo) {
            return;
        }
        Optional<RegistroPonto> ultima = anteriores.length == 0
                ? Optional.empty() : Optional.of(anteriores[anteriores.length - 1]);
        when(repository.findFirstByColaboradorIdAndDataHoraLessThanEqualOrderByDataHoraDesc(eq(1L), any()))
                .thenReturn(ultima);
    }

    private void salvarDevolvendoComId() {
        when(repository.save(any(RegistroPonto.class))).thenAnswer(inv -> {
            RegistroPonto r = inv.getArgument(0);
            r.setId(99L);
            return r;
        });
    }

    @Test
    void registrarEntradaValidaSalvaComStatusNormalEOrigemWeb() {
        prepararHistorico(true);
        salvarDevolvendoComId();

        RegistroPontoResponse resposta = service.registrar(request(TipoBatida.ENTRADA, OITO_HORAS));

        assertEquals(99L, resposta.id());
        assertEquals(StatusRegistro.NORMAL, resposta.status());
        assertEquals(OrigemBatida.WEB, resposta.origem());
        assertEquals(OITO_HORAS, resposta.dataHora());
        assertEquals("Isabela Souza", resposta.colaboradorNome());
        verify(repository).save(any(RegistroPonto.class));
    }

    @Test
    void registrarSemDataHoraUsaOHorarioAtual() {
        prepararHistorico(true);
        salvarDevolvendoComId();
        LocalDateTime antes = LocalDateTime.now();

        RegistroPontoResponse resposta = service.registrar(request(TipoBatida.ENTRADA, null));

        assertFalse(resposta.dataHora().isBefore(antes));
        assertFalse(resposta.dataHora().isAfter(LocalDateTime.now()));
    }

    @Test
    void registrarSequenciaCompletaDoDiaEhAceita() {
        RegistroPonto entrada = batida(TipoBatida.ENTRADA, OITO_HORAS);
        RegistroPonto saidaIntervalo = batida(TipoBatida.SAIDA_INTERVALO, OITO_HORAS.plusHours(4));
        RegistroPonto retorno = batida(TipoBatida.RETORNO_INTERVALO, OITO_HORAS.plusHours(5));
        prepararHistorico(true, entrada, saidaIntervalo, retorno);
        salvarDevolvendoComId();

        RegistroPontoResponse resposta = service.registrar(request(TipoBatida.SAIDA, OITO_HORAS.plusHours(9)));

        assertEquals(TipoBatida.SAIDA, resposta.tipo());
    }

    @Test
    void rn02ColaboradorInativoNaoBatePonto() {
        prepararHistorico(false);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.registrar(request(TipoBatida.ENTRADA, OITO_HORAS)));

        assertTrue(erro.getMessage().contains("inativo"));
        verify(repository, never()).save(any());
    }

    @Test
    void rn03BatidaNoFuturoEhBloqueada() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.registrar(request(TipoBatida.ENTRADA, LocalDateTime.now().plusHours(1))));

        assertTrue(erro.getMessage().contains("futuro"));
        verify(repository, never()).save(any());
    }

    @Test
    void rn04SaidaSemEntradaEhBloqueada() {
        prepararHistorico(true);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.registrar(request(TipoBatida.SAIDA, OITO_HORAS)));

        assertTrue(erro.getMessage().contains("Sequência"));
        verify(repository, never()).save(any());
    }

    @Test
    void rn04DuasEntradasSeguidasSaoBloqueadas() {
        RegistroPonto entrada = batida(TipoBatida.ENTRADA, OITO_HORAS);
        prepararHistorico(true, entrada);

        assertThrows(RegraNegocioException.class,
                () -> service.registrar(request(TipoBatida.ENTRADA, OITO_HORAS.plusHours(1))));
        verify(repository, never()).save(any());
    }

    @Test
    void rn04DepoisDaSaidaSoAceitaUmaNovaEntrada() {
        RegistroPonto saida = batida(TipoBatida.SAIDA, OITO_HORAS.plusHours(9));
        prepararHistorico(true, saida);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.registrar(request(TipoBatida.SAIDA_INTERVALO, OITO_HORAS.plusHours(10))));

        assertEquals("Sequência de batidas inválida: depois de Saída às 17:00, "
                + "a próxima batida deve ser Entrada.", erro.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void rn04MensagemUsaNomesDasBatidas() {
        RegistroPonto entrada = batida(TipoBatida.ENTRADA, OITO_HORAS);
        prepararHistorico(true, entrada);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.registrar(request(TipoBatida.RETORNO_INTERVALO, OITO_HORAS.plusHours(4))));

        assertEquals("Sequência de batidas inválida: depois de Entrada às 08:00, "
                + "a próxima batida deve ser Saída para o intervalo ou Saída.", erro.getMessage());
    }

    @Test
    void rn04SaidaSemIntervaloEhAceita() {
        RegistroPonto entrada = batida(TipoBatida.ENTRADA, OITO_HORAS);
        prepararHistorico(true, entrada);
        salvarDevolvendoComId();

        RegistroPontoResponse resposta = service.registrar(request(TipoBatida.SAIDA, OITO_HORAS.plusHours(4)));

        assertEquals(TipoBatida.SAIDA, resposta.tipo());
    }

    @Test
    void rn04TurnoQuePassaDaMeiaNoiteEhAceito() {
        RegistroPonto entradaOntem = batida(TipoBatida.ENTRADA, OITO_HORAS.minusHours(10));
        prepararHistorico(true, entradaOntem);
        salvarDevolvendoComId();

        RegistroPontoResponse resposta =
                service.registrar(request(TipoBatida.SAIDA_INTERVALO, OITO_HORAS.minusHours(6)));

        assertEquals(TipoBatida.SAIDA_INTERVALO, resposta.tipo());
    }

    @Test
    void rn04JornadaAbandonadaHaMaisDe11HorasPermiteNovaEntrada() {
        RegistroPonto saidaIntervaloOntem = batida(TipoBatida.SAIDA_INTERVALO, OITO_HORAS.minusHours(20));
        prepararHistorico(true, saidaIntervaloOntem);
        salvarDevolvendoComId();

        RegistroPontoResponse resposta = service.registrar(request(TipoBatida.ENTRADA, OITO_HORAS));

        assertEquals(TipoBatida.ENTRADA, resposta.tipo());
    }

    @Test
    void rn04AjusteRetroativoNaoPodeQuebrarABatidaSeguinte() {
        prepararHistorico(true);
        when(repository.findFirstByColaboradorIdAndDataHoraGreaterThanOrderByDataHoraAsc(eq(1L), any()))
                .thenReturn(Optional.of(batida(TipoBatida.ENTRADA, OITO_HORAS)));
        RegistroPontoRequest ajuste = new RegistroPontoRequest(1L, TipoBatida.ENTRADA,
                OITO_HORAS.minusHours(1), OrigemBatida.AJUSTE_MANUAL, "Chegou mais cedo");

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> service.registrar(ajuste));

        assertEquals("Sequência de batidas inválida: já existe Entrada às 08:00, "
                + "que não pode vir depois de Entrada.", erro.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void rn04AjusteRetroativoQueEncaixaNaSequenciaEhAceito() {
        prepararHistorico(true);
        when(repository.findFirstByColaboradorIdAndDataHoraGreaterThanOrderByDataHoraAsc(eq(1L), any()))
                .thenReturn(Optional.of(batida(TipoBatida.SAIDA_INTERVALO, OITO_HORAS.plusHours(4))));
        salvarDevolvendoComId();
        RegistroPontoRequest ajuste = new RegistroPontoRequest(1L, TipoBatida.ENTRADA,
                OITO_HORAS, OrigemBatida.AJUSTE_MANUAL, "Esqueceu de bater a entrada");

        RegistroPontoResponse resposta = service.registrar(ajuste);

        assertEquals(TipoBatida.ENTRADA, resposta.tipo());
    }

    @Test
    void rn04OrdemDasBatidasPermitidas() {
        assertEquals(Set.of(TipoBatida.ENTRADA), RegistroPontoService.proximasPermitidas(null));
        assertEquals(Set.of(TipoBatida.SAIDA_INTERVALO, TipoBatida.SAIDA),
                RegistroPontoService.proximasPermitidas(TipoBatida.ENTRADA));
        assertEquals(Set.of(TipoBatida.RETORNO_INTERVALO), RegistroPontoService.proximasPermitidas(TipoBatida.SAIDA_INTERVALO));
        assertEquals(Set.of(TipoBatida.SAIDA), RegistroPontoService.proximasPermitidas(TipoBatida.RETORNO_INTERVALO));
        assertEquals(Set.of(TipoBatida.ENTRADA), RegistroPontoService.proximasPermitidas(TipoBatida.SAIDA));
    }

    @Test
    void rn05BatidaComMenosDeDoisMinutosEhDuplicada() {
        RegistroPonto entrada = batida(TipoBatida.ENTRADA, OITO_HORAS);
        prepararHistorico(true, entrada);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.registrar(request(TipoBatida.SAIDA_INTERVALO, OITO_HORAS.plusMinutes(1))));

        assertEquals("Batida duplicada: já existe uma batida às 08:00. "
                + "O intervalo mínimo entre batidas é de 2 minutos.", erro.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void rn05AjusteRetroativoColadoNaBatidaSeguinteEhDuplicado() {
        prepararHistorico(true);
        when(repository.findFirstByColaboradorIdAndDataHoraGreaterThanOrderByDataHoraAsc(eq(1L), any()))
                .thenReturn(Optional.of(batida(TipoBatida.ENTRADA, OITO_HORAS)));
        RegistroPontoRequest ajuste = new RegistroPontoRequest(1L, TipoBatida.ENTRADA,
                OITO_HORAS.minusMinutes(1), OrigemBatida.AJUSTE_MANUAL, "Teste");

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> service.registrar(ajuste));

        assertTrue(erro.getMessage().startsWith("Batida duplicada"));
        verify(repository, never()).save(any());
    }

    @Test
    void rn05BatidaComExatamenteDoisMinutosEhAceita() {
        RegistroPonto entrada = batida(TipoBatida.ENTRADA, OITO_HORAS);
        prepararHistorico(true, entrada);
        salvarDevolvendoComId();

        RegistroPontoResponse resposta =
                service.registrar(request(TipoBatida.SAIDA_INTERVALO, OITO_HORAS.plusMinutes(2)));

        assertEquals(TipoBatida.SAIDA_INTERVALO, resposta.tipo());
    }

    @Test
    void rn10AjusteManualSemJustificativaEhBloqueado() {
        RegistroPontoRequest req = new RegistroPontoRequest(
                1L, TipoBatida.ENTRADA, OITO_HORAS, OrigemBatida.AJUSTE_MANUAL, "   ");

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> service.registrar(req));

        assertTrue(erro.getMessage().contains("justificativa"));
        verify(repository, never()).save(any());
    }

    @Test
    void rn10AjusteManualComJustificativaEhAceito() {
        prepararHistorico(true);
        salvarDevolvendoComId();
        RegistroPontoRequest req = new RegistroPontoRequest(
                1L, TipoBatida.ENTRADA, OITO_HORAS, OrigemBatida.AJUSTE_MANUAL, "  Esqueci de bater o ponto  ");

        RegistroPontoResponse resposta = service.registrar(req);

        assertEquals(OrigemBatida.AJUSTE_MANUAL, resposta.origem());
        assertEquals("Esqueci de bater o ponto", resposta.justificativa());
    }

    @Test
    void registrarParaColaboradorInexistenteDevolve404() {
        when(colaboradorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.registrar(request(TipoBatida.ENTRADA, OITO_HORAS)));
        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdInexistenteDevolve404() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(5L));
    }

    @Test
    void listarDoDiaBuscaDaMeiaNoiteAteOFimDoDia() {
        LocalDate dia = OITO_HORAS.toLocalDate();
        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(colaborador(true)));
        when(repository.findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(
                eq(1L), eq(dia.atStartOfDay()), eq(dia.atTime(23, 59, 59, 999_999_999))))
                .thenReturn(List.of(batida(TipoBatida.ENTRADA, OITO_HORAS)));

        List<RegistroPontoResponse> batidas = service.listarDoDia(1L, dia);

        assertEquals(1, batidas.size());
        assertEquals(TipoBatida.ENTRADA, batidas.get(0).tipo());
    }
}
