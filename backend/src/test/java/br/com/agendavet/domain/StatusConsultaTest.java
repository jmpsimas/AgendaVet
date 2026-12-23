package br.com.agendavet.domain;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static br.com.agendavet.domain.StatusConsulta.*;
import static org.assertj.core.api.Assertions.assertThat;

class StatusConsultaTest {

    @Test
    void permiteSomenteAsTransicoesDoFluxo() {
        List<String> permitidas = Arrays.stream(StatusConsulta.values())
                .flatMap(de -> Arrays.stream(StatusConsulta.values())
                        .filter(de::podeMudarPara)
                        .map(para -> de + ">" + para))
                .toList();

        assertThat(permitidas).containsExactlyInAnyOrder(
                AGENDADA + ">" + CONFIRMADA, AGENDADA + ">" + CANCELADA,
                CONFIRMADA + ">" + EM_ATENDIMENTO, CONFIRMADA + ">" + CANCELADA,
                EM_ATENDIMENTO + ">" + FINALIZADA);
    }
}
