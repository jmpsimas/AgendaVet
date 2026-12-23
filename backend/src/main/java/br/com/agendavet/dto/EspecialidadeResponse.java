package br.com.agendavet.dto;

import br.com.agendavet.domain.Especialidade;

public record EspecialidadeResponse(Long id, String nome) {

    public static EspecialidadeResponse de(Especialidade especialidade) {
        return new EspecialidadeResponse(especialidade.getId(), especialidade.getNome());
    }
}
