package br.com.equipe10.ponto.dto;

import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Ocorrencia;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemDeteccao;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;

import java.time.LocalDateTime;

/** Irregularidade com os dados do colaborador e da batida que a gerou. */
public record OcorrenciaResponse(
        Long id,
        TipoOcorrencia tipo,
        OrigemDeteccao origemDeteccao,
        String descricao,
        LocalDateTime criadaEm,
        boolean resolvida,
        Long registroId,
        TipoBatida tipoBatida,
        LocalDateTime dataHoraBatida,
        Long colaboradorId,
        String colaboradorNome,
        String matricula
) {

    public static OcorrenciaResponse from(Ocorrencia ocorrencia) {
        RegistroPonto registro = ocorrencia.getRegistro();
        Colaborador colaborador = registro.getColaborador();
        return new OcorrenciaResponse(
                ocorrencia.getId(),
                ocorrencia.getTipo(),
                ocorrencia.getOrigemDeteccao(),
                ocorrencia.getDescricao(),
                ocorrencia.getCriadaEm(),
                ocorrencia.isResolvida(),
                registro.getId(),
                registro.getTipo(),
                registro.getDataHora(),
                colaborador.getId(),
                colaborador.getNome(),
                colaborador.getMatricula()
        );
    }
}
