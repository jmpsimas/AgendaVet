package br.com.agendavet.domain;

import br.com.agendavet.exception.RegraDeNegocioException;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.Instant;

@Entity
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Animal animal;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Veterinario veterinario;
    private Instant inicio;
    private Instant fim;
    @Enumerated(EnumType.STRING)
    private StatusConsulta status = StatusConsulta.AGENDADA;
    private String motivo;
    private String anotacoes;
    private String motivoCancelamento;
    @Version
    private Long versao;

    protected Consulta() {
    }

    public Consulta(Animal animal, Veterinario veterinario, Instant inicio, Duration duracao, String motivo) {
        this.animal = animal;
        this.veterinario = veterinario;
        this.inicio = inicio;
        this.fim = inicio.plus(duracao);
        this.motivo = motivo.strip();
    }

    /** O novo horário precisa ser confirmado outra vez. */
    public void reagendar(Instant novoInicio, Duration duracao) {
        if (!status.permiteReagendar()) {
            throw new RegraDeNegocioException("Consulta com status " + status + " não pode ser reagendada.");
        }
        this.inicio = novoInicio;
        this.fim = novoInicio.plus(duracao);
        this.status = StatusConsulta.AGENDADA;
    }

    public void confirmar() {
        mudarPara(StatusConsulta.CONFIRMADA);
    }

    public void iniciarAtendimento() {
        mudarPara(StatusConsulta.EM_ATENDIMENTO);
    }

    public void finalizar(String anotacoes) {
        mudarPara(StatusConsulta.FINALIZADA);
        this.anotacoes = anotacoes.strip();
    }

    public void cancelar(String motivo) {
        mudarPara(StatusConsulta.CANCELADA);
        this.motivoCancelamento = motivo.strip();
    }

    private void mudarPara(StatusConsulta destino) {
        if (!status.podeMudarPara(destino)) {
            throw new RegraDeNegocioException("Não é possível mudar o status de " + status + " para " + destino + ".");
        }
        this.status = destino;
    }

    public Long getId() { return id; }
    public Animal getAnimal() { return animal; }
    public Veterinario getVeterinario() { return veterinario; }
    public Instant getInicio() { return inicio; }
    public Instant getFim() { return fim; }
    public Duration getDuracao() { return Duration.between(inicio, fim); }
    public StatusConsulta getStatus() { return status; }
    public String getMotivo() { return motivo; }
    public String getAnotacoes() { return anotacoes; }
    public String getMotivoCancelamento() { return motivoCancelamento; }
}
