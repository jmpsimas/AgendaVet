package br.com.agendavet.dto;

import br.com.agendavet.domain.Consulta;
import br.com.agendavet.domain.StatusConsulta;

import java.time.Instant;

public record ConsultaResponse(Long id, Long animalId, String animalNome, String tutorNome, Long veterinarioId,
                               String veterinarioNome, Instant inicio, Instant fim, StatusConsulta status,
                               String motivo, String anotacoes, String motivoCancelamento) {

    public static ConsultaResponse de(Consulta c) {
        return new ConsultaResponse(c.getId(), c.getAnimal().getId(), c.getAnimal().getNome(),
                c.getAnimal().getTutor().getNome(), c.getVeterinario().getId(), c.getVeterinario().getNome(),
                c.getInicio(), c.getFim(), c.getStatus(), c.getMotivo(), c.getAnotacoes(),
                c.getMotivoCancelamento());
    }
}
