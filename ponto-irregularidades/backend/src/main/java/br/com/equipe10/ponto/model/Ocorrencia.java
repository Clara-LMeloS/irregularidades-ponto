package br.com.equipe10.ponto.model;

import br.com.equipe10.ponto.model.enums.OrigemDeteccao;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Irregularidade detectada em uma batida de ponto, por regra de negócio ou pelo modelo de ML.
 */
@Entity
@Table(name = "ocorrencias")
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Batida que gerou a ocorrência
    @ManyToOne(optional = false)
    @JoinColumn(name = "registro_id", nullable = false)
    private RegistroPonto registro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOcorrencia tipo;

    // REGRA (regras de negócio do sistema) ou ML (modelo de machine learning)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrigemDeteccao origemDeteccao;

    @Column(nullable = false, length = 500)
    private String descricao;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadaEm;

    @Column(nullable = false)
    private boolean resolvida = false;

    // Preenche a data de criação automaticamente ao salvar pela primeira vez
    @PrePersist
    void aoCriar() {
        if (criadaEm == null) {
            criadaEm = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RegistroPonto getRegistro() {
        return registro;
    }

    public void setRegistro(RegistroPonto registro) {
        this.registro = registro;
    }

    public TipoOcorrencia getTipo() {
        return tipo;
    }

    public void setTipo(TipoOcorrencia tipo) {
        this.tipo = tipo;
    }

    public OrigemDeteccao getOrigemDeteccao() {
        return origemDeteccao;
    }

    public void setOrigemDeteccao(OrigemDeteccao origemDeteccao) {
        this.origemDeteccao = origemDeteccao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public void setCriadaEm(LocalDateTime criadaEm) {
        this.criadaEm = criadaEm;
    }

    public boolean isResolvida() {
        return resolvida;
    }

    public void setResolvida(boolean resolvida) {
        this.resolvida = resolvida;
    }
}
