package br.com.agendavet.service;

import br.com.agendavet.domain.Animal;
import br.com.agendavet.domain.Consulta;
import br.com.agendavet.domain.Veterinario;
import br.com.agendavet.dto.AgendamentoRequest;
import br.com.agendavet.exception.ConflitoException;
import br.com.agendavet.repository.AnimalRepository;
import br.com.agendavet.repository.ConsultaRepository;
import br.com.agendavet.repository.VeterinarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultaServiceBarreiraTest {

    private final ConsultaRepository consultas = mock(ConsultaRepository.class);
    private final VeterinarioRepository veterinarios = mock(VeterinarioRepository.class);
    private final AnimalRepository animais = mock(AnimalRepository.class);
    private final ConsultaService service = new ConsultaService(consultas, veterinarios, animais,
            Clock.fixed(Instant.parse("2030-01-10T12:00:00Z"), ZoneOffset.UTC));

    @Test
    void traduzViolacaoDaRestricaoDoBancoEmConflito() {
        when(veterinarios.buscarComBloqueio(1L)).thenReturn(Optional.of(mock(Veterinario.class)));
        when(animais.buscarComBloqueio(2L)).thenReturn(Optional.of(mock(Animal.class)));
        when(consultas.saveAndFlush(any(Consulta.class))).thenThrow(new DataIntegrityViolationException(
                "falha", new RuntimeException("viola a restrição \"ex_consulta_animal\"")));

        assertThatThrownBy(() -> service.agendar(new AgendamentoRequest(
                2L, 1L, OffsetDateTime.parse("2030-01-11T12:00:00Z"), null, "Rotina")))
                .isInstanceOf(ConflitoException.class).hasMessageContaining("animal");
    }
}
