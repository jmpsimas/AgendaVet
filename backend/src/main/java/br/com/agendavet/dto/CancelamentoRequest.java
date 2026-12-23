package br.com.agendavet.dto;

import jakarta.validation.constraints.*;

public record CancelamentoRequest(
        @NotBlank(message = "Informe o motivo do cancelamento.") @Size(max = 255) String motivo) {
}
