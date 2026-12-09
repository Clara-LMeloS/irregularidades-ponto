package br.com.equipe10.ponto.ai;

import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.security.Acesso;
import br.com.equipe10.ponto.service.OcorrenciaService;
import br.com.equipe10.ponto.service.RegistroPontoService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Consultas que a Clara pode fazer no sistema. São todas só de leitura.
 * Funcionário só consulta os próprios dados; a empresa consulta todos (ver Acesso).
 * Tudo o que sai daqui é enviado ao Groq: por isso não devolvemos CPF nem e-mail.
 */
@Component
public class PontoTools {

    public record DadosColaborador(String nome, String cargo, String departamento, boolean ativo,
                                   String jornada, String horaEntrada, String horaSaida,
                                   Integer cargaDiariaMin, Integer intervaloMinimoMin, Integer toleranciaMin) {
    }

    public record DadosOcorrencia(String tipo, String descricao, String detectadaPor, String dataHoraBatida) {
    }

    public record DadosOcorrenciaEquipe(String colaborador, String matricula, String tipo, String descricao,
                                        String detectadaPor, String dataHoraBatida) {
    }

    public record ResumoColaborador(String nome, String matricula, String cargo, boolean ativo) {
    }

    public record DadosBatida(String tipo, String dataHora, String origem, String status) {
    }

    private final ColaboradorRepository colaboradorRepository;
    private final RegistroPontoService registroPontoService;
    private final OcorrenciaService ocorrenciaService;
    private final Acesso acesso;

    public PontoTools(ColaboradorRepository colaboradorRepository,
                      RegistroPontoService registroPontoService,
                      OcorrenciaService ocorrenciaService,
                      Acesso acesso) {
        this.colaboradorRepository = colaboradorRepository;
        this.registroPontoService = registroPontoService;
        this.ocorrenciaService = ocorrenciaService;
        this.acesso = acesso;
    }

    @Tool(description = "Busca o cadastro de um colaborador e a jornada de trabalho dele pela matrícula")
    public DadosColaborador buscarColaborador(
            @ToolParam(description = "Matrícula do colaborador, por exemplo A001") String matricula) {
        Colaborador c = encontrar(matricula);
        Jornada j = c.getJornada();
        if (j == null) {
            return new DadosColaborador(c.getNome(), c.getCargo(), c.getDepartamento(), c.isAtivo(),
                    "sem jornada cadastrada", null, null, null, null, null);
        }
        return new DadosColaborador(c.getNome(), c.getCargo(), c.getDepartamento(), c.isAtivo(),
                j.getDescricao(), j.getHoraEntrada().toString(), j.getHoraSaida().toString(),
                j.getCargaHorariaDiariaMin(), j.getIntervaloMinimoMin(), j.getToleranciaMin());
    }

    @Tool(description = "Lista as irregularidades (ocorrências) em aberto de um colaborador")
    public List<DadosOcorrencia> listarOcorrenciasAbertas(
            @ToolParam(description = "Matrícula do colaborador, por exemplo A001") String matricula) {
        return ocorrenciaService.listarAbertas(encontrar(matricula).getId()).stream()
                .map(o -> new DadosOcorrencia(o.tipo().name(), o.descricao(),
                        o.origemDeteccao().name(), o.dataHoraBatida().toString()))
                .toList();
    }

    @Tool(description = "Procura colaboradores pelo nome ou parte dele e devolve nome, matrícula e cargo "
            + "(no máximo 10). Use para descobrir a matrícula quando a pessoa disser só o nome")
    public List<ResumoColaborador> procurarColaboradorPorNome(
            @ToolParam(description = "Nome ou parte do nome, por exemplo Ana") String nome) {
        if (nome == null || nome.isBlank()) {
            return List.of();
        }
        Long proprioId = acesso.ehEmpresa() ? null : acesso.limitar(null); // funcionário só encontra a si mesmo
        return colaboradorRepository.findTop10ByNomeContainingIgnoreCaseOrderByNomeAsc(nome.trim()).stream()
                .filter(c -> proprioId == null || proprioId.equals(c.getId()))
                .map(c -> new ResumoColaborador(c.getNome(), c.getMatricula(), c.getCargo(), c.isAtivo()))
                .toList();
    }

    @Tool(description = "Lista as irregularidades em aberto de todos os colaboradores, das mais recentes "
            + "para as mais antigas (no máximo 50). Só a empresa pode usar")
    public List<DadosOcorrenciaEquipe> listarOcorrenciasDaEmpresa() {
        if (!acesso.ehEmpresa()) {
            throw new AccessDeniedException("Só a empresa pode ver as irregularidades de todos.");
        }
        return ocorrenciaService.listarAbertas(null).stream()
                .limit(50)
                .map(o -> new DadosOcorrenciaEquipe(o.colaboradorNome(), o.matricula(), o.tipo().name(),
                        o.descricao(), o.origemDeteccao().name(), o.dataHoraBatida().toString()))
                .toList();
    }

    @Tool(description = "Lista as batidas de ponto de um colaborador em um dia")
    public List<DadosBatida> listarBatidasDoDia(
            @ToolParam(description = "Matrícula do colaborador, por exemplo A001") String matricula,
            @ToolParam(description = "Dia no formato AAAA-MM-DD. Omita para consultar hoje", required = false) String data) {
        LocalDate dia = (data == null || data.isBlank()) ? LocalDate.now() : LocalDate.parse(data.trim());
        return registroPontoService.listarDoDia(encontrar(matricula).getId(), dia).stream()
                .map(r -> new DadosBatida(r.tipo().name(), r.dataHora().toString(),
                        r.origem().name(), r.status().name()))
                .toList();
    }

    private Colaborador encontrar(String matricula) {
        Colaborador colaborador = colaboradorRepository.findByMatricula(matricula == null ? "" : matricula.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhum colaborador encontrado com a matrícula " + matricula + "."));
        acesso.limitar(colaborador.getId());
        return colaborador;
    }
}
