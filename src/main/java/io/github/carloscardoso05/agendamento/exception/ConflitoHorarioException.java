package io.github.carloscardoso05.agendamento.exception;

public class ConflitoHorarioException extends RuntimeException {
    public ConflitoHorarioException() {
        super("Horário conflita com outro agendamento");
    }
}
