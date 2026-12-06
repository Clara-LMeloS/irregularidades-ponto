package br.com.equipe10.ponto.model;

import jakarta.persistence.*;

@Entity
@Table(name = "colaboradores")
public class Colaborador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO (Clara): campos: nome, matricula (unica), cpf (unico), email, cargo, departamento, ativo, jornada (@ManyToOne)

    public Long getId() {
        return id;
    }
}
