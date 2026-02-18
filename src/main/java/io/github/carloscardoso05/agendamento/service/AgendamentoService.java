package io.github.carloscardoso05.agendamento.service;

import java.time.Month;
import java.util.List;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import io.github.carloscardoso05.agendamento.dto.AgendamentoDTO;
import io.github.carloscardoso05.agendamento.dto.CriarAgendamentoRequest;
import io.github.carloscardoso05.agendamento.dto.EditarAgendamentoRequest;
import io.github.carloscardoso05.agendamento.dto.MarcarAgendamentoRequest;
import io.github.carloscardoso05.agendamento.entity.Agendamento;
import io.github.carloscardoso05.agendamento.entity.Cliente;
import io.github.carloscardoso05.agendamento.entity.Horario;
import io.github.carloscardoso05.agendamento.exception.AgendamentoNaoEncontradoException;
import io.github.carloscardoso05.agendamento.exception.ConflitoHorarioException;
import io.github.carloscardoso05.agendamento.repository.AgendamentoRepository;
import lombok.RequiredArgsConstructor;

@Service
@NullMarked
@RequiredArgsConstructor
public class AgendamentoService {
    private final AgendamentoRepository repository;

    private Agendamento getById(Long agendamentoId) {
        return repository.findById(agendamentoId)
                .orElseThrow(() -> new AgendamentoNaoEncontradoException(agendamentoId));
    }

    private void verificarConflito(Horario horario, @Nullable Agendamento ignorar) {
        var conflito = ignorar != null
                ? repository.existsConflitoExcluindo(ignorar, horario)
                : repository.existsConflito(horario);
        if (conflito) {
            throw new ConflitoHorarioException();
        }
    }

    public AgendamentoDTO criar(CriarAgendamentoRequest request) {
        var horario = new Horario(request.inicio(), request.fim());
        verificarConflito(horario, null);
        var agendamento = new Agendamento(horario);
        return AgendamentoDTO.of(repository.save(agendamento));
    }

    public AgendamentoDTO marcar(Long agendamentoId, MarcarAgendamentoRequest request) {
        var agendamento = getById(agendamentoId);
        agendamento.marcar(new Cliente(request.nome(), request.email()));
        return AgendamentoDTO.of(repository.save(agendamento));
    }

    public AgendamentoDTO confirmar(Long agendamentoId) {
        var agendamento = getById(agendamentoId);
        agendamento.confirmar();
        return AgendamentoDTO.of(repository.save(agendamento));
    }

    public AgendamentoDTO desmarcar(Long agendamentoId) {
        var agendamento = getById(agendamentoId);
        agendamento.desmarcar();
        return AgendamentoDTO.of(repository.save(agendamento));
    }

    public void apagar(Long agendamentoId) {
        repository.delete(getById(agendamentoId));
    }

    public AgendamentoDTO editar(Long agendamentoId, EditarAgendamentoRequest request) {
        var agendamento = getById(agendamentoId);
        var novoHorario = new Horario(request.inicio(), request.fim());
        verificarConflito(novoHorario, agendamento);
        agendamento.setHorario(novoHorario);
        return AgendamentoDTO.of(repository.save(agendamento));
    }

    public List<AgendamentoDTO> listar(int ano, Month mes) {
        return repository.findAllByAnoAndMes(ano, mes).stream()
                .map(AgendamentoDTO::of)
                .toList();
    }
}
