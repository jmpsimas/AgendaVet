package br.com.agendavet.controller;

import br.com.agendavet.dto.VeterinarioRequest;
import br.com.agendavet.dto.VeterinarioResponse;
import br.com.agendavet.service.VeterinarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/veterinarios")
@Tag(name = "Veterinários")
public class VeterinarioController {

    private final VeterinarioService service;

    public VeterinarioController(VeterinarioService service) {
        this.service = service;
    }

    @GetMapping
    public Page<VeterinarioResponse> buscar(@RequestParam(required = false) String nome,
                                            @RequestParam(required = false) Long especialidadeId,
                                            @ParameterObject @PageableDefault(sort = "nome") Pageable pagina) {
        return service.buscar(nome, especialidadeId, pagina);
    }

    @GetMapping("/{id}")
    public VeterinarioResponse obter(@PathVariable Long id) {
        return service.obter(id);
    }

    @PostMapping
    public ResponseEntity<VeterinarioResponse> cadastrar(@Valid @RequestBody VeterinarioRequest dados) {
        VeterinarioResponse veterinario = service.cadastrar(dados);
        return Respostas.criado(veterinario.id(), veterinario);
    }

    @PutMapping("/{id}")
    public VeterinarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody VeterinarioRequest dados) {
        return service.atualizar(id, dados);
    }
}
