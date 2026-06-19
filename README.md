# Agendamento

API REST para gerenciamento de escalas e agendamentos, desenvolvida com Spring Boot.

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.7-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.5.1-02303A?logo=gradle&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)

---

## Sobre

Sistema de agendamento voltado para profissionais que organizam sua agenda por escalas. Cada escala representa um horário disponivel que pode ser marcado por um cliente, confirmado, desmarcado ou editado. A API garante que nao haja conflitos de horario e que as regras de negocio sejam aplicadas de forma consistente.

O projeto adota um modelo de dominio rico: as entidades (`Agendamento`, `Cliente`, `Horario`) encapsulam suas proprias regras em vez de delegar toda a logica para services anemicos. Isso torna o codigo mais expressivo, testavel e proximo do negocio real.

## Tecnologias

| Categoria | Tecnologia |
|-----------|------------|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.0.7 |
| ORM | Spring Data JPA (Hibernate) |
| Banco de dados | PostgreSQL (producao) / H2 (testes) |
| Validacao | Jakarta Bean Validation |
| Documentacao | Springdoc OpenAPI (Swagger) |
| Build | Gradle 9.5.1 |
| Testes unitarios | JUnit 5, AssertJ |
| Testes de integracao | Data JPA Test, REST Assured |
| Boilerplate | Lombok |

## Endpoints

Todas as rotas estao sob o prefixo `/agendamentos`.

| Metodo | Path | Descricao | Body |
|--------|------|-----------|------|
| `POST` | `/agendamentos` | Criar uma escala | `{ inicio, fim }` |
| `GET` | `/agendamentos?ano=&mes=` | Listar escalas do mes | -- |
| `POST` | `/agendamentos/{id}/marcar` | Atribuir um cliente | `{ nome, email }` |
| `POST` | `/agendamentos/{id}/confirmar` | Confirmar agendamento | -- |
| `POST` | `/agendamentos/{id}/desmarcar` | Remover cliente e confirmacao | -- |
| `POST` | `/agendamentos/{id}/editar` | Alterar horario da escala | `{ inicio, fim }` |
| `DELETE` | `/agendamentos/{id}` | Excluir uma escala | -- |

Com a aplicacao em execucao, a interface interativa do Swagger fica disponivel em `/swagger-ui.html`.

## Regras de negocio

- O horario de inicio nao pode ser posterior ao de termino.
- Inicio e termino precisam estar no mesmo dia.
- Nao e possivel criar ou editar uma escala que conflite com outra ja existente (HTTP 409).
- Uma escala so pode ser confirmada se houver um cliente atribuido a ela.
- Desmarcar uma escala remove o cliente e redefine a confirmacao para `false`.
- Clientes sao salvos junto com a escala (`CascadeType.ALL`, `orphanRemoval = true`).

## Como executar

### Pre-requisitos

- JDK 21
- PostgreSQL (recomendado 15+)
- Gradle (o wrapper ja esta incluso no projeto)

### Configuracao do banco

O arquivo `application.properties` contem apenas o nome da aplicacao. As configuracoes de banco devem ser fornecidas via variaveis de ambiente:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/agendamento
spring.datasource.username=postgres
spring.datasource.password=sua_senha
spring.jpa.hibernate.ddl-auto=update
```

### Comandos

```bash
# Build do projeto
gradlew build

# Executar em desenvolvimento
gradlew bootRun

# Rodar testes
gradlew test

# Executar o JAR gerado
java -jar build/libs/agendamento-0.0.1-SNAPSHOT.jar
```

## Testes

O projeto possui tres camadas de teste, totalizando cobertura dos pontos criticos da aplicacao:

- **Testes unitarios** das entidades (`AgendamentoTests`, `ClienteTests`, `HorarioTests`) -- validam regras de dominio encapsuladas nas entidades.
- **Testes de integracao do repositorio** (`AgendamentoRepositoryTest`) -- verificam as queries customizadas contra um banco H2 em memoria com `@DataJpaTest`.
- **Testes de integracao REST** (`AgendamentoControllerTest`) -- sobem a aplicacao em uma porta aleatoria e testam todos os endpoints via REST Assured.

Frameworks utilizados: JUnit Jupiter 5, AssertJ, REST Assured 6.0.0.

## Estrutura do projeto

```
src/
  main/java/io/github/carloscardoso05/agendamento/
    controller/       -- Endpoints REST e tratamento global de excecoes
    dto/              -- Objetos de transferencia (requests e responses)
    entity/           -- Entidades JPA com logica de dominio
    exception/        -- Excecoes customizadas
    repository/       -- Interfaces JPA com queries customizadas
    service/          -- Camada de servico (orquestracao)
  test/java/io/github/carloscardoso05/agendamento/
    controller/       -- Testes REST com REST Assured
    entity/           -- Testes unitarios das entidades
    repository/       -- Testes de integracao JPA
```

## Melhorias planejadas

- Envio de email de confirmacao ao cliente (dependencia `spring-boot-starter-mail` ja configurada).
- Containerizacao com Docker e Docker Compose.
- Pipeline de CI/CD.
- Perfis de configuracao (`application-dev.yml`, `application-prod.yml`).
