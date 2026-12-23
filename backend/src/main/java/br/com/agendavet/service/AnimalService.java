package br.com.agendavet.service;

import br.com.agendavet.domain.Animal;
import br.com.agendavet.domain.Tutor;
import br.com.agendavet.dto.AnimalRequest;
import br.com.agendavet.dto.AnimalResponse;
import br.com.agendavet.exception.RecursoNaoEncontradoException;
import br.com.agendavet.repository.AnimalRepository;
import br.com.agendavet.repository.TutorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AnimalService {

    private final AnimalRepository animais;
    private final TutorRepository tutores;

    public AnimalService(AnimalRepository animais, TutorRepository tutores) {
        this.animais = animais;
        this.tutores = tutores;
    }

    public Page<AnimalResponse> buscar(String nome, Long tutorId, Pageable pagina) {
        String trecho = nome == null ? "" : nome.strip();
        Page<Animal> encontrados = tutorId == null
                ? animais.findByNomeContainingIgnoreCase(trecho, pagina)
                : animais.findByTutorIdAndNomeContainingIgnoreCase(tutorId, trecho, pagina);
        return encontrados.map(AnimalResponse::de);
    }

    public AnimalResponse obter(Long id) {
        return AnimalResponse.de(exigir(id));
    }

    @Transactional
    public AnimalResponse cadastrar(AnimalRequest dados) {
        Animal animal = new Animal(exigirTutor(dados.tutorId()), dados.nome(), dados.especie(), dados.raca(),
                dados.dataNascimento());
        return AnimalResponse.de(animais.save(animal));
    }

    @Transactional
    public AnimalResponse atualizar(Long id, AnimalRequest dados) {
        Animal animal = exigir(id);
        animal.atualizar(exigirTutor(dados.tutorId()), dados.nome(), dados.especie(), dados.raca(),
                dados.dataNascimento());
        return AnimalResponse.de(animal);
    }

    private Animal exigir(Long id) {
        return animais.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Animal não encontrado."));
    }

    private Tutor exigirTutor(Long id) {
        return tutores.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tutor não encontrado."));
    }
}
