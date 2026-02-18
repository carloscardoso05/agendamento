package io.github.carloscardoso05.agendamento.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import io.github.carloscardoso05.agendamento.dto.ErrorResponse;
import io.github.carloscardoso05.agendamento.exception.AgendamentoNaoEncontradoException;
import io.github.carloscardoso05.agendamento.exception.ConfirmacaoSemClienteException;
import io.github.carloscardoso05.agendamento.exception.ConflitoHorarioException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static String extractPath(WebRequest request) {
        var description = request.getDescription(false);
        return description.replace("uri=", "");
    }

    @ExceptionHandler(AgendamentoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(AgendamentoNaoEncontradoException ex, WebRequest request) {
        return new ErrorResponse(LocalDateTime.now(), 404, "Not Found", ex.getMessage(), extractPath(request), null);
    }

    @ExceptionHandler(ConflitoHorarioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleConflict(ConflitoHorarioException ex, WebRequest request) {
        return new ErrorResponse(LocalDateTime.now(), 409, "Conflict", ex.getMessage(), extractPath(request), null);
    }

    @ExceptionHandler(ConfirmacaoSemClienteException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleConfirmacaoSemCliente(ConfirmacaoSemClienteException ex, WebRequest request) {
        return new ErrorResponse(LocalDateTime.now(), 400, "Bad Request", ex.getMessage(), extractPath(request), null);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        return new ErrorResponse(LocalDateTime.now(), 400, "Bad Request", ex.getMessage(), extractPath(request), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
        var details = ex.getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .toList();
        return new ErrorResponse(LocalDateTime.now(), 400, "Bad Request", "Dados inválidos", extractPath(request), details);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGeneral(Exception ex, WebRequest request) {
        return new ErrorResponse(LocalDateTime.now(), 500, "Internal Server Error", ex.getMessage(), extractPath(request), null);
    }
}
