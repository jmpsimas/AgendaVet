package br.com.agendavet.dto;

import br.com.agendavet.domain.Animal;

import java.time.LocalDate;

public record AnimalResponse(Long id, Long tutorId, String tutorNome, String nome, String especie, String raca,
                             LocalDate dataNascimento) {

    public static AnimalResponse de(Animal animal) {
        return new AnimalResponse(animal.getId(), animal.getTutor().getId(), animal.getTutor().getNome(),
                animal.getNome(), animal.getEspecie(), animal.getRaca(), animal.getDataNascimento());
    }
}
