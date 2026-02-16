package io.github.carloscardoso05.agendamento.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.carloscardoso05.agendamento.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
