package br.com.equipe10.ponto.ml;

import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemBatida;
import br.com.equipe10.ponto.model.enums.OrigemDeteccao;
import br.com.equipe10.ponto.model.enums.StatusRegistro;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;
import br.com.equipe10.ponto.repository.RegistroPontoRepository;
import br.com.equipe10.ponto.service.OcorrenciaService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Liga o registro de ponto ao modelo de machine learning.
 * Roda na batida de SAIDA, porque o modelo avalia o dia completo.
 */
@Service
public class AnaliseMlService {

    static final int DIAS_DE_HISTORICO = 30;
    /** Usado quando o colaborador ainda não tem um dia anterior (valor típico de quem trabalha 8h). */
    static final double INTERJORNADA_PADRAO_HORAS = 15;

    private final RegistroPontoRepository repository;
    private final OcorrenciaService ocorrenciaService;
    private final ModeloMlClient modelo;

    public AnaliseMlService(RegistroPontoRepository repository,
                            OcorrenciaService ocorrenciaService,
                            ModeloMlClient modelo) {
        this.repository = repository;
        this.ocorrenciaService = ocorrenciaService;
        this.modelo = modelo;
    }

    public void analisar(RegistroPonto saida) {
        montarJornada(saida)
                .flatMap(modelo::prever)
                .ifPresent(previsao -> aplicar(saida, previsao));
    }

    private void aplicar(RegistroPonto saida, PrevisaoMl previsao) {
        saida.setScoreRisco(previsao.scoreRisco());
        if (previsao.irregular()) {
            saida.setStatus(StatusRegistro.SUSPEITO);
            ocorrenciaService.registrar(
                    saida,
                    TipoOcorrencia.PADRAO_SUSPEITO_ML,
                    OrigemDeteccao.ML,
                    "O modelo de ML apontou " + Math.round(previsao.scoreRisco() * 100)
                            + "% de risco de irregularidade neste dia.");
        }
    }

    /** Calcula os 9 campos do modelo. Vazio se o dia estiver incompleto ou sem jornada cadastrada. */
    Optional<JornadaMl> montarJornada(RegistroPonto saida) {
        LocalDate dia = saida.getDataHora().toLocalDate();
        List<RegistroPonto> historico = repository.findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(
                saida.getColaborador().getId(),
                dia.minusDays(DIAS_DE_HISTORICO).atStartOfDay(),
                dia.plusDays(1).atStartOfDay());

        List<RegistroPonto> doDia = historico.stream()
                .filter(b -> b.getDataHora().toLocalDate().equals(dia)).toList();
        List<RegistroPonto> anteriores = historico.stream()
                .filter(b -> b.getDataHora().toLocalDate().isBefore(dia)).toList();

        RegistroPonto entrada = buscar(doDia, TipoBatida.ENTRADA);
        RegistroPonto saidaIntervalo = buscar(doDia, TipoBatida.SAIDA_INTERVALO);
        RegistroPonto retorno = buscar(doDia, TipoBatida.RETORNO_INTERVALO);
        if (entrada == null || saidaIntervalo == null || retorno == null
                || saida.getColaborador().getJornada() == null) {
            return Optional.empty();
        }

        LocalTime entradaPrevista = saida.getColaborador().getJornada().getHoraEntrada();
        double minutoEntrada = minutoDoDia(entrada);
        double minutoPrevisto = entradaPrevista.toSecondOfDay() / 60.0;

        // horário de costume = média das entradas anteriores
        double minutoHabitual = anteriores.stream()
                .filter(b -> b.getTipo() == TipoBatida.ENTRADA)
                .mapToDouble(AnaliseMlService::minutoDoDia)
                .average()
                .orElse(minutoPrevisto);

        RegistroPonto ultimaSaida = buscar(anteriores, TipoBatida.SAIDA);
        double interjornada = ultimaSaida == null
                ? INTERJORNADA_PADRAO_HORAS
                : minutosEntre(ultimaSaida, entrada) / 60;

        boolean ajusteManual = doDia.stream().anyMatch(b -> b.getOrigem() == OrigemBatida.AJUSTE_MANUAL);

        return Optional.of(new JornadaMl(
                dia.getDayOfWeek().getValue() - 1, // no modelo, segunda-feira = 0
                Math.max(0, minutoEntrada - minutoPrevisto),
                Math.abs(minutoEntrada - minutoHabitual),
                minutosEntre(saidaIntervalo, retorno),
                (minutosEntre(entrada, saidaIntervalo) + minutosEntre(retorno, saida)) / 60,
                interjornada,
                ajusteManual ? 1 : 0,
                entrada.getDataHora().getSecond() == 0 ? 1 : 0,
                entrada.getOrigem().name()));
    }

    /** Última batida do tipo na lista, ou null. */
    private static RegistroPonto buscar(List<RegistroPonto> batidas, TipoBatida tipo) {
        return batidas.stream().filter(b -> b.getTipo() == tipo).reduce((a, b) -> b).orElse(null);
    }

    private static double minutoDoDia(RegistroPonto batida) {
        return batida.getDataHora().toLocalTime().toSecondOfDay() / 60.0;
    }

    private static double minutosEntre(RegistroPonto inicio, RegistroPonto fim) {
        return Duration.between(inicio.getDataHora(), fim.getDataHora()).toSeconds() / 60.0;
    }
}
