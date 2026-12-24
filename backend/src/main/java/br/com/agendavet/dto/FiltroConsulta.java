package br.com.agendavet.dto;

import br.com.agendavet.domain.StatusConsulta;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import java.time.LocalDate;

/** Todos os campos são opcionais; as datas são inclusivas, no fuso da clínica. */
public record FiltroConsulta(@DateTimeFormat(iso = ISO.DATE) LocalDate de,
                             @DateTimeFormat(iso = ISO.DATE) LocalDate ate, StatusConsulta status, Long veterinarioId,
                             Long animalId, Long tutorId, Boolean pendentes) {
}
