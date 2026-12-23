package br.com.agendavet.controller;

import br.com.agendavet.dto.EspecialidadeRequest;
import br.com.agendavet.dto.EspecialidadeResponse;
import br.com.agendavet.service.VeterinarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/especialidades")
@Tag(name = "Especialidades")
public class EspecialidadeController {

    private final VeterinarioService service;

    public EspecialidadeController(VeterinarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<EspecialidadeResponse> listar() {
        return service.listarEspecialidades();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EspecialidadeResponse cadastrar(@Valid @RequestBody EspecialidadeRequest dados) {
        return service.cadastrarEspecialidade(dados);
    }
}
