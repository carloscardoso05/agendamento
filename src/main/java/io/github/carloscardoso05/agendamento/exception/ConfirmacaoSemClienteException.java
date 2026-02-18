package io.github.carloscardoso05.agendamento.exception;

public class ConfirmacaoSemClienteException extends RuntimeException {
    public ConfirmacaoSemClienteException() {
        super("Não pode confirmar um horário sem cliente");
    }
}
