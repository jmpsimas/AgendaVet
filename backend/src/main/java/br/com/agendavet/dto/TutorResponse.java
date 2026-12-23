package br.com.agendavet.dto;

import br.com.agendavet.domain.Tutor;

public record TutorResponse(Long id, String nome, String email, String telefone) {

    public static TutorResponse de(Tutor tutor) {
        return new TutorResponse(tutor.getId(), tutor.getNome(), tutor.getEmail(), tutor.getTelefone());
    }
}
