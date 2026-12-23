package br.com.agendavet.controller;

import br.com.agendavet.dto.*;
import br.com.agendavet.service.ConsultaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consultas")
@Tag(name = "Consultas")
public class ConsultaController {

    private final ConsultaService service;

    public ConsultaController(ConsultaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Pesquisa a agenda; status=FINALIZADA com animalId traz o histórico")
    public Page<ConsultaResponse> buscar(@ParameterObject FiltroConsulta filtro,
                                         @ParameterObject @PageableDefault(sort = "inicio") Pageable pagina) {
        return service.buscar(filtro, pagina);
    }

    @GetMapping("/{id}")
    public ConsultaResponse obter(@PathVariable Long id) {
        return service.obter(id);
    }

    @PostMapping
    @Operation(summary = "Agenda uma consulta")
    public ResponseEntity<ConsultaResponse> agendar(@Valid @RequestBody AgendamentoRequest dados) {
        ConsultaResponse consulta = service.agendar(dados);
        return Respostas.criado(consulta.id(), consulta);
    }

    @PostMapping("/{id}/reagendamento")
    public ConsultaResponse reagendar(@PathVariable Long id, @Valid @RequestBody ReagendamentoRequest dados) {
        return service.reagendar(id, dados);
    }

    @PostMapping("/{id}/confirmacao")
    public ConsultaResponse confirmar(@PathVariable Long id) {
        return service.confirmar(id);
    }

    @PostMapping("/{id}/inicio")
    public ConsultaResponse iniciar(@PathVariable Long id) {
        return service.iniciarAtendimento(id);
    }

    @PostMapping("/{id}/finalizacao")
    public ConsultaResponse finalizar(@PathVariable Long id, @Valid @RequestBody FinalizacaoRequest dados) {
        return service.finalizar(id, dados);
    }

    @PostMapping("/{id}/cancelamento")
    public ConsultaResponse cancelar(@PathVariable Long id, @Valid @RequestBody CancelamentoRequest dados) {
        return service.cancelar(id, dados);
    }
}
