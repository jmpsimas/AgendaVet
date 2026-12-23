package br.com.agendavet.dto;

import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;

public record ReagendamentoRequest(
        @NotNull(message = "Informe a nova data e hora.") OffsetDateTime inicio,
        @Min(value = 10, message = "A duração mínima é de 10 minutos.")
        @Max(value = 240, message = "A duração máxima é de 240 minutos.") Integer duracaoMinutos) {
}
