# Proposal

## Why

O sistema da oficina mecânica precisa de um cadastro confiável de clientes identificados por CPF ou CNPJ como base para os fluxos de veículos e Ordens de Serviço, eliminando controles manuais e perda de histórico. Além disso, por ser o primeiro CRUD real implementado no repositório, esta mudança estabelece a referência viva da Onion Architecture (exceções base de domínio, tratamento HTTP padronizado, migrations Liquibase, Swagger e estratégia de testes) que os demais recursos seguirão.

## What Changes

- Modelar o agregado `Customer` (separado do agregado `Vehicle`, que o referenciará por `customerId`) e o Value Object `Document` no domínio puro em Kotlin, com normalização e validação de dígitos verificadores de CPF (11 dígitos) e CNPJ (14 dígitos).
- Criar as exceções base de domínio (`DomainException`, `ResourceNotFoundException`, `BusinessConflictException`, `BusinessRuleException`) e exceções específicas de cliente.
- Adicionar migration Liquibase para a tabela `customers` com PK `UUID`, unicidade global em `document`, suporte a soft delete (`active`) e timestamps de auditoria (`created_at`, `updated_at`).
- Implementar a camada de persistência JPA (`CustomerJpaEntity`, `CustomerJpaRepository`, `CustomerPersistenceMapper`, `CustomerRepositoryImpl`).
- Implementar a camada de aplicação (`CustomerCommands`, `CustomerAppService`) com operações de criação, listagem/busca (incluindo filtro por CPF/CNPJ e nome), detalhamento por ID, atualização e exclusão lógica (`active = false`).
- Expor API REST em `/api/customers` com validação de entrada (`spring-boot-starter-validation`), tratamento centralizado de erros (`GlobalExceptionHandler` com `ProblemDetail`) e documentação OpenAPI/Swagger (`OpenApiConfig` e anotações nos controllers e DTOs).
- Incluir cobertura de testes unitários (domínio e aplicação) e de integração (`@IntegrationTest` com Testcontainers/PostgreSQL) organizados por subset revisável.
- Documentar o fluxo do CRUD de clientes (`docs/fluxos/crud-clientes.md`) e atualizar os documentos DDD (`docs/ddd/elementos-ddd.md`, `docs/ddd/linguagem-ubiqua.md` e `docs/ddd/documentacao-vs-codigo.md`) para refletir o contexto de Cadastro.

## Capabilities

### New Capabilities
- `customer-management`: Gestão completa de clientes (criação, consulta por ID e listagem com filtros por documento/nome, atualização e exclusão lógica via soft delete), validação e unicidade de CPF/CNPJ, e contrato REST documentado em OpenAPI/Swagger.

### Modified Capabilities
<!-- Nenhuma capability existente está sendo modificada. -->

## Impact

- **Código-fonte (`src/main/kotlin/com/grupo54/autorepairshopsystem/`)**: criação das camadas `domain/`, `application/`, `infrastructure/` e `web/` seguindo a Onion Architecture.
- **Banco de dados (`src/main/resources/db/changelog/`)**: inclusão do primeiro changeset Liquibase (`001-create-customers-table.yaml`) registrado em `db.changelog-master.yaml`.
- **Dependências (`build.gradle.kts`)**: adição de `org.springframework.boot:spring-boot-starter-validation` para validação declarativa de payloads HTTP (`@Valid`).
- **Testes (`src/test/kotlin/com/grupo54/autorepairshopsystem/`)**: testes unitários em `domain/` e `application/` (`make test`) e testes de integração em `integration/` (`make test-integration`).
- **Documentação (`docs/`)**: criação de `docs/fluxos/crud-clientes.md` e preenchimento inicial da documentação DDD para o contexto de Cadastro.
