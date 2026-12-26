# Design

## Context

Ver `proposal.md` para motivação e escopo. O repositório encontra-se em estágio de bootstrap: apenas `SistemaoficinaApplication.kt`, `application.properties` (com `spring.jpa.hibernate.ddl-auto=validate` e `open-in-view=false`), `db.changelog-master.yaml` vazio e a base de `@IntegrationTest` com Testcontainers/PostgreSQL 16 existem hoje. Como primeiro CRUD real na `main`, esta implementação estabelece a referência da Onion Architecture definida em `docs/arquitetura/estrutura-onion.md`.

## Goals / Non-Goals

**Goals:**
- Estabelecer a estrutura concreta das 4 camadas da Onion Architecture (`domain`, `application`, `infrastructure`, `web`) com dependências apontando estritamente para dentro.
- Isolar toda a lógica de validação de CPF/CNPJ e invariantes de `Customer` no núcleo de domínio em Kotlin puro, viabilizando cobertura unitária >= 80% sem contexto Spring.
- Criar a fundação reutilizável pelos próximos CRUDs: exceções base de domínio, `GlobalExceptionHandler` (`ProblemDetail`) e `OpenApiConfig`.
- Organizar a entrega em subsets incrementais revisáveis (cada subset já entregue com seus testes).

**Non-Goals:**
- Autenticação/autorização JWT (será implementada em change dedicada de segurança; endpoints nascem acessíveis no MVP local).
- Implementação do agregado `Vehicle`, tabela `vehicles` ou endpoint `GET /api/customers/{id}/vehicles` (ficam na change de CRUD de veículos).
- Fluxo de reativação de cliente desativado ou paginação avançada (podem ser evoluídos posteriormente sem quebrar o modelo).

## Decisions

### 1. Fronteira do agregado de Cadastro: `Customer` separado de `Vehicle`
- **Decisão:** `Customer` é um Aggregate Root simples em `domain/model/Customer.kt` e **não** contém `List<Vehicle>`. O relacionamento `1:N` no banco será expresso na futura tabela `vehicles` via `customer_id FK -> customers.id`, e no domínio `Vehicle` referenciará apenas `customerId: UUID`.
- **Alternativa considerada:** Agregar `Vehicle` dentro de `Customer` (`domain/model/customer/`). Descartada porque os CRUDs são independentes, o Event Storming trata `Cliente` e `Veículo` com buscas e comandos próprios (CPF/CNPJ vs placa) e evitar coleções no root previne acoplamento e problemas de lazy loading / N+1 no JPA.

### 2. Value Object `Document` para CPF e CNPJ
- **Decisão:** Modelar `Document` (com `DocumentType { CPF, CNPJ }`) em `domain/model/Document.kt`. Ao construir, valida os caracteres permitidos (CPF: dígitos + `.` e `-`; CNPJ: padrão RFB 2026 numérico ou alfanumérico `[A-Z0-9]{12}[0-9]{2}` + `.`, `-`, `/`), normaliza removendo máscara e convertendo para maiúsculas, rejeita sequências de caracteres repetidos e valida os dois dígitos verificadores oficiais de CPF/CNPJ (usando valor ASCII - 48 conforme IN RFB nº 2.229/2024), lançando `IllegalArgumentException` em caso de erro.
- **Alternativa considerada:** Validar CPF/CNPJ apenas via anotação Bean Validation no DTO web. Descartada porque deixaria o domínio anêmico e permitiria criar entidades inválidas fora da borda HTTP.

### 3. Unicidade global de `document` + Soft Delete (`active = false`)
- **Decisão:** Manter `UNIQUE (document)` na tabela inteira de `customers` e controlar exclusão lógica via coluna `active BOOLEAN NOT NULL DEFAULT true`. Consultas (`GET /api/customers`, `GET /api/customers/{id}`), atualizações (`PUT`) e remoções (`DELETE`) operam apenas sobre registros ativos (`active = true`); tentativas de cadastrar ou atualizar com documento pertencente a qualquer registro existente (ativo ou inativo) retornam `409 Conflict`.
- **Alternativa considerada:** Índice único parcial (`WHERE active = true`) permitindo recadastrar o mesmo CPF após soft delete. Descartada no MVP para evitar múltiplos registros históricos para a mesma pessoa/empresa.

### 4. Hierarquia de exceções de domínio e `GlobalExceptionHandler`
- **Decisão:** Criar em `domain/exception/` as classes base abstratas/abertas `DomainException`, `ResourceNotFoundException`, `BusinessConflictException` e `BusinessRuleException` (zero referência a HTTP), mais exceções específicas (`CustomerNotFoundException`, `CustomerDocumentAlreadyExistsException`). Centralizar a tradução HTTP em `web/exception/GlobalExceptionHandler` retornando `ProblemDetail`:
  - `ResourceNotFoundException` -> `404 Not Found`
  - `BusinessConflictException` -> `409 Conflict`
  - `BusinessRuleException` -> `422 Unprocessable Entity`
  - `IllegalArgumentException` / `MethodArgumentNotValidException` -> `400 Bad Request`
  - `Exception` (fallback) -> `500 Internal Server Error`
- **Nota sobre documento inválido:** `Document` lança `IllegalArgumentException` para formato/dígito verificador inválido, resultando em `400 Bad Request` consistente com entradas malformadas na API.

### 5. Validação na borda HTTP + domínio
- **Decisão:** Adicionar `org.springframework.boot:spring-boot-starter-validation` ao `build.gradle.kts` para `@Valid`, `@NotBlank`, `@Email`, `@Size` nos DTOs de request, mantendo as invariantes de negócio (`name`, `email` e `phone` obrigatórios, `Document` válido e formato de e-mail válido) também garantidas no construtor/métodos do `Customer` no domínio.
- **Alternativa considerada:** Sem `spring-boot-starter-validation` (apenas validação manual no domínio). Adicionar Bean Validation melhora a documentação gerada pelo Springdoc OpenAPI e padroniza erros de campo via `MethodArgumentNotValidException`.

### 6. Schema da tabela `customers` e Liquibase
- **Decisão:** Criar `src/main/resources/db/changelog/changes/001-create-customers-table.yaml` e incluí-lo em `db.changelog-master.yaml`:
  - `id UUID PRIMARY KEY` (gerado no domínio e exposto na API)
  - `name VARCHAR(150) NOT NULL`
  - `document VARCHAR(14) NOT NULL UNIQUE`
  - `document_type VARCHAR(4) NOT NULL`
  - `email VARCHAR(150) NOT NULL`
  - `phone VARCHAR(20) NOT NULL`
  - `active BOOLEAN NOT NULL DEFAULT true`
  - `created_at TIMESTAMPTZ NOT NULL`
  - `updated_at TIMESTAMPTZ NOT NULL`
  - Índice composto `idx_customers_active_name` em `(active, name)`; `UNIQUE (document)` já cria índice único automaticamente no PostgreSQL.

### 7. Estrutura de camadas e estratégia de testes por subset
- **Pacotes em `com.grupo54.autorepairshopsystem`:**
  - `domain/model/`: `Customer.kt`, `Document.kt`, `DocumentType.kt`
  - `domain/repository/`: `CustomerRepository.kt`
  - `domain/exception/`: `DomainException.kt`, `ResourceNotFoundException.kt`, `BusinessConflictException.kt`, `BusinessRuleException.kt`, `CustomerExceptions.kt`
  - `application/dto/`: `CustomerCommands.kt`
  - `application/service/`: `CustomerAppService.kt`
  - `infrastructure/persistence/entity/`: `CustomerJpaEntity.kt`
  - `infrastructure/persistence/repository/`: `CustomerJpaRepository.kt`, `CustomerRepositoryImpl.kt`
  - `infrastructure/persistence/mapper/`: `CustomerPersistenceMapper.kt`
  - `config/`: `OpenApiConfig.kt` (criada no PR #8)
  - `web/controller/`: `CustomerController.kt`
  - `web/dto/`: `CustomerWebDtos.kt`
  - `web/exception/`: `GlobalExceptionHandler.kt`
- **Testes:**
  - `domain/`: testes unitários puros JUnit 5 (sem Spring, sem mocks) cobrindo `Document` (CPF/CNPJ válidos, inválidos, máscaras, dígitos repetidos) e `Customer` (criação, atualização, desativação, invariantes).
  - `application/`: testes unitários de `CustomerAppService` usando repositório fake em memória (sem Spring, rápido e idiomático em Kotlin).
  - `integration/`: testes anotados com `@IntegrationTest` validando Liquibase + `CustomerRepositoryImpl` contra PostgreSQL 16 (Testcontainers) e fluxo HTTP ponta a ponta (`MockMvc`) cobrindo CRUD, filtros, erros (`400`, `404`, `409`) e `/v3/api-docs`.

## Risks / Trade-offs

- **Conflito de concorrência na unicidade de `document`** -> A checagem prévia no `CustomerAppService` (`findByDocument`) reduz conflitos comuns (e identifica se o conflito é com cliente inativo), e a constraint `UNIQUE (document)` no PostgreSQL garante integridade em corrida simultânea; `GlobalExceptionHandler` trata `DataIntegrityViolationException` retornando `409 Conflict`.
- **Filtro `GET /api/customers?document=...` com documento malformado** -> Se o parâmetro estiver vazio/em branco, trata como filtro ausente; caso contrário, o valor é validado e normalizado via `Document.of(...)` (CPF/CNPJ com ou sem máscara), retornando `400 Bad Request` quando malformado ou com dígitos verificadores inválidos.
- **Primeiro CRUD define o padrão do time** -> Qualquer desvio da `estrutura-onion.md` será replicado nos próximos CRUDs; os subsets revisáveis permitem validar cada camada no code review antes de avançar para a próxima.

## Migration Plan

1. Adicionar o changeset `001-create-customers-table.yaml` em `src/main/resources/db/changelog/changes/` e registrá-lo em `db.changelog-master.yaml`.
2. Validar execução automática via Liquibase + Hibernate `ddl-auto=validate` no `@IntegrationTest` com PostgreSQL 16 (Testcontainers).
3. Rollback (se necessário antes da existência de FKs): executar rollback via Liquibase (`rollbackCount 1`) utilizando o bloco `rollback` definido em `001-create-customers-table.yaml`, garantindo a remoção tanto da tabela `customers` quanto do registro correspondente em `DATABASECHANGELOG` (para que o changeset possa ser reaplicado sem quebrar `ddl-auto=validate`).
