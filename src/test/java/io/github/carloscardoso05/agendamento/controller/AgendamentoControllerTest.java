package io.github.carloscardoso05.agendamento.controller;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import io.github.carloscardoso05.agendamento.dto.AgendamentoDTO;
import io.github.carloscardoso05.agendamento.dto.ErrorResponse;
import io.github.carloscardoso05.agendamento.entity.Agendamento;
import io.github.carloscardoso05.agendamento.entity.Cliente;
import io.github.carloscardoso05.agendamento.entity.Horario;
import io.github.carloscardoso05.agendamento.repository.AgendamentoRepository;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AgendamentoControllerTest {

    @LocalServerPort
    int port;

    @Autowired
    AgendamentoRepository repository;

    private RequestSpecification spec;

    @BeforeEach
    void setUp() {
        spec = new RequestSpecBuilder()
                .setBaseUri("http://localhost")
                .setPort(port)
                .build();
        repository.deleteAll();
    }

    private Agendamento saveAgendamento(String inicio, String fim) {
        var data = LocalDate.parse(inicio.substring(0, 10));
        var tInicio = LocalTime.parse(inicio.substring(11));
        var tFim = LocalTime.parse(fim.substring(11));
        return repository.save(new Agendamento(new Horario(data.atTime(tInicio), data.atTime(tFim))));
    }

    @Test
    void criarDeveCriarAgendamentoComSucesso() {
        var dto = given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body("""
                        {"inicio": "2026-06-19T10:00:00", "fim": "2026-06-19T11:00:00"}
                        """)
                .when()
                .post("/agendamentos")
                .then()
                .statusCode(201)
                .extract().as(AgendamentoDTO.class);

        assertThat(dto.inicio().toString()).startsWith("2026-06-19T10:00");
        assertThat(dto.fim().toString()).startsWith("2026-06-19T11:00");
        assertThat(dto.cliente()).isNull();
    }

    @Test
    void criarDeveRetornarErroQuandoDadosInvalidos() {
        var error = given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body("""
                        {"inicio": null, "fim": null}
                        """)
                .when()
                .post("/agendamentos")
                .then()
                .statusCode(400)
                .extract().as(ErrorResponse.class);

        assertThat(error.status()).isEqualTo(400);
        assertThat(error.error()).isEqualTo("Bad Request");
        assertThat(error.details()).isNotNull().isNotEmpty();
    }

    @Test
    void criarDeveRetornarConflitoQuandoHorarioSobrepoe() {
        saveAgendamento("2026-06-19T10:00:00", "2026-06-19T11:00:00");

        var error = given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body("""
                        {"inicio": "2026-06-19T10:30:00", "fim": "2026-06-19T11:30:00"}
                        """)
                .when()
                .post("/agendamentos")
                .then()
                .statusCode(409)
                .extract().as(ErrorResponse.class);

        assertThat(error.status()).isEqualTo(409);
        assertThat(error.error()).isEqualTo("Conflict");
        assertThat(error.message()).contains("conflita");
    }

    @Test
    void listarDeveListarAgendamentosPorAnoEMes() {
        saveAgendamento("2026-01-10T10:00:00", "2026-01-10T11:00:00");
        saveAgendamento("2026-01-15T14:00:00", "2026-01-15T15:00:00");
        saveAgendamento("2026-02-05T09:00:00", "2026-02-05T10:00:00");

        var result = given()
                .spec(spec)
                .when()
                .get("/agendamentos?ano=2026&mes=1")
                .then()
                .statusCode(200)
                .extract().as(AgendamentoDTO[].class);

        assertThat(result).hasSize(2);
    }

    @Test
    void marcarDeveMarcarAgendamentoComCliente() {
        var agendamento = saveAgendamento("2026-06-19T10:00:00", "2026-06-19T11:00:00");

        var dto = given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body("""
                        {"nome": "Carlos", "email": "carlos@email.com"}
                        """)
                .when()
                .post("/agendamentos/{id}/marcar", agendamento.getId())
                .then()
                .statusCode(200)
                .extract().as(AgendamentoDTO.class);

        assertThat(dto.cliente()).isEqualTo("Carlos");
    }

    @Test
    void marcarDeveRetornarErroQuandoAgendamentoNaoExiste() {
        var error = given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body("""
                        {"nome": "Carlos", "email": "carlos@email.com"}
                        """)
                .when()
                .post("/agendamentos/{id}/marcar", 999L)
                .then()
                .statusCode(404)
                .extract().as(ErrorResponse.class);

        assertThat(error.status()).isEqualTo(404);
        assertThat(error.error()).isEqualTo("Not Found");
    }

    @Test
    void confirmarDeveConfirmarAgendamentoMarcado() {
        var agendamento = saveAgendamento("2026-06-19T10:00:00", "2026-06-19T11:00:00");
        agendamento.marcar(new Cliente("Carlos", "carlos@email.com"));
        repository.save(agendamento);

        var dto = given()
                .spec(spec)
                .when()
                .post("/agendamentos/{id}/confirmar", agendamento.getId())
                .then()
                .statusCode(200)
                .extract().as(AgendamentoDTO.class);

        assertThat(dto.cliente()).isEqualTo("Carlos");
    }

    @Test
    void confirmarDeveRetornarErroQuandoConfirmarSemCliente() {
        var agendamento = saveAgendamento("2026-06-19T10:00:00", "2026-06-19T11:00:00");

        var error = given()
                .spec(spec)
                .when()
                .post("/agendamentos/{id}/confirmar", agendamento.getId())
                .then()
                .statusCode(400)
                .extract().as(ErrorResponse.class);

        assertThat(error.status()).isEqualTo(400);
        assertThat(error.message()).contains("sem cliente");
    }

    @Test
    void desmarcarDeveDesmarcarAgendamento() {
        var agendamento = saveAgendamento("2026-06-19T10:00:00", "2026-06-19T11:00:00");
        agendamento.marcar(new Cliente("Carlos", "carlos@email.com"));
        repository.save(agendamento);

        var dto = given()
                .spec(spec)
                .when()
                .post("/agendamentos/{id}/desmarcar", agendamento.getId())
                .then()
                .statusCode(200)
                .extract().as(AgendamentoDTO.class);

        assertThat(dto.cliente()).isNull();
    }

    @Test
    void editarDeveEditarHorarioComSucesso() {
        var agendamento = saveAgendamento("2026-06-19T10:00:00", "2026-06-19T11:00:00");

        var dto = given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body("""
                        {"inicio": "2026-06-19T14:00:00", "fim": "2026-06-19T15:00:00"}
                        """)
                .when()
                .post("/agendamentos/{id}/editar", agendamento.getId())
                .then()
                .statusCode(200)
                .extract().as(AgendamentoDTO.class);

        assertThat(dto.inicio().toString()).startsWith("2026-06-19T14:00");
        assertThat(dto.fim().toString()).startsWith("2026-06-19T15:00");
    }

    @Test
    void editarDeveRetornarConflitoAoEditar() {
        saveAgendamento("2026-06-19T10:00:00", "2026-06-19T11:00:00");
        var agendamento = saveAgendamento("2026-06-19T14:00:00", "2026-06-19T15:00:00");

        var error = given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body("""
                        {"inicio": "2026-06-19T10:30:00", "fim": "2026-06-19T11:30:00"}
                        """)
                .when()
                .post("/agendamentos/{id}/editar", agendamento.getId())
                .then()
                .statusCode(409)
                .extract().as(ErrorResponse.class);

        assertThat(error.status()).isEqualTo(409);
        assertThat(error.message()).contains("conflita");
    }

    @Test
    void apagarDeveApagarAgendamentoComSucesso() {
        var agendamento = saveAgendamento("2026-06-19T10:00:00", "2026-06-19T11:00:00");

        given()
                .spec(spec)
                .when()
                .delete("/agendamentos/{id}", agendamento.getId())
                .then()
                .statusCode(204);

        assertThat(repository.findById(agendamento.getId())).isEmpty();
    }

    @Test
    void apagarDeveRetornarErroQuandoApagarInexistente() {
        var error = given()
                .spec(spec)
                .when()
                .delete("/agendamentos/{id}", 999L)
                .then()
                .statusCode(404)
                .extract().as(ErrorResponse.class);

        assertThat(error.status()).isEqualTo(404);
        assertThat(error.error()).isEqualTo("Not Found");
    }
}
