package io.github.carloscardoso05.agendamento.controller;

import java.time.Month;
import java.util.List;

import org.jspecify.annotations.NullMarked;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.carloscardoso05.agendamento.dto.AgendamentoDTO;
import io.github.carloscardoso05.agendamento.dto.CriarAgendamentoRequest;
import io.github.carloscardoso05.agendamento.dto.EditarAgendamentoRequest;
import io.github.carloscardoso05.agendamento.dto.MarcarAgendamentoRequest;
import io.github.carloscardoso05.agendamento.service.AgendamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/agendamentos")
@NullMarked
@RequiredArgsConstructor
public class AgendamentoController {
    private final AgendamentoService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoDTO criar(@Valid @RequestBody CriarAgendamentoRequest request) {
        return service.criar(request);
    }

    @GetMapping
    public List<AgendamentoDTO> listar(@RequestParam int ano, @RequestParam int mes) {
        return service.listar(ano, Month.of(mes));
    }

    @PostMapping("/{id}/marcar")
    public AgendamentoDTO marcar(@PathVariable Long id, @Valid @RequestBody MarcarAgendamentoRequest request) {
        return service.marcar(id, request);
    }

    @PostMapping("/{id}/confirmar")
    public AgendamentoDTO confirmar(@PathVariable Long id) {
        return service.confirmar(id);
    }

    @PostMapping("/{id}/desmarcar")
    public AgendamentoDTO desmarcar(@PathVariable Long id) {
        return service.desmarcar(id);
    }

    @PostMapping("/{id}/editar")
    public AgendamentoDTO editar(@PathVariable Long id, @Valid @RequestBody EditarAgendamentoRequest request) {
        return service.editar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@PathVariable Long id) {
        service.apagar(id);
    }
}
