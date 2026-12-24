package br.com.agendavet.service;

import br.com.agendavet.IntegracaoTest;
import br.com.agendavet.domain.StatusConsulta;
import br.com.agendavet.dto.*;
import br.com.agendavet.exception.ConflitoException;
import br.com.agendavet.exception.RecursoNaoEncontradoException;
import br.com.agendavet.exception.RegraDeNegocioException;
import br.com.agendavet.repository.ConsultaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConsultaServiceTest extends IntegracaoTest {

    private static final OffsetDateTime AMANHA = AGORA.plus(Duration.ofDays(1)).atOffset(ZoneOffset.UTC);

    @Autowired
    ConsultaService consultas;
    @Autowired
    TutorService tutores;
    @Autowired
    AnimalService animais;
    @Autowired
    VeterinarioService veterinarios;
    @Autowired
    PainelService painel;
    @Autowired
    ConsultaRepository repositorio;
    @Autowired
    PlatformTransactionManager transacoes;

    Long rex;
    Long mimi;
    Long vetA;
    Long vetB;

    @BeforeEach
    void cadastrar() {
        Long tutor = tutores.cadastrar(new TutorRequest("Tutor Teste", "tutor@example.com", "0000")).id();
        rex = animais.cadastrar(new AnimalRequest(tutor, "Rex", "Cão", null, null)).id();
        mimi = animais.cadastrar(new AnimalRequest(tutor, "Mimi", "Gato", null, null)).id();
        Long clinica = veterinarios.cadastrarEspecialidade(new EspecialidadeRequest("Clínica geral")).id();
        vetA = veterinarios.cadastrar(new VeterinarioRequest("Vet A", "SP-1", Set.of(clinica))).id();
        vetB = veterinarios.cadastrar(new VeterinarioRequest("Vet B", "SP-2", Set.of(clinica))).id();
    }

    @Test
    void agendaConsultaValidaComDuracaoPadrao() {
        ConsultaResponse consulta = agendar(rex, vetA, AMANHA);

        assertThat(consulta.status()).isEqualTo(StatusConsulta.AGENDADA);
        assertThat(Duration.between(consulta.inicio(), consulta.fim())).hasMinutes(30);
        assertThat(consultas.obter(consulta.id()).animalNome()).isEqualTo("Rex");
    }

    @Test
    void recusaDataPassadaEOInstanteAtual() {
        for (OffsetDateTime inicio : List.of(AMANHA.minusDays(2), AGORA.atOffset(ZoneOffset.UTC))) {
            assertThatThrownBy(() -> agendar(rex, vetA, inicio))
                    .isInstanceOf(RegraDeNegocioException.class).hasMessageContaining("futura");
        }
    }

    @Test
    void recusaConflitoDeVeterinarioEDeAnimal() {
        agendar(rex, vetA, AMANHA);

        assertThatThrownBy(() -> agendar(mimi, vetA, AMANHA.plusMinutes(15)))
                .isInstanceOf(ConflitoException.class).hasMessageContaining("veterinário");
        assertThatThrownBy(() -> agendar(rex, vetB, AMANHA.minusMinutes(15)))
                .isInstanceOf(ConflitoException.class).hasMessageContaining("animal");
    }

    @Test
    void recusaReferenciaInexistente() {
        assertThatThrownBy(() -> agendar(999L, vetA, AMANHA)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> agendar(rex, 999L, AMANHA)).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void reagendaLiberandoOHorarioAnteriorEExigindoNovaConfirmacao() {
        Long id = agendar(rex, vetA, AMANHA).id();
        consultas.confirmar(id);

        // Sobrepõe o próprio horário antigo, o que não é conflito.
        ConsultaResponse nova = consultas.reagendar(id, new ReagendamentoRequest(AMANHA.plusMinutes(15), null));

        assertThat(nova.status()).isEqualTo(StatusConsulta.AGENDADA);
        assertThat(nova.inicio()).isEqualTo(AMANHA.plusMinutes(15).toInstant());
        consultas.reagendar(id, new ReagendamentoRequest(AMANHA.plusHours(3), null));
        assertThat(agendar(mimi, vetA, AMANHA).id()).isNotNull();
    }

    @Test
    void reagendamentoEmConflitoMantemOHorarioOriginal() {
        agendar(rex, vetA, AMANHA);
        Long id = agendar(mimi, vetA, AMANHA.plusHours(1)).id();

        assertThatThrownBy(() -> consultas.reagendar(id, new ReagendamentoRequest(AMANHA, null)))
                .isInstanceOf(ConflitoException.class);
        assertThat(consultas.obter(id).inicio()).isEqualTo(AMANHA.plusHours(1).toInstant());
    }

    @Test
    void cancelamentoGuardaMotivoELiberaOHorario() {
        Long id = agendar(rex, vetA, AMANHA).id();

        ConsultaResponse cancelada = consultas.cancelar(id, new CancelamentoRequest("Tutor desistiu"));

        assertThat(cancelada.motivoCancelamento()).isEqualTo("Tutor desistiu");
        assertThat(agendar(rex, vetA, AMANHA).id()).isNotEqualTo(id);
        assertThatThrownBy(() -> consultas.reagendar(id, new ReagendamentoRequest(AMANHA.plusHours(2), null)))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void percorreOFluxoAteFinalizarEDepoisNaoCancela() {
        Long id = agendar(rex, vetA, AMANHA).id();
        consultas.confirmar(id);
        consultas.iniciarAtendimento(id);
        consultas.finalizar(id, new FinalizacaoRequest("Vacina aplicada"));

        assertThatThrownBy(() -> consultas.cancelar(id, new CancelamentoRequest("x")))
                .isInstanceOf(RegraDeNegocioException.class);
        var historico = consultas.buscar(
                new FiltroConsulta(null, null, StatusConsulta.FINALIZADA, null, rex, null, null), PageRequest.of(0, 10));
        assertThat(historico.getContent()).extracting(ConsultaResponse::anotacoes)
                .containsExactly("Vacina aplicada");
    }

    @Test
    void concorrenciaNoMesmoVeterinarioGravaApenasUma() throws Exception {
        assertThat(simultaneamente(() -> agendar(rex, vetA, AMANHA), () -> agendar(mimi, vetA, AMANHA)))
                .hasSize(1).first().isInstanceOf(ConflitoException.class);
        assertThat(totalDeConsultas()).isOne();
    }

    @Test
    void concorrenciaNoMesmoAnimalGravaApenasUma() throws Exception {
        assertThat(simultaneamente(() -> agendar(rex, vetA, AMANHA), () -> agendar(rex, vetB, AMANHA)))
                .hasSize(1).first().isInstanceOf(ConflitoException.class);
        assertThat(totalDeConsultas()).isOne();
    }

    @Test
    void alteracaoSobreVersaoDesatualizadaNaoSobrescreveAOutra() {
        Long id = agendar(rex, vetA, AMANHA).id();
        var externa = new TransactionTemplate(transacoes);
        var paralela = new TransactionTemplate(transacoes);
        paralela.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        assertThatThrownBy(() -> externa.executeWithoutResult(tx -> {
            var antiga = repositorio.findById(id).orElseThrow();
            paralela.executeWithoutResult(outra -> consultas.cancelar(id, new CancelamentoRequest("Tutor avisou")));
            antiga.confirmar();
        })).isInstanceOf(OptimisticLockingFailureException.class);
        assertThat(consultas.obter(id).status()).isEqualTo(StatusConsulta.CANCELADA);
    }

    @Test
    void painelContaODiaNoFusoDaClinica() {
        agendar(rex, vetA, OffsetDateTime.parse("2030-01-11T02:30:00Z")); // ainda dia 10 em São Paulo
        Long cancelada = agendar(mimi, vetB, OffsetDateTime.parse("2030-01-10T15:00:00Z")).id();
        consultas.cancelar(cancelada, new CancelamentoRequest("Imprevisto"));
        agendar(rex, vetA, OffsetDateTime.parse("2030-01-11T13:00:00Z"));

        assertThat(painel.resumo(null))
                .isEqualTo(new PainelResponse(LocalDate.parse("2030-01-10"), 2, 1, 0, 1));
    }

    private ConsultaResponse agendar(Long animal, Long veterinario, OffsetDateTime inicio) {
        return consultas.agendar(new AgendamentoRequest(animal, veterinario, inicio, null, "Rotina"));
    }

    private int totalDeConsultas() {
        return jdbc.queryForObject("select count(*) from consulta", Integer.class);
    }

    /** Dispara as ações ao mesmo tempo e devolve as falhas. */
    private static List<Throwable> simultaneamente(Runnable... acoes) throws InterruptedException {
        var largada = new CyclicBarrier(acoes.length);
        List<Throwable> falhas = new ArrayList<>();
        try (var executor = Executors.newFixedThreadPool(acoes.length)) {
            List<Future<Object>> tarefas = new ArrayList<>();
            for (Runnable acao : acoes) {
                tarefas.add(executor.submit(() -> {
                    largada.await();
                    acao.run();
                    return null;
                }));
            }
            for (Future<Object> tarefa : tarefas) {
                try {
                    tarefa.get();
                } catch (ExecutionException e) {
                    falhas.add(e.getCause());
                }
            }
        }
        return falhas;
    }
}
