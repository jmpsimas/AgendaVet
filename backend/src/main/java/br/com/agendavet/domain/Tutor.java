package br.com.agendavet.domain;

import jakarta.persistence.*;

@Entity
public class Tutor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String email;
    private String telefone;

    protected Tutor() {
    }

    public Tutor(String nome, String email, String telefone) {
        atualizar(nome, email, telefone);
    }

    public void atualizar(String nome, String email, String telefone) {
        this.nome = nome.strip();
        this.email = email.strip();
        this.telefone = telefone.strip();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
}
