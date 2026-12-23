package br.com.agendavet.dto;

import jakarta.validation.constraints.*;

public record FinalizacaoRequest(
        @NotBlank(message = "Registre as anotações do atendimento.") @Size(max = 2000) String anotacoes) {
}
