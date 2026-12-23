package br.com.agendavet.dto;

import br.com.agendavet.domain.StatusConsulta;

import java.time.LocalDate;

/** Todos os campos são opcionais; as datas são inclusivas, no fuso da clínica. */
public record FiltroConsulta(LocalDate de, LocalDate ate, StatusConsulta status, Long veterinarioId,
                             Long animalId, Long tutorId) {
}
