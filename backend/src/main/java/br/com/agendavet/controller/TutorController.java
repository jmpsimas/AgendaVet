package br.com.agendavet.controller;

import br.com.agendavet.dto.TutorRequest;
import br.com.agendavet.dto.TutorResponse;
import br.com.agendavet.service.TutorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tutores")
@Tag(name = "Tutores")
public class TutorController {

    private final TutorService service;

    public TutorController(TutorService service) {
        this.service = service;
    }

    @GetMapping
    public Page<TutorResponse> buscar(@RequestParam(required = false) String nome,
                                      @ParameterObject @PageableDefault(sort = "nome") Pageable pagina) {
        return service.buscar(nome, pagina);
    }

    @GetMapping("/{id}")
    public TutorResponse obter(@PathVariable Long id) {
        return service.obter(id);
    }

    @PostMapping
    public ResponseEntity<TutorResponse> cadastrar(@Valid @RequestBody TutorRequest dados) {
        TutorResponse tutor = service.cadastrar(dados);
        return Respostas.criado(tutor.id(), tutor);
    }

    @PutMapping("/{id}")
    public TutorResponse atualizar(@PathVariable Long id, @Valid @RequestBody TutorRequest dados) {
        return service.atualizar(id, dados);
    }
}
