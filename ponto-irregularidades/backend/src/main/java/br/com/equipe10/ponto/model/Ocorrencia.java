package br.com.equipe10.ponto.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ocorrencias")
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO (Isabela): campos: registro (@ManyToOne), tipo, origemDeteccao, descricao, criadaEm, resolvida

    public Long getId() {
        return id;
    }
}
