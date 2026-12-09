package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.RegistroPontoRequest;
import br.com.equipe10.ponto.ml.AnaliseMlService;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemDeteccao;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.repository.RegistroPontoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static br.com.equipe10.ponto.model.enums.TipoBatida.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Limites exatos das regras RN06 a RN09.
 * Jornada usada: 08:00 às 17:00, 8h por dia, intervalo mínimo de 60 min, tolerância de 5 min.
 */
class RegrasDePontoTest {

    private static final LocalDate ONTEM = LocalDate.of(2026, 1, 14);
    private static final LocalDate HOJE = LocalDate.of(2026, 1, 15);

    private final RegistroPontoRepository repository = mock(RegistroPontoRepository.class);
    private final ColaboradorRepository colaboradores = mock(ColaboradorRepository.class);
    private final OcorrenciaService ocorrencias = mock(OcorrenciaService.class);
    private final AnaliseMlService ml = mock(AnaliseMlService.class);
    private final RegistroPontoService service =
            new RegistroPontoService(repository, colaboradores, ocorrencias, ml);

    /** Faz o papel do banco: cada batida salva entra aqui. */
    private final List<RegistroPonto> banco = new ArrayList<>();

    @BeforeEach
    void preparar() {
        Jornada jornada = new Jornada();
        jornada.setHoraEntrada(LocalTime.of(8, 0));
        jornada.setHoraSaida(LocalTime.of(17, 0));
        jornada.setCargaHorariaDiariaMin(480);
        jornada.setIntervaloMinimoMin(60);
        jornada.setToleranciaMin(5);

        Colaborador ana = new Colaborador();
        ana.setId(1L);
        ana.setNome("Ana Teste");
        ana.setMatricula("A001");
        ana.setJornada(jornada);
        when(colaboradores.findById(1L)).thenReturn(Optional.of(ana));

        when(repository.save(any(RegistroPonto.class))).thenAnswer(i -> {
            RegistroPonto r = i.getArgument(0);
            r.setId(banco.size() + 1L);
            banco.add(r);
            return r;
        });
        when(repository.findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(anyLong(), any(), any()))
                .thenAnswer(i -> {
                    LocalDateTime inicio = i.getArgument(1);
                    LocalDateTime fim = i.getArgument(2);
                    return emOrdem().filter(r -> !r.getDataHora().isBefore(inicio)
                            && !r.getDataHora().isAfter(fim)).toList();
                });
        when(repository.findFirstByColaboradorIdAndDataHoraLessThanEqualOrderByDataHoraDesc(anyLong(), any()))
                .thenAnswer(i -> {
                    LocalDateTime limite = i.getArgument(1);
                    return ultima(emOrdem().filter(r -> !r.getDataHora().isAfter(limite)));
                });
        when(repository.findFirstByColaboradorIdAndDataHoraGreaterThanOrderByDataHoraAsc(anyLong(), any()))
                .thenAnswer(i -> {
                    LocalDateTime limite = i.getArgument(1);
                    return emOrdem().filter(r -> r.getDataHora().isAfter(limite)).findFirst();
                });
        when(repository.findFirstByColaboradorIdAndTipoAndDataHoraLessThanEqualOrderByDataHoraDesc(
                anyLong(), any(), any())).thenAnswer(i -> {
                    TipoBatida tipo = i.getArgument(1);
                    LocalDateTime limite = i.getArgument(2);
                    return ultima(emOrdem().filter(r -> r.getTipo() == tipo && !r.getDataHora().isAfter(limite)));
                });
        when(repository.findFirstByColaboradorIdAndTipoAndDataHoraLessThanOrderByDataHoraDesc(
                anyLong(), any(), any())).thenAnswer(i -> {
                    TipoBatida tipo = i.getArgument(1);
                    LocalDateTime limite = i.getArgument(2);
                    return ultima(emOrdem().filter(r -> r.getTipo() == tipo && r.getDataHora().isBefore(limite)));
                });
    }

    private Stream<RegistroPonto> emOrdem() {
        return banco.stream().sorted(Comparator.comparing(RegistroPonto::getDataHora));
    }

    private static Optional<RegistroPonto> ultima(Stream<RegistroPonto> batidas) {
        return batidas.reduce((a, b) -> b);
    }

    private void bater(TipoBatida tipo, LocalDate dia, String hora) {
        service.registrar(new RegistroPontoRequest(1L, tipo, dia.atTime(LocalTime.parse(hora)), null, null));
    }

    private void conferir(TipoOcorrencia tipo, boolean deveGerar) {
        verify(ocorrencias, times(deveGerar ? 1 : 0))
                .registrar(any(), eq(tipo), eq(OrigemDeteccao.REGRA), anyString());
    }

    @ParameterizedTest(name = "intervalo das 12:00 às {0} gera ocorrência: {1}")
    @CsvSource({"13:00, false", "12:59, true"})
    void rn06Intervalo(String retorno, boolean gera) {
        bater(ENTRADA, HOJE, "08:00");
        bater(SAIDA_INTERVALO, HOJE, "12:00");
        bater(RETORNO_INTERVALO, HOJE, retorno);

        conferir(TipoOcorrencia.INTERVALO_INSUFICIENTE, gera);
    }

    @ParameterizedTest(name = "saiu ontem às {0} e entrou hoje às 08:00, gera ocorrência: {1}")
    @CsvSource({"21:00, false", "21:01, true"})
    void rn07DescansoEntreJornadas(String saidaDeOntem, boolean gera) {
        bater(ENTRADA, ONTEM, "12:00");
        bater(SAIDA_INTERVALO, ONTEM, "16:00");
        bater(RETORNO_INTERVALO, ONTEM, "17:00");
        bater(SAIDA, ONTEM, saidaDeOntem);

        bater(ENTRADA, HOJE, "08:00");

        conferir(TipoOcorrencia.INTERJORNADA_VIOLADA, gera);
    }

    // 08:00 às 12:00 e 13:00 até a saída: 17:00 = 8h, 19:00 = 10h
    @ParameterizedTest(name = "saída às {0} gera ocorrência de hora extra: {1}")
    @CsvSource({"19:00, false", "19:01, true"})
    void rn08HoraExtra(String saida, boolean gera) {
        bater(ENTRADA, HOJE, "08:00");
        bater(SAIDA_INTERVALO, HOJE, "12:00");
        bater(RETORNO_INTERVALO, HOJE, "13:00");
        bater(SAIDA, HOJE, saida);

        conferir(TipoOcorrencia.HORA_EXTRA_EXCEDIDA, gera);
    }

    @ParameterizedTest(name = "entrada às {0} gera ocorrência de atraso: {1}")
    @CsvSource({"08:05, false", "08:06, true"})
    void rn09Atraso(String entrada, boolean gera) {
        bater(ENTRADA, HOJE, entrada);

        conferir(TipoOcorrencia.ATRASO, gera);
    }

    // ---------- P04 e P05: corrigidos na RN04 ----------

    @Test
    void saidaSemIntervaloEhAceita() {
        bater(ENTRADA, HOJE, "08:00");

        assertDoesNotThrow(() -> bater(SAIDA, HOJE, "12:00"));
    }

    @Test
    void turnoDaNoiteEhAceito() {
        bater(ENTRADA, ONTEM, "22:00");

        assertDoesNotThrow(() -> {
            bater(SAIDA_INTERVALO, HOJE, "02:00");
            bater(RETORNO_INTERVALO, HOJE, "03:00");
            bater(SAIDA, HOJE, "06:00");
        });
    }
}
