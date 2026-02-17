package io.github.carloscardoso05.agendamento.dto;

import jakarta.validation.constraints.NotBlank;

public record MarcarAgendamentoRequest(
        @NotBlank String nome,
        @NotBlank String email) {
}
