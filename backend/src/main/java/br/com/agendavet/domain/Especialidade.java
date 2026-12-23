package br.com.agendavet.domain;

import jakarta.persistence.*;

@Entity
public class Especialidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;

    protected Especialidade() {
    }

    public Especialidade(String nome) {
        this.nome = nome.strip();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
}
