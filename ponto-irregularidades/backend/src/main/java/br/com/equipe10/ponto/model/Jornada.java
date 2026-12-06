package br.com.equipe10.ponto.model;

import jakarta.persistence.*;

@Entity
@Table(name = "jornadas")
public class Jornada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO (Julia): campos: descricao, horaEntrada, horaSaida, cargaHorariaDiariaMin, intervaloMinimoMin, toleranciaMin

    public Long getId() {
        return id;
    }
}
