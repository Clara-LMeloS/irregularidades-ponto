package br.com.equipe10.ponto.model;

import jakarta.persistence.*;

import java.time.LocalTime;

@Entity
@Table(name = "jornadas")
public class Jornada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private LocalTime horaEntrada;

    @Column(nullable = false)
    private LocalTime horaSaida;

    // Carga horária diária em minutos (ex.: 480 = 8h).
    @Column(nullable = false)
    private Integer cargaHorariaDiariaMin;

    // Intervalo mínimo em minutos
    @Column(nullable = false)
    private Integer intervaloMinimoMin = 60;

    // Tolerância por batida em minutos
    @Column(nullable = false)
    private Integer toleranciaMin = 5;

    // TODO (Julia): campos: descricao, horaEntrada, horaSaida, cargaHorariaDiariaMin, intervaloMinimoMin, toleranciaMin

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalTime getHoraSaida() {
        return horaSaida;
    }

    public void setHoraSaida(LocalTime horaSaida) {
        this.horaSaida = horaSaida;
    }

    public Integer getCargaHorariaDiariaMin() {
        return cargaHorariaDiariaMin;
    }

    public void setCargaHorariaDiariaMin(Integer cargaHorariaDiariaMin) {
        this.cargaHorariaDiariaMin = cargaHorariaDiariaMin;
    }

    public Integer getIntervaloMinimoMin() {
        return intervaloMinimoMin;
    }

    public void setIntervaloMinimoMin(Integer intervaloMinimoMin) {
        this.intervaloMinimoMin = intervaloMinimoMin;
    }

    public Integer getToleranciaMin() {
        return toleranciaMin;
    }

    public void setToleranciaMin(Integer toleranciaMin) {
        this.toleranciaMin = toleranciaMin;
    }
}
