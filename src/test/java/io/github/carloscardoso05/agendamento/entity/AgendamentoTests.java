package io.github.carloscardoso05.agendamento.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatRuntimeException;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class AgendamentoTests {

    private Horario criarHorario(String inicio, String fim) {
        var hoje = LocalDate.now();
        return new Horario(
                hoje.atTime(LocalTime.parse(inicio)),
                hoje.atTime(LocalTime.parse(fim)));
    }

    @Test
    void testConstrutorValido() {
        var horario = criarHorario("18:00", "19:00");
        var agendamento = new Agendamento(horario);

        assertThat(agendamento.getHorario()).isEqualTo(horario);
        assertThat(agendamento.getCliente()).isNull();
        assertThat(agendamento.isConfirmado()).isFalse();
        assertThat(agendamento.getId()).isNull();
    }

    @Test
    void testConstrutorComHorarioNuloLancaExcecao() {
        assertThatNullPointerException()
                .isThrownBy(() -> new Agendamento(null));
    }

    @Test
    void testSetHorarioValido() {
        var horario1 = criarHorario("18:00", "19:00");
        var horario2 = criarHorario("20:00", "21:00");
        var agendamento = new Agendamento(horario1);
        agendamento.setHorario(horario2);

        assertThat(agendamento.getHorario()).isEqualTo(horario2);
    }

    @Test
    void testSetHorarioNuloLancaExcecao() {
        var agendamento = new Agendamento(criarHorario("18:00", "19:00"));

        assertThatNullPointerException()
                .isThrownBy(() -> agendamento.setHorario(null));
    }

    @Test
    void testMarcar() {
        var agendamento = new Agendamento(criarHorario("18:00", "19:00"));
        var cliente = new Cliente("João", "joao@email.com");
        agendamento.marcar(cliente);

        assertThat(agendamento.getCliente()).isEqualTo(cliente);
    }

    @Test
    void testMarcarComClienteNuloLancaExcecao() {
        var agendamento = new Agendamento(criarHorario("18:00", "19:00"));

        assertThatNullPointerException()
                .isThrownBy(() -> agendamento.marcar(null));
    }

    @Test
    void testConfirmar() {
        var agendamento = new Agendamento(criarHorario("18:00", "19:00"));
        agendamento.marcar(new Cliente("João", "joao@email.com"));
        agendamento.confirmar();

        assertThat(agendamento.isConfirmado()).isTrue();
    }

    @Test
    void testConfirmarSemClienteLancaExcecao() {
        var agendamento = new Agendamento(criarHorario("18:00", "19:00"));

        assertThatRuntimeException().isThrownBy(agendamento::confirmar);
    }

    @Test
    void testDesmarcarSemCliente() {
        var agendamento = new Agendamento(criarHorario("18:00", "19:00"));
        agendamento.desmarcar();

        assertThat(agendamento.isConfirmado()).isFalse();
        assertThat(agendamento.getCliente()).isNull();
    }

    @Test
    void testDesmarcarComCliente() {
        var agendamento = new Agendamento(criarHorario("18:00", "19:00"));
        var cliente = new Cliente("João", "joao@email.com");
        agendamento.marcar(cliente);
        agendamento.confirmar();
        agendamento.desmarcar();

        assertThat(agendamento.isConfirmado()).isFalse();
        assertThat(agendamento.getCliente()).isNull();
    }

    @Test
    void testDesmarcarComClienteNaoConfirmado() {
        var agendamento = new Agendamento(criarHorario("18:00", "19:00"));
        var cliente = new Cliente("João", "joao@email.com");
        agendamento.marcar(cliente);
        agendamento.desmarcar();

        assertThat(agendamento.isConfirmado()).isFalse();
        assertThat(agendamento.getCliente()).isNull();
    }
}
