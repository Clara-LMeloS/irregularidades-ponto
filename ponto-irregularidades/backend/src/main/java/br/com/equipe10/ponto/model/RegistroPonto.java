package br.com.equipe10.ponto.model;

import jakarta.persistence.*;

@Entity
@Table(name = "registros_ponto")
public class RegistroPonto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO (Isabela): campos: colaborador (@ManyToOne), dataHora, tipo, origem, justificativa, scoreRisco, status

    public Long getId() {
        return id;
    }
}
