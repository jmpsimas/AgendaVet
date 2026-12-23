package br.com.agendavet.dto;

import br.com.agendavet.domain.Veterinario;

import java.util.Comparator;
import java.util.List;

public record VeterinarioResponse(Long id, String nome, String crmv, List<EspecialidadeResponse> especialidades) {

    public static VeterinarioResponse de(Veterinario veterinario) {
        return new VeterinarioResponse(veterinario.getId(), veterinario.getNome(), veterinario.getCrmv(),
                veterinario.getEspecialidades().stream()
                        .map(EspecialidadeResponse::de)
                        .sorted(Comparator.comparing(EspecialidadeResponse::nome))
                        .toList());
    }
}
