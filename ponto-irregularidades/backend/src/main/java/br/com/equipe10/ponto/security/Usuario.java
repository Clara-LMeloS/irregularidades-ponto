package br.com.equipe10.ponto.security;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @Column(length = 100)
    String username;

    @Column(nullable = false)
    String senhaHash;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    Perfil perfil;

    @Column(unique = true)
    Long colaboradorId;

    protected Usuario() {
    }

    public Usuario(String username,
                   String senhaHash,
                   Perfil perfil,
                   Long colaboradorId) {

        this.username = username;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
        this.colaboradorId = colaboradorId;
    }

    public enum Perfil {
        EMPRESA,
        FUNCIONARIO
    }
}