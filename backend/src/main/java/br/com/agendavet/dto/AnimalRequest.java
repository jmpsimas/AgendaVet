package br.com.agendavet.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record AnimalRequest(
        @NotNull(message = "Informe o tutor.") Long tutorId,
        @NotBlank(message = "Informe o nome.") @Size(max = 80) String nome,
        @NotBlank(message = "Informe a espécie.") @Size(max = 40) String especie,
        @Size(max = 80) String raca,
        @PastOrPresent(message = "A data de nascimento não pode ser futura.") LocalDate dataNascimento) {
}
