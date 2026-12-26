# Proposal

## Why

O sistema da oficina mecânica precisa de um cadastro de veículos vinculados aos clientes já registrados para habilitar o fluxo de abertura e acompanhamento de Ordens de Serviço e preservar o histórico de manutenções por veículo. Completar o contexto de **Cadastro** com o CRUD de veículos segue o mesmo padrão da Onion Architecture estabelecido em `customer-crud`, garantindo validação de placa brasileira (antiga e Mercosul), integridade relacional e cobertura de testes automatizados.

## What Changes

- Modelar `Vehicle` como Aggregate Root independente no contexto de **Cadastro** (separado de `Customer`, referenciando o proprietário apenas por `customerId: UUID`) e o Value Object `LicensePlate` em Kotlin puro, com normalização e validação sintática dos padrões brasileiro antigo (`LLLNNNN`) e Mercosul (`LLLNLNN`). Validação em API externa (Senatran/DETRAN) permanece fora do escopo do MVP.
- Criar as exceções específicas de domínio de veículo (`VehicleNotFoundException`, `VehicleLicensePlateAlreadyExistsException`) reutilizando a hierarquia base em `domain/exception/`.
- Adicionar migration Liquibase (`002-create-vehicles-table.yaml`) criando a tabela `vehicles` com PK `UUID`, FK `customer_id -> customers(id)`, unicidade global em `license_plate`, suporte a soft delete (`active`), timestamps de auditoria (`created_at`, `updated_at`) e índice em `(customer_id, active)`.
- Implementar a persistência JPA (`VehicleJpaEntity`, `VehicleJpaRepository`, `VehiclePersistenceMapper`, `VehicleRepositoryImpl`).
- Implementar a camada de aplicação (`VehicleCommands`, `VehicleAppService`) com operações de criação, consulta por ID ativo, listagem com filtros (`plate`, `customerId`, `brand`, `model`), listagem de veículos ativos por cliente, atualização (incluindo transferência de proprietário para outro cliente ativo) e exclusão lógica independente (`active = false`).
- Expor API REST em `/api/vehicles` (CRUD completo) e `GET /api/customers/{id}/vehicles` (sub-recurso de leitura de veículos de um cliente ativo), sem expor dados sensíveis do cliente (como CPF/CNPJ) nas respostas de veículo, com validação de entrada (`@Valid`) e documentação OpenAPI/Swagger.
- Incluir testes unitários puros (domínio e aplicação) e testes de integração (`@IntegrationTest` com Testcontainers/PostgreSQL e `MockMvc`), organizados em subsets incrementais revisáveis.
- Documentar o fluxo do CRUD de veículos em `docs/fluxos/crud-veiculos.md` e atualizar `docs/ddd/elementos-ddd.md`, `docs/ddd/linguagem-ubiqua.md` e `docs/ddd/documentacao-vs-codigo.md`.

## Capabilities

### New Capabilities
- `vehicle-management`: Gestão completa de veículos da oficina (criação vinculada a cliente ativo, consulta por ID, listagem com filtros por placa/cliente/marca/modelo, listagem de veículos de um cliente, atualização com possibilidade de transferência de proprietário e exclusão lógica via soft delete), validação e unicidade global de placa brasileira (antiga e Mercosul) e contrato REST documentado em OpenAPI/Swagger.

### Modified Capabilities
<!-- Nenhuma capability existente está sendo modificada. -->

## Impact

- **Código-fonte (`src/main/kotlin/com/grupo54/autorepairshopsystem/`)**: novas classes nas camadas `domain/`, `application/`, `infrastructure/persistence/` e `web/` seguindo a Onion Architecture; adição do endpoint `GET /api/customers/{id}/vehicles` (no `CustomerController` ou controller dedicado de veículos).
- **Banco de dados (`src/main/resources/db/changelog/`)**: novo changeset Liquibase `002-create-vehicles-table.yaml` registrado em `db.changelog-master.yaml`.
- **Testes (`src/test/kotlin/com/grupo54/autorepairshopsystem/`)**: testes unitários em `domain/` e `application/` (`./gradlew test`) e testes de integração em `integration/` (`./gradlew integrationTest`).
- **Documentação (`docs/`)**: criação de `docs/fluxos/crud-veiculos.md` e atualização da documentação DDD (`elementos-ddd.md`, `linguagem-ubiqua.md`, `documentacao-vs-codigo.md`).
