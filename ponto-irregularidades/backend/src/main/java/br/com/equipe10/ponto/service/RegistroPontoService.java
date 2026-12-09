package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.RegistroPontoRequest;
import br.com.equipe10.ponto.dto.RegistroPontoResponse;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.ml.AnaliseMlService;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.*;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.repository.RegistroPontoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.equipe10.ponto.service.OcorrenciaService;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class RegistroPontoService {

    static final Duration INTERVALO_MINIMO_ENTRE_BATIDAS = Duration.ofMinutes(2);
    static final Duration PAUSA_QUE_ABRE_NOVA_JORNADA = Duration.ofHours(11);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM");

    private final RegistroPontoRepository repository;
    private final ColaboradorRepository colaboradorRepository;
    private final OcorrenciaService ocorrenciaService;
    private final AnaliseMlService analiseMlService;

    //conectando o RegistroPontoService ao OcorrenciaService.
    public RegistroPontoService(RegistroPontoRepository repository,
                                ColaboradorRepository colaboradorRepository,
                                OcorrenciaService ocorrenciaService,
                                AnaliseMlService analiseMlService) {
        this.repository = repository;
        this.colaboradorRepository = colaboradorRepository;
        this.ocorrenciaService = ocorrenciaService;
        this.analiseMlService = analiseMlService;
    }

    public RegistroPontoResponse registrar(RegistroPontoRequest request) {
        LocalDateTime dataHora = request.dataHora() != null ? request.dataHora() : LocalDateTime.now();
        OrigemBatida origem = request.origem() != null ? request.origem() : OrigemBatida.WEB;
        String justificativa = (request.justificativa() == null || request.justificativa().isBlank())
                ? null : request.justificativa().trim();

        validarJustificativa(origem, justificativa);
        validarDataNoFuturo(dataHora);
        Colaborador colaborador = buscarColaborador(request.colaboradorId());
        validarColaboradorAtivo(colaborador);
        validarBatidaDuplicada(colaborador.getId(), dataHora);
        validarSequencia(colaborador.getId(), request.tipo(), dataHora);

        RegistroPonto registro = new RegistroPonto();
        registro.setColaborador(colaborador);
        registro.setDataHora(dataHora);
        registro.setTipo(request.tipo());
        registro.setOrigem(origem);
        registro.setJustificativa(justificativa);
        registro.setStatus(StatusRegistro.NORMAL);
        registro = repository.save(registro);

        if (registro.getTipo() == TipoBatida.RETORNO_INTERVALO) {
            verificarIntervalo(registro);
        }
        if (registro.getTipo() == TipoBatida.ENTRADA) {
            verificarInterjornada(registro);
        }
        if (registro.getTipo() == TipoBatida.SAIDA) {
            verificarHoraExtra(registro);
            analiseMlService.analisar(registro);
        }
        if (registro.getTipo() == TipoBatida.ENTRADA) {
            verificarAtraso(registro);
        }

        return RegistroPontoResponse.from(registro);
    }

    @Transactional(readOnly = true)
    public List<RegistroPontoResponse> listarDoDia(Long colaboradorId, LocalDate data) {
        buscarColaborador(colaboradorId);
        LocalDate dia = data != null ? data : LocalDate.now();
        return repository.findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(
                        colaboradorId, dia.atStartOfDay(), dia.atTime(LocalTime.MAX))
                .stream().map(RegistroPontoResponse::from).toList();
    }

    /** Batidas de todos os colaboradores entre dois dias (inclusive). */
    @Transactional(readOnly = true)
    public List<RegistroPontoResponse> listarPeriodo(LocalDate de, LocalDate ate) {
        if (ate.isBefore(de)) {
            throw new RegraNegocioException("A data final não pode ser antes da inicial.");
        }
        if (de.plusDays(62).isBefore(ate)) {
            throw new RegraNegocioException("O período pode ter no máximo 62 dias.");
        }
        return repository.findByDataHoraBetweenOrderByDataHoraAsc(de.atStartOfDay(), ate.atTime(LocalTime.MAX))
                .stream().map(RegistroPontoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RegistroPontoResponse buscarPorId(Long id) {
        return repository.findById(id)
                .map(RegistroPontoResponse::from)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Registro de ponto não encontrado: " + id));
    }

    private void validarJustificativa(OrigemBatida origem, String justificativa) {
        if (origem == OrigemBatida.AJUSTE_MANUAL && justificativa == null) {
            throw new RegraNegocioException("Ajuste manual exige justificativa.");
        }
    }

    private void validarDataNoFuturo(LocalDateTime dataHora) {
        if (dataHora.isAfter(LocalDateTime.now())) {
            throw new RegraNegocioException("A batida não pode ser registrada no futuro.");
        }
    }

    private void validarColaboradorAtivo(Colaborador colaborador) {
        if (!colaborador.isAtivo()) {
            throw new RegraNegocioException("Colaborador inativo não pode registrar ponto.");
        }
    }

    private void validarBatidaDuplicada(Long colaboradorId, LocalDateTime dataHora) {
        Optional<RegistroPonto> anterior = batidaAnterior(colaboradorId, dataHora);
        Optional<RegistroPonto> seguinte = batidaSeguinte(colaboradorId, dataHora);

        for (Optional<RegistroPonto> vizinha : List.of(anterior, seguinte)) {
            vizinha.ifPresent(b -> {
                Duration diferenca = Duration.between(b.getDataHora(), dataHora).abs();
                if (diferenca.compareTo(INTERVALO_MINIMO_ENTRE_BATIDAS) < 0) {
                    throw new RegraNegocioException(
                            "Batida duplicada: já existe uma batida " + quando(b.getDataHora(), dataHora)
                                    + ". O intervalo mínimo entre batidas é de 2 minutos.");
                }
            });
        }
    }

    private void validarSequencia(Long colaboradorId, TipoBatida tipo, LocalDateTime dataHora) {
        Optional<RegistroPonto> anterior = batidaAnterior(colaboradorId, dataHora)
                .filter(b -> mesmaJornada(b.getDataHora(), dataHora));

        Set<TipoBatida> permitidas = proximasPermitidas(anterior.map(RegistroPonto::getTipo).orElse(null));
        if (!permitidas.contains(tipo)) {
            String motivo = anterior
                    .map(b -> "depois de " + nome(b.getTipo()) + " " + quando(b.getDataHora(), dataHora)
                            + ", a próxima batida deve ser " + nomes(permitidas) + ".")
                    .orElse("a jornada deve começar com uma Entrada.");
            throw new RegraNegocioException("Sequência de batidas inválida: " + motivo);
        }

        batidaSeguinte(colaboradorId, dataHora)
                .filter(b -> mesmaJornada(dataHora, b.getDataHora()))
                .filter(b -> !proximasPermitidas(tipo).contains(b.getTipo()))
                .ifPresent(b -> {
                    throw new RegraNegocioException("Sequência de batidas inválida: já existe "
                            + nome(b.getTipo()) + " " + quando(b.getDataHora(), dataHora)
                            + ", que não pode vir depois de " + nome(tipo) + ".");
                });
    }

    static Set<TipoBatida> proximasPermitidas(TipoBatida ultima) {
        if (ultima == null) {
            return Set.of(TipoBatida.ENTRADA);
        }
        return switch (ultima) {
            case ENTRADA -> Set.of(TipoBatida.SAIDA_INTERVALO, TipoBatida.SAIDA);
            case SAIDA_INTERVALO -> Set.of(TipoBatida.RETORNO_INTERVALO);
            case RETORNO_INTERVALO -> Set.of(TipoBatida.SAIDA);
            case SAIDA -> Set.of(TipoBatida.ENTRADA);
        };
    }

    static boolean mesmaJornada(LocalDateTime antes, LocalDateTime depois) {
        return Duration.between(antes, depois).abs().compareTo(PAUSA_QUE_ABRE_NOVA_JORNADA) <= 0;
    }

    private Optional<RegistroPonto> batidaAnterior(Long colaboradorId, LocalDateTime dataHora) {
        return repository.findFirstByColaboradorIdAndDataHoraLessThanEqualOrderByDataHoraDesc(colaboradorId, dataHora);
    }

    private Optional<RegistroPonto> batidaSeguinte(Long colaboradorId, LocalDateTime dataHora) {
        return repository.findFirstByColaboradorIdAndDataHoraGreaterThanOrderByDataHoraAsc(colaboradorId, dataHora);
    }

    static String nome(TipoBatida tipo) {
        return switch (tipo) {
            case ENTRADA -> "Entrada";
            case SAIDA_INTERVALO -> "Saída para o intervalo";
            case RETORNO_INTERVALO -> "Retorno do intervalo";
            case SAIDA -> "Saída";
        };
    }

    private static String nomes(Set<TipoBatida> tipos) {
        return tipos.stream().sorted().map(RegistroPontoService::nome)
                .reduce((a, b) -> a + " ou " + b).orElse("");
    }

    static String quando(LocalDateTime batida, LocalDateTime referencia) {
        String hora = "às " + batida.format(HORA);
        return batida.toLocalDate().equals(referencia.toLocalDate())
                ? hora
                : "em " + batida.format(DIA) + " " + hora;
    }

    private Colaborador buscarColaborador(Long colaboradorId) {
        return colaboradorRepository.findById(colaboradorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Colaborador não encontrado: " + colaboradorId));
    }

    private void verificarIntervalo(RegistroPonto registro) {
        Optional<RegistroPonto> saidaIntervalo =
                repository.findFirstByColaboradorIdAndTipoAndDataHoraLessThanEqualOrderByDataHoraDesc(
                        registro.getColaborador().getId(),
                        TipoBatida.SAIDA_INTERVALO,
                        registro.getDataHora());

        if (saidaIntervalo.isEmpty()) {
            return;
        }

        long minutosIntervalo = Duration.between(
                saidaIntervalo.get().getDataHora(),
                registro.getDataHora()
        ).toMinutes();
        int intervaloMinimo = registro.getColaborador()
                .getJornada()
                .getIntervaloMinimoMin();

        if (minutosIntervalo < intervaloMinimo) {
            ocorrenciaService.registrar(
                    registro,
                    TipoOcorrencia.INTERVALO_INSUFICIENTE,
                    OrigemDeteccao.REGRA,
                    "Intervalo realizado: " + minutosIntervalo
                            + " minutos. Mínimo exigido: " + intervaloMinimo + " minutos.");


        }
    }

    private void verificarInterjornada(RegistroPonto registro) {
        Optional<RegistroPonto> ultimaSaida =
                repository.findFirstByColaboradorIdAndTipoAndDataHoraLessThanOrderByDataHoraDesc(
                        registro.getColaborador().getId(),
                        TipoBatida.SAIDA,
                        registro.getDataHora());

        if (ultimaSaida.isEmpty()) {
            return;
        }

        Duration descansoMinimo = Duration.ofHours(11);

        Duration descansoRealizado = Duration.between(
                ultimaSaida.get().getDataHora(),
                registro.getDataHora()
        );

        if (descansoRealizado.compareTo(descansoMinimo) < 0) {
            ocorrenciaService.registrar(
                    registro,
                    TipoOcorrencia.INTERJORNADA_VIOLADA,
                    OrigemDeteccao.REGRA,
                    "Descanso entre jornadas inferior a 11 horas."
            );
        }
    }

    private void verificarHoraExtra(RegistroPonto registro) {
        LocalDate dia = registro.getDataHora().toLocalDate();

        //registro das batidas do dia em ordem cronológica
        List<RegistroPonto> batidasDoDia =
                repository.findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(
                        registro.getColaborador().getId(),
                        dia.atStartOfDay(),
                        dia.atTime(LocalTime.MAX)
                );
        Duration tempoTrabalhado = Duration.ZERO;
        LocalDateTime inicioPeriodo = null;

        for (RegistroPonto batida : batidasDoDia) {
            switch (batida.getTipo()) {
                case ENTRADA, RETORNO_INTERVALO ->
                        inicioPeriodo = batida.getDataHora();

                case SAIDA_INTERVALO, SAIDA -> {
                    if (inicioPeriodo != null) {
                        tempoTrabalhado = tempoTrabalhado.plus(
                                Duration.between(inicioPeriodo, batida.getDataHora())
                        );
                        inicioPeriodo = null;
                    }
                }
            }
        }
        int cargaHorariaDiaria = registro.getColaborador()
                .getJornada()
                .getCargaHorariaDiariaMin();
        Duration limiteTrabalho = Duration.ofMinutes(cargaHorariaDiaria + 120);

        if (tempoTrabalhado.compareTo(limiteTrabalho) > 0) {
            ocorrenciaService.registrar(
                    registro,
                    TipoOcorrencia.HORA_EXTRA_EXCEDIDA,
                    OrigemDeteccao.REGRA,
                    "Jornada diária ultrapassou o limite de 2 horas extras."
            );
        }
    }
    private void verificarAtraso(RegistroPonto registro) {
        LocalTime horarioPrevisto = registro.getColaborador()
                .getJornada()
                .getHoraEntrada();

        int tolerancia = registro.getColaborador()
                .getJornada()
                .getToleranciaMin();

        LocalTime limiteEntrada = horarioPrevisto.plusMinutes(tolerancia);
        LocalTime horarioReal = registro.getDataHora().toLocalTime();

        if (horarioReal.isAfter(limiteEntrada)) {
            ocorrenciaService.registrar(
                    registro,
                    TipoOcorrencia.ATRASO,
                    OrigemDeteccao.REGRA,
                    "Entrada realizada após o horário permitido."
            );
        }
    }
}
