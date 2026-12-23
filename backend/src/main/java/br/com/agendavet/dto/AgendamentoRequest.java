package br.com.agendavet.dto;

import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;

public record AgendamentoRequest(
        @NotNull(message = "Informe o animal.") Long animalId,
        @NotNull(message = "Informe o veterinário.") Long veterinarioId,
        @NotNull(message = "Informe a data e hora.") OffsetDateTime inicio,
        @Min(value = 10, message = "A duração mínima é de 10 minutos.")
        @Max(value = 240, message = "A duração máxima é de 240 minutos.") Integer duracaoMinutos,
        @NotBlank(message = "Informe o motivo.") @Size(max = 255) String motivo) {
}
