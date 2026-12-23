package br.com.agendavet.dto;

import java.time.LocalDate;

public record PainelResponse(LocalDate data, long total, long pendentes, long finalizadas, long canceladas) {
}
