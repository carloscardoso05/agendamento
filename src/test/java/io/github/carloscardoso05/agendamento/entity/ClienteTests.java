package io.github.carloscardoso05.agendamento.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

class ClienteTests {

    @Test
    void testConstrutorValido() {
        var cliente = new Cliente("João", "joao@email.com");

        assertThat(cliente.getNome()).isEqualTo("João");
        assertThat(cliente.getEmail()).isEqualTo("joao@email.com");
        assertThat(cliente.getId()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testNomeInvalidoLancaExcecao(String nome) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Cliente(nome, "joao@email.com"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testEmailInvalidoLancaExcecao(String email) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Cliente("João", email));
    }
}
