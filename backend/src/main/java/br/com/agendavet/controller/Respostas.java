package br.com.agendavet.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

final class Respostas {

    private Respostas() {
    }

    static <T> ResponseEntity<T> criado(Long id, T corpo) {
        var local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(id);
        return ResponseEntity.created(local).body(corpo);
    }
}
