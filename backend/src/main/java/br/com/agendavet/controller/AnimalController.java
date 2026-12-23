package br.com.agendavet.controller;

import br.com.agendavet.dto.AnimalRequest;
import br.com.agendavet.dto.AnimalResponse;
import br.com.agendavet.service.AnimalService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/animais")
@Tag(name = "Animais")
public class AnimalController {

    private final AnimalService service;

    public AnimalController(AnimalService service) {
        this.service = service;
    }

    @GetMapping
    public Page<AnimalResponse> buscar(@RequestParam(required = false) String nome,
                                       @RequestParam(required = false) Long tutorId,
                                       @ParameterObject @PageableDefault(sort = "nome") Pageable pagina) {
        return service.buscar(nome, tutorId, pagina);
    }

    @GetMapping("/{id}")
    public AnimalResponse obter(@PathVariable Long id) {
        return service.obter(id);
    }

    @PostMapping
    public ResponseEntity<AnimalResponse> cadastrar(@Valid @RequestBody AnimalRequest dados) {
        AnimalResponse animal = service.cadastrar(dados);
        return Respostas.criado(animal.id(), animal);
    }

    @PutMapping("/{id}")
    public AnimalResponse atualizar(@PathVariable Long id, @Valid @RequestBody AnimalRequest dados) {
        return service.atualizar(id, dados);
    }
}
