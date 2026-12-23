package br.com.agendavet.domain;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Entity
public class Veterinario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String crmv;
    @ManyToMany
    @JoinTable(name = "veterinario_especialidade",
            joinColumns = @JoinColumn(name = "veterinario_id"),
            inverseJoinColumns = @JoinColumn(name = "especialidade_id"))
    private Set<Especialidade> especialidades = new HashSet<>();

    protected Veterinario() {
    }

    public Veterinario(String nome, String crmv, Set<Especialidade> especialidades) {
        atualizar(nome, crmv, especialidades);
    }

    public void atualizar(String nome, String crmv, Set<Especialidade> novas) {
        this.nome = nome.strip();
        this.crmv = crmv.strip().toUpperCase(Locale.ROOT);
        this.especialidades.clear();
        this.especialidades.addAll(novas);
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCrmv() { return crmv; }
    public Set<Especialidade> getEspecialidades() { return especialidades; }
}
