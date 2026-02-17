package io.github.carloscardoso05.agendamento.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public record EditarAgendamentoRequest(
        @NotNull LocalDateTime inicio,
        @NotNull LocalDateTime fim) {
}
