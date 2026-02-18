package io.github.carloscardoso05.agendamento.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import io.github.carloscardoso05.agendamento.entity.Agendamento;
import io.github.carloscardoso05.agendamento.entity.Horario;

@DataJpaTest
class AgendamentoRepositoryTest {

    @Autowired
    private AgendamentoRepository repository;

    private Agendamento agendamento(int ano, Month mes, int dia) {
        var data = LocalDate.of(ano, mes, dia);
        return new Agendamento(new Horario(data.atTime(LocalTime.of(10, 0)), data.atTime(LocalTime.of(11, 0))));
    }

    private Horario horario(String inicio, String fim) {
        var hoje = LocalDate.now();
        return new Horario(hoje.atTime(LocalTime.parse(inicio)), hoje.atTime(LocalTime.parse(fim)));
    }

    @Nested
    class FindAllByAnoAndMes {

        @BeforeEach
        void setUp() {
            repository.save(agendamento(2026, Month.JANUARY, 10));
            repository.save(agendamento(2026, Month.JANUARY, 15));
            repository.save(agendamento(2025, Month.JANUARY, 20));
            repository.save(agendamento(2026, Month.FEBRUARY, 5));
        }

        private boolean noMesEAno(Agendamento a, int ano, Month mes) {
            var inicio = a.getHorario().inicio();
            return inicio.getYear() == ano && inicio.getMonth() == mes;
        }

        @Test
        void testJaneiro2026() {
            var result = repository.findAllByAnoAndMes(2026, Month.JANUARY);

            assertThat(result)
                    .hasSize(2)
                    .allMatch(a -> noMesEAno(a, 2026, Month.JANUARY));
        }

        @Test
        void testJaneiro2025() {
            var result = repository.findAllByAnoAndMes(2025, Month.JANUARY);

            assertThat(result)
                    .hasSize(1)
                    .allMatch(a -> noMesEAno(a, 2025, Month.JANUARY));
        }

        @Test
        void testFevereiro2026() {
            var result = repository.findAllByAnoAndMes(2026, Month.FEBRUARY);

            assertThat(result)
                    .hasSize(1)
                    .allMatch(a -> noMesEAno(a, 2026, Month.FEBRUARY));
        }

        @Test
        void testSemResultados() {
            var result = repository.findAllByAnoAndMes(2026, Month.MARCH);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    class ExistsConflito {

        @Test
        void testSemConflitoAdjacente() {
            repository.save(new Agendamento(horario("10:00", "11:00")));

            assertThat(repository.existsConflito(horario("11:00", "12:00"))).isFalse();
        }

        @Test
        void testConflitoParcial() {
            repository.save(new Agendamento(horario("10:00", "11:00")));

            assertThat(repository.existsConflito(horario("10:30", "11:30"))).isTrue();
        }

        @Test
        void testConflitoContido() {
            repository.save(new Agendamento(horario("10:00", "12:00")));

            assertThat(repository.existsConflito(horario("10:30", "11:00"))).isTrue();
        }

        @Test
        void testSemConflitoNenhumAgendamento() {
            assertThat(repository.existsConflito(horario("10:00", "11:00"))).isFalse();
        }
    }

    @Nested
    class ExistsConflitoExcluindo {

        @Test
        void testEditarSemConflito() {
            var agendamento = repository.save(new Agendamento(horario("10:00", "11:00")));

            assertThat(repository.existsConflitoExcluindo(agendamento, horario("10:00", "11:00"))).isFalse();
        }

        @Test
        void testEditarConflitaComOutro() {
            repository.save(new Agendamento(horario("10:00", "11:00")));
            var agendamento = repository.save(new Agendamento(horario("11:00", "12:00")));

            assertThat(repository.existsConflitoExcluindo(agendamento, horario("10:30", "11:30"))).isTrue();
        }

        @Test
        void testEditarSemConflitoComOutro() {
            repository.save(new Agendamento(horario("10:00", "11:00")));
            var agendamento = repository.save(new Agendamento(horario("14:00", "15:00")));

            assertThat(repository.existsConflitoExcluindo(agendamento, horario("15:00", "16:00"))).isFalse();
        }
    }
}
