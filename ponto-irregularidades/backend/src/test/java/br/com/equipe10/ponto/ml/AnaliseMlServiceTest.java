package br.com.equipe10.ponto.ml;

import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.*;
import br.com.equipe10.ponto.repository.RegistroPontoRepository;
import br.com.equipe10.ponto.service.OcorrenciaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnaliseMlServiceTest {

    // 15/01/2026 é uma quinta-feira
    private static final LocalDateTime OITO_HORAS = LocalDateTime.of(2026, 1, 15, 8, 0, 20);

    @Mock
    private RegistroPontoRepository repository;

    @Mock
    private OcorrenciaService ocorrenciaService;

    @Mock
    private ModeloMlClient modelo;

    @InjectMocks
    private AnaliseMlService service;

    private Colaborador colaborador;

    @BeforeEach
    void prepararColaborador() {
        Jornada jornada = new Jornada();
        jornada.setHoraEntrada(LocalTime.of(8, 0));
        colaborador = new Colaborador();
        colaborador.setId(1L);
        colaborador.setJornada(jornada);
    }

    private RegistroPonto batida(TipoBatida tipo, LocalDateTime dataHora) {
        RegistroPonto r = new RegistroPonto();
        r.setColaborador(colaborador);
        r.setTipo(tipo);
        r.setDataHora(dataHora);
        r.setOrigem(OrigemBatida.APP);
        return r;
    }

    private void historico(RegistroPonto... batidas) {
        when(repository.findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(eq(1L), any(), any()))
                .thenReturn(List.of(batidas));
    }

    /** Dia completo: entrada 08:00, intervalo de 1h, saída 17:00. Devolve a saída. */
    private RegistroPonto diaCompleto() {
        RegistroPonto saida = batida(TipoBatida.SAIDA, OITO_HORAS.plusHours(9));
        historico(batida(TipoBatida.ENTRADA, OITO_HORAS),
                batida(TipoBatida.SAIDA_INTERVALO, OITO_HORAS.plusHours(4)),
                batida(TipoBatida.RETORNO_INTERVALO, OITO_HORAS.plusHours(5)),
                saida);
        return saida;
    }

    @Test
    void irregularGravaScoreMarcaSuspeitoECriaOcorrencia() {
        RegistroPonto saida = diaCompleto();
        when(modelo.prever(any())).thenReturn(Optional.of(new PrevisaoMl(0.96, true)));

        service.analisar(saida);

        assertEquals(0.96, saida.getScoreRisco());
        assertEquals(StatusRegistro.SUSPEITO, saida.getStatus());
        verify(ocorrenciaService).registrar(eq(saida), eq(TipoOcorrencia.PADRAO_SUSPEITO_ML),
                eq(OrigemDeteccao.ML), contains("96%"));
    }

    @Test
    void normalGravaScoreSemCriarOcorrencia() {
        RegistroPonto saida = diaCompleto();
        when(modelo.prever(any())).thenReturn(Optional.of(new PrevisaoMl(0.09, false)));

        service.analisar(saida);

        assertEquals(0.09, saida.getScoreRisco());
        assertEquals(StatusRegistro.NORMAL, saida.getStatus());
        verifyNoInteractions(ocorrenciaService);
    }

    @Test
    void apiForaDoArNaoQuebraABatida() {
        RegistroPonto saida = diaCompleto();
        when(modelo.prever(any())).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> service.analisar(saida));

        assertNull(saida.getScoreRisco());
        verifyNoInteractions(ocorrenciaService);
    }

    @Test
    void clienteDevolveVazioQuandoNaoConectaNaApi() {
        ModeloMlClient semApi = new ModeloMlClient("http://127.0.0.1:1");

        assertTrue(semApi.prever(new JornadaMl(0, 0, 0, 60, 8, 15, 0, 0, "APP")).isEmpty());
    }

    @Test
    void diaIncompletoNaoChamaOModelo() {
        RegistroPonto saida = batida(TipoBatida.SAIDA, OITO_HORAS.plusHours(9));
        historico(batida(TipoBatida.ENTRADA, OITO_HORAS), saida);

        service.analisar(saida);

        verifyNoInteractions(modelo);
    }

    @Test
    void montaOsCamposUsandoOHistorico() {
        // ontem: entrou 08:00 e saiu 17:00 | hoje: entrou 09:00, intervalo de 30 min, ajuste manual
        RegistroPonto retorno = batida(TipoBatida.RETORNO_INTERVALO, OITO_HORAS.plusMinutes(270));
        retorno.setOrigem(OrigemBatida.AJUSTE_MANUAL);
        RegistroPonto saida = batida(TipoBatida.SAIDA, OITO_HORAS.plusHours(9));
        historico(batida(TipoBatida.ENTRADA, OITO_HORAS.minusDays(1)),
                batida(TipoBatida.SAIDA, OITO_HORAS.minusDays(1).plusHours(9)),
                batida(TipoBatida.ENTRADA, OITO_HORAS.plusHours(1)),
                batida(TipoBatida.SAIDA_INTERVALO, OITO_HORAS.plusHours(4)),
                retorno,
                saida);

        JornadaMl jornada = service.montarJornada(saida).orElseThrow();

        assertEquals(3, jornada.diaSemana());
        assertEquals(60, jornada.minutosAtraso(), 0.5);
        assertEquals(60, jornada.desvioEntradaHabitual(), 0.01);
        assertEquals(30, jornada.duracaoIntervaloMin(), 0.01);
        assertEquals(7.5, jornada.horasTrabalhadas(), 0.01);
        assertEquals(16, jornada.horasInterjornada(), 0.01);
        assertEquals(1, jornada.ajusteManual());
        assertEquals(0, jornada.segundosZerados());
        assertEquals("APP", jornada.origem());
    }
}
