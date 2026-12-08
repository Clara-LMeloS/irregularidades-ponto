package br.com.equipe10.ponto.model;

import br.com.equipe10.ponto.model.enums.OrigemBatida;
import br.com.equipe10.ponto.model.enums.StatusRegistro;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "registros_ponto")
public class RegistroPonto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "colaborador_id", nullable = false)
    private Colaborador colaborador;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoBatida tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrigemBatida origem;

    @Column(length = 500)
    private String justificativa;

    private Double scoreRisco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusRegistro status = StatusRegistro.NORMAL;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Colaborador getColaborador() {
        return colaborador;
    }

    public void setColaborador(Colaborador colaborador) {
        this.colaborador = colaborador;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public TipoBatida getTipo() {
        return tipo;
    }

    public void setTipo(TipoBatida tipo) {
        this.tipo = tipo;
    }

    public OrigemBatida getOrigem() {
        return origem;
    }

    public void setOrigem(OrigemBatida origem) {
        this.origem = origem;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }

    public Double getScoreRisco() {
        return scoreRisco;
    }

    public void setScoreRisco(Double scoreRisco) {
        this.scoreRisco = scoreRisco;
    }

    public StatusRegistro getStatus() {
        return status;
    }

    public void setStatus(StatusRegistro status) {
        this.status = status;
    }
}
