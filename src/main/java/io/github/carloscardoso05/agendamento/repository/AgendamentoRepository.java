package io.github.carloscardoso05.agendamento.repository;

import java.time.Month;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import io.github.carloscardoso05.agendamento.entity.Agendamento;
import io.github.carloscardoso05.agendamento.entity.Horario;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    @Query("SELECT a FROM Agendamento a WHERE year(a.horario.inicio) = :ano AND month(a.horario.inicio) = :#{#mes.value}")
    List<Agendamento> findAllByAnoAndMes(int ano, Month mes);

    @Query("SELECT COUNT(a) > 0 FROM Agendamento a WHERE a.horario.inicio < :#{#horario.fim} AND a.horario.fim > :#{#horario.inicio}")
    boolean existsConflito(Horario horario);

    @Query("SELECT COUNT(a) > 0 FROM Agendamento a WHERE a.id <> :#{#agendamento.id} AND a.horario.inicio < :#{#novoHorario.fim} AND a.horario.fim > :#{#novoHorario.inicio}")
    boolean existsConflitoExcluindo(Agendamento agendamento, Horario novoHorario);
}
