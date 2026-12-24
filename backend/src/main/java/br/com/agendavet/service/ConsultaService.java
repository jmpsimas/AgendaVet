package br.com.agendavet.service;

import br.com.agendavet.domain.Animal;
import br.com.agendavet.domain.Consulta;
import br.com.agendavet.domain.StatusConsulta;
import br.com.agendavet.domain.Veterinario;
import br.com.agendavet.dto.*;
import br.com.agendavet.exception.ConflitoException;
import br.com.agendavet.exception.RecursoNaoEncontradoException;
import br.com.agendavet.exception.RegraDeNegocioException;
import br.com.agendavet.repository.AnimalRepository;
import br.com.agendavet.repository.ConsultaRepository;
import br.com.agendavet.repository.VeterinarioRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

@Service
@Transactional(readOnly = true)
public class ConsultaService {

    private static final int DURACAO_PADRAO_MINUTOS = 30;
    private static final String VETERINARIO_OCUPADO = "O veterinário já tem uma consulta nesse horário.";
    private static final String ANIMAL_OCUPADO = "O animal já tem uma consulta nesse horário.";

    private final ConsultaRepository consultas;
    private final VeterinarioRepository veterinarios;
    private final AnimalRepository animais;
    private final Clock relogio;

    public ConsultaService(ConsultaRepository consultas, VeterinarioRepository veterinarios,
                           AnimalRepository animais, Clock relogio) {
        this.consultas = consultas;
        this.veterinarios = veterinarios;
        this.animais = animais;
        this.relogio = relogio;
    }

    public ConsultaResponse obter(Long id) {
        return ConsultaResponse.de(exigir(id));
    }

    public Page<ConsultaResponse> buscar(FiltroConsulta filtro, Pageable pagina) {
        return consultas.findAll(criterios(filtro), pagina).map(ConsultaResponse::de);
    }

    @Transactional
    public ConsultaResponse agendar(AgendamentoRequest dados) {
        Instant inicio = exigirFuturo(dados.inicio().toInstant());
        Duration duracao = duracao(dados.duracaoMinutos(), Duration.ofMinutes(DURACAO_PADRAO_MINUTOS));
        // Sempre veterinário antes de animal: a ordem fixa evita deadlock.
        Veterinario veterinario = bloquearVeterinario(dados.veterinarioId());
        Animal animal = bloquearAnimal(dados.animalId());
        exigirLivre(veterinario.getId(), animal.getId(), inicio, inicio.plus(duracao), null);
        return gravar(new Consulta(animal, veterinario, inicio, duracao, dados.motivo()));
    }

    @Transactional
    public ConsultaResponse reagendar(Long id, ReagendamentoRequest dados) {
        Consulta consulta = exigir(id);
        Instant inicio = exigirFuturo(dados.inicio().toInstant());
        Duration duracao = duracao(dados.duracaoMinutos(), consulta.getDuracao());
        Long veterinarioId = consulta.getVeterinario().getId();
        Long animalId = consulta.getAnimal().getId();
        bloquearVeterinario(veterinarioId);
        bloquearAnimal(animalId);
        exigirLivre(veterinarioId, animalId, inicio, inicio.plus(duracao), id);
        consulta.reagendar(inicio, duracao);
        return gravar(consulta);
    }

    @Transactional
    public ConsultaResponse confirmar(Long id) {
        return alterar(id, Consulta::confirmar);
    }

    @Transactional
    public ConsultaResponse iniciarAtendimento(Long id) {
        return alterar(id, Consulta::iniciarAtendimento);
    }

    @Transactional
    public ConsultaResponse finalizar(Long id, FinalizacaoRequest dados) {
        return alterar(id, consulta -> consulta.finalizar(dados.anotacoes()));
    }

    @Transactional
    public ConsultaResponse cancelar(Long id, CancelamentoRequest dados) {
        return alterar(id, consulta -> consulta.cancelar(dados.motivo()));
    }

    private ConsultaResponse alterar(Long id, Consumer<Consulta> mudanca) {
        Consulta consulta = exigir(id);
        mudanca.accept(consulta);
        return gravar(consulta);
    }

    /** As restrições do banco são a última barreira caso a checagem acima seja contornada. */
    private ConsultaResponse gravar(Consulta consulta) {
        try {
            return ConsultaResponse.de(consultas.saveAndFlush(consulta));
        } catch (DataIntegrityViolationException e) {
            String causa = String.valueOf(e.getMostSpecificCause().getMessage());
            if (causa.contains("ex_consulta_veterinario")) {
                throw new ConflitoException(VETERINARIO_OCUPADO);
            }
            if (causa.contains("ex_consulta_animal")) {
                throw new ConflitoException(ANIMAL_OCUPADO);
            }
            throw e;
        }
    }

    private void exigirLivre(Long veterinarioId, Long animalId, Instant inicio, Instant fim, Long ignorarId) {
        if (consultas.veterinarioOcupado(veterinarioId, inicio, fim, ignorarId)) {
            throw new ConflitoException(VETERINARIO_OCUPADO);
        }
        if (consultas.animalOcupado(animalId, inicio, fim, ignorarId)) {
            throw new ConflitoException(ANIMAL_OCUPADO);
        }
    }

    private Instant exigirFuturo(Instant inicio) {
        if (!inicio.isAfter(relogio.instant())) {
            throw new RegraDeNegocioException("A consulta precisa ser marcada para uma data futura.");
        }
        return inicio;
    }

    private static Duration duracao(Integer minutos, Duration padrao) {
        return minutos == null ? padrao : Duration.ofMinutes(minutos);
    }

    private Consulta exigir(Long id) {
        return consultas.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Consulta não encontrada."));
    }

    private Veterinario bloquearVeterinario(Long id) {
        return veterinarios.buscarComBloqueio(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veterinário não encontrado."));
    }

    private Animal bloquearAnimal(Long id) {
        return animais.buscarComBloqueio(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Animal não encontrado."));
    }

    private Specification<Consulta> criterios(FiltroConsulta f) {
        return (consulta, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (f.de() != null) {
                p.add(cb.greaterThanOrEqualTo(consulta.get("inicio"), inicioDoDia(f.de())));
            }
            if (f.ate() != null) {
                p.add(cb.lessThan(consulta.get("inicio"), inicioDoDia(f.ate().plusDays(1))));
            }
            if (f.status() != null) {
                p.add(cb.equal(consulta.get("status"), f.status()));
            }
            if (Boolean.TRUE.equals(f.pendentes())) {
                p.add(consulta.get("status").in(Arrays.stream(StatusConsulta.values())
                        .filter(StatusConsulta::pendente).toList()));
            }
            if (f.veterinarioId() != null) {
                p.add(cb.equal(consulta.get("veterinario").get("id"), f.veterinarioId()));
            }
            if (f.animalId() != null) {
                p.add(cb.equal(consulta.get("animal").get("id"), f.animalId()));
            }
            if (f.tutorId() != null) {
                p.add(cb.equal(consulta.get("animal").get("tutor").get("id"), f.tutorId()));
            }
            return cb.and(p.toArray(Predicate[]::new));
        };
    }

    private Instant inicioDoDia(LocalDate data) {
        return data.atStartOfDay(relogio.getZone()).toInstant();
    }
}
