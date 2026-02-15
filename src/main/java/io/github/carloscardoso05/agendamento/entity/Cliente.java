package io.github.carloscardoso05.agendamento.entity;

import org.jspecify.annotations.NullMarked;
import org.springframework.util.Assert;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "clientes")
@NullMarked
@Getter
public class Cliente {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false, updatable = false)
    private String nome;

    @Column(nullable = false, updatable = false)
    private String email;

    protected Cliente() {
    }

    public Cliente(String nome, String email) {
        Assert.hasText(nome, "Nome não pode ser vazio");
        Assert.hasText(email, "Nome não pode ser vazio");
        this.nome = nome;
        this.email = email;
    }
}
