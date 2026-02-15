package io.github.carloscardoso05.agendamento.entity;

import static java.util.Objects.requireNonNull;

import java.time.LocalDateTime;

import jakarta.persistence.Embeddable;

@Embeddable
public record Horario(
        LocalDateTime inicio,
        LocalDateTime fim) {
    public Horario {
        requireNonNull(inicio);
        requireNonNull(fim);

        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Inicio do horário não pode ser depois do fim");
        }

        if (!inicio.toLocalDate().equals(fim.toLocalDate())) {
            throw new IllegalArgumentException("Inicio e fim do horário devem ser no mesmo dia");
        }
    }

    public boolean conflitaCom(Horario horario) {
        var primeiro = this;
        var segundo = horario;
        if (segundo.inicio.isBefore(primeiro.inicio)) {
            final var temp = primeiro;
            primeiro = segundo;
            segundo = temp;
        }
        return primeiro.fim.isAfter(segundo.inicio);
    }
}
