package br.com.agendavet.dto;

import jakarta.validation.constraints.*;

import java.util.Set;

public record VeterinarioRequest(
        @NotBlank(message = "Informe o nome.") @Size(max = 120) String nome,
        @NotBlank(message = "Informe o CRMV.") @Size(max = 20) String crmv,
        @NotEmpty(message = "Informe ao menos uma especialidade.") Set<@NotNull Long> especialidadeIds) {
}
