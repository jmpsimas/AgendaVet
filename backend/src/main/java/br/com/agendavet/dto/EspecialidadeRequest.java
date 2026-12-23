package br.com.agendavet.dto;

import jakarta.validation.constraints.*;

public record EspecialidadeRequest(@NotBlank(message = "Informe o nome.") @Size(max = 80) String nome) {
}
