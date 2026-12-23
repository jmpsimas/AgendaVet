package br.com.agendavet.dto;

import jakarta.validation.constraints.*;

public record TutorRequest(
        @NotBlank(message = "Informe o nome.") @Size(max = 120) String nome,
        @NotBlank(message = "Informe o e-mail.") @Email(message = "E-mail inválido.") @Size(max = 160) String email,
        @NotBlank(message = "Informe o telefone.") @Size(max = 20) String telefone) {
}
