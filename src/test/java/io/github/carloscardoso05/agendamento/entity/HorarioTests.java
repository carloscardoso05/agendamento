package io.github.carloscardoso05.agendamento.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class HorarioTests {

        record ConflitaComTestCase(boolean conflita, Horario horario1, Horario horario2) {
                static ConflitaComTestCase of(boolean conflita, String faixa1, String faixa2) {
                        return new ConflitaComTestCase(conflita, parse(faixa1), parse(faixa2));
                }

                private static Horario parse(String faixa) {
                        var partes = faixa.split("-");
                        var hoje = LocalDate.now();
                        return new Horario(
                                        hoje.atTime(LocalTime.parse(partes[0])),
                                        hoje.atTime(LocalTime.parse(partes[1])));
                }
        }

        static Stream<ConflitaComTestCase> conflitaComTestCases() {
                return Stream.of(
                                ConflitaComTestCase.of(false, "18:00-19:00", "19:00-20:00"),
                                ConflitaComTestCase.of(false, "10:00-11:00", "09:00-09:30"),
                                ConflitaComTestCase.of(true, "10:00-11:00", "09:00-10:20"),
                                ConflitaComTestCase.of(true, "10:00-11:00", "09:00-12:00"));
        }

        @ParameterizedTest
        @MethodSource("conflitaComTestCases")
        void testConflitaCom(ConflitaComTestCase testCase) {
                assertThat(testCase.horario1.conflitaCom(testCase.horario2)).isEqualTo(testCase.conflita);
        }
}
