package br.com.agendavet.domain;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Tutor tutor;
    private String nome;
    private String especie;
    private String raca;
    private LocalDate dataNascimento;

    protected Animal() {
    }

    public Animal(Tutor tutor, String nome, String especie, String raca, LocalDate dataNascimento) {
        atualizar(tutor, nome, especie, raca, dataNascimento);
    }

    public void atualizar(Tutor tutor, String nome, String especie, String raca, LocalDate dataNascimento) {
        this.tutor = tutor;
        this.nome = nome.strip();
        this.especie = especie.strip();
        this.raca = raca == null || raca.isBlank() ? null : raca.strip();
        this.dataNascimento = dataNascimento;
    }

    public Long getId() { return id; }
    public Tutor getTutor() { return tutor; }
    public String getNome() { return nome; }
    public String getEspecie() { return especie; }
    public String getRaca() { return raca; }
    public LocalDate getDataNascimento() { return dataNascimento; }
}
