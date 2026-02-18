package io.github.carloscardoso05.agendamento.exception;

public class AgendamentoNaoEncontradoException extends RuntimeException {
    public AgendamentoNaoEncontradoException(Long id) {
        super("Agendamento com id " + id + " não encontrado");
    }
}
