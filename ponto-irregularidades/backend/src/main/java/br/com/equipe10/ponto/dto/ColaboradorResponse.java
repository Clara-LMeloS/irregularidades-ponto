package br.com.equipe10.ponto.dto;

import br.com.equipe10.ponto.model.Colaborador;

public record ColaboradorResponse(
        Long id,
        String nome,
        String matricula,
        String cpf,
        String email,
        String cargo,
        String departamento,
        boolean ativo,
        Long jornadaId
) {
    public static ColaboradorResponse from(Colaborador colaborador) {
        return new ColaboradorResponse(
                colaborador.getId(),
                colaborador.getNome(),
                colaborador.getMatricula(),
                colaborador.getCpf(),
                colaborador.getEmail(),
                colaborador.getCargo(),
                colaborador.getDepartamento(),
                colaborador.isAtivo(),
                colaborador.getJornada().getId()
        );
    }
}
