package io.github.carloscardoso05.agendamento.dto;

import java.time.LocalDateTime;

import org.jspecify.annotations.Nullable;

import io.github.carloscardoso05.agendamento.entity.Agendamento;
import jakarta.validation.constraints.NotNull;

public record AgendamentoDTO(
        @NotNull LocalDateTime inicio,
        @NotNull LocalDateTime fim,
        @Nullable String cliente) {

    public static AgendamentoDTO of(Agendamento agendamento) {
        var horario = agendamento.getHorario();
        var cliente = agendamento.getCliente();
        return new AgendamentoDTO(
                horario.inicio(),
                horario.fim(),
                cliente != null ? cliente.getNome() : null);
    }
}
