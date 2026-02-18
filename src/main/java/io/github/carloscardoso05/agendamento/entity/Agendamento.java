package io.github.carloscardoso05.agendamento.entity;

import static java.util.Objects.requireNonNull;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import io.github.carloscardoso05.agendamento.exception.ConfirmacaoSemClienteException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "escalas")
@Getter
@NullMarked
public class Agendamento {
    @Id
    @GeneratedValue
    private Long id;

    @Embedded
    @AttributeOverride(name = "inicio", column = @Column(nullable = false))
    @AttributeOverride(name = "fim", column = @Column(nullable = false))
    private Horario horario;

    @Nullable
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private Cliente cliente;

    @Column(nullable = false)
    private boolean confirmado;

    protected Agendamento() {
    }

    public Agendamento(Horario horario) {
        setHorario(horario);
    }

    public void setHorario(Horario horario) {
        requireNonNull(horario);
        this.horario = horario;
    }

    public void marcar(Cliente cliente) {
        requireNonNull(cliente);
        this.cliente = cliente;
    }

    public void confirmar() {
        if (this.cliente == null) {
            throw new ConfirmacaoSemClienteException();
        }
        this.confirmado = true;
    }

    public void desmarcar() {
        this.confirmado = false;
        this.cliente = null;
    }
}
