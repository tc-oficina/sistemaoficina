# Tasks

## 1. Subset 1 — Domínio (`domain/`) e Testes Unitários

- [x] 1.1 Criar as exceções base de domínio (`DomainException`, `ResourceNotFoundException`, `BusinessConflictException`, `BusinessRuleException`) e as exceções específicas de cliente (`CustomerNotFoundException`, `CustomerDocumentAlreadyExistsException`) em `domain/exception/` sem dependências de Spring/HTTP, verificando compilação via `./gradlew compileKotlin`
- [x] 1.2 Implementar o Value Object `Document` e o enum `DocumentType` (`CPF`, `CNPJ`) em `domain/model/` com normalização de máscara e validação dos dígitos verificadores de CPF (11 dígitos) e CNPJ (14 dígitos), verificando cobertura de cenários válidos e inválidos (máscara, tamanho incorreto, dígitos repetidos, dígito verificador inválido) via testes unitários em `DocumentTest` (`./gradlew test`)
- [x] 1.3 Implementar o Aggregate Root `Customer` em `domain/model/Customer.kt` (campos `id`, `name`, `document`, `email`, `phone`, `active`, `createdAt`, `updatedAt`, métodos `update(...)` e `deactivate()`) e o contrato `CustomerRepository` em `domain/repository/CustomerRepository.kt`, verificando invariantes de criação, atualização e soft delete via testes unitários em `CustomerTest` (`./gradlew test`)

## 2. Subset 2 — Migration Liquibase, Persistência JPA (`infrastructure/persistence/`) e Testes de Integração

- [x] 2.1 Criar o changeset Liquibase `src/main/resources/db/changelog/changes/001-create-customers-table.yaml` (PK `UUID`, `document VARCHAR(14) UNIQUE`, `document_type`, `email`, `phone`, `active BOOLEAN DEFAULT true`, `created_at`, `updated_at`) e registrá-lo em `db.changelog-master.yaml`, verificando aplicação limpa no banco via `./gradlew integrationTest`
- [x] 2.2 Implementar `CustomerJpaEntity`, `CustomerJpaRepository`, `CustomerPersistenceMapper` e `CustomerRepositoryImpl` em `infrastructure/persistence/` (incluindo buscas por ID ativo, unicidade global por documento e filtros de listagem por documento/nome em clientes ativos), verificando mapeamento e queries reais contra PostgreSQL 16 (Liquibase + `ddl-auto=validate`) via `@IntegrationTest` em `CustomerRepositoryIntegrationTest` (`./gradlew integrationTest`)

## 3. Subset 3 — Camada de Aplicação (`application/`) e Testes Unitários

- [x] 3.1 Criar `CustomerCommands` (`CreateCustomerCommand`, `UpdateCustomerCommand`, `CustomerFilter`) em `application/dto/` e implementar `CustomerAppService` em `application/service/` com `@Service` e `@Transactional`, orquestrando criação, busca por ID ativo, listagem com filtros, atualização com checagem de unicidade global e soft delete, verificando compilação via `./gradlew compileKotlin`
- [x] 3.2 Criar testes unitários de `CustomerAppService` em `application/service/CustomerAppServiceTest.kt` utilizando repositório fake em memória (sem Spring), cobrindo fluxos de sucesso, `404` (`CustomerNotFoundException` para ID inexistente ou inativo) e `409` (`CustomerDocumentAlreadyExistsException` para documento duplicado em ativo ou inativo no create e update), verificando execução verde via `./gradlew test`

## 4. Subset 4 — Camada Web, Validação, Swagger (`web/` + `infrastructure/config/`) e Testes de Integração

- [x] 4.1 Adicionar `org.springframework.boot:spring-boot-starter-validation` ao `build.gradle.kts` e implementar `GlobalExceptionHandler` em `web/exception/GlobalExceptionHandler.kt` traduzindo exceções de domínio, Bean Validation (`MethodArgumentNotValidException`), `IllegalArgumentException`, conflitos de integridade e fallback `500` para `ProblemDetail`, verificando compilação via `./gradlew compileKotlin`
- [x] 4.2 Usar a `OpenApiConfig` de `config/OpenApiConfig.kt` (criada no PR #8) e implementar os DTOs `CustomerWebDtos.kt` (com `@Valid`/Bean Validation e `@Schema`) e `CustomerController.kt` (`/api/customers` com `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` anotados com `@Tag`, `@Operation`, `@ApiResponses`), verificando compilação via `./gradlew compileKotlin`
- [x] 4.3 Criar testes de integração ponta a ponta em `integration/CustomerControllerIntegrationTest.kt` (`@IntegrationTest` + `MockMvc`) cobrindo CRUD completo, normalização de CPF/CNPJ, filtros `?document=` e `?name=`, soft delete, códigos de erro (`400`, `404`, `409` em `ProblemDetail`) e disponibilidade da documentação em `/v3/api-docs`, verificando execução verde via `./gradlew integrationTest`

## 5. Subset 5 — Documentação do Fluxo, DDD e Verificação Final

- [x] 5.1 Criar `docs/fluxos/crud-clientes.md` documentando o fluxo do CRUD de clientes (diagrama Mermaid de arquitetura/sequência, regras de validação CPF/CNPJ, soft delete e tabela de endpoints/erros) e atualizar `docs/ddd/elementos-ddd.md`, `docs/ddd/linguagem-ubiqua.md` e `docs/ddd/documentacao-vs-codigo.md` com o Bounded Context `Cadastro` (`Customer`, `Document`), verificando consistência dos links e referências com o código implementado
- [x] 5.2 Executar a suíte completa de testes unitários e de integração (`./gradlew test integrationTest`) e confirmar que todos os testes passam sem falhas e com cobertura do domínio de clientes atendendo ao critério mínimo (>= 80%)
