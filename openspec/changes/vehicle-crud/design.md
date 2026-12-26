# Design

## Context

Ver `proposal.md` para motivação e escopo. O repositório já possui o CRUD de clientes implementado (`customer-crud`) estabelecendo a Onion Architecture concreta (`domain`, `application`, `infrastructure`, `web`), as exceções base em `domain/exception/`, `GlobalExceptionHandler` com `ProblemDetail`, `OpenApiConfig`, `spring.jpa.hibernate.ddl-auto=validate`, `spring.jpa.open-in-view=false`, Liquibase (`001-create-customers-table.yaml` com `customers.id` do tipo `UUID`) e a infraestrutura de `@IntegrationTest` com Testcontainers/PostgreSQL 16.

## Goals / Non-Goals

**Goals:**
- Expandir o Bounded Context **Cadastro** com o segundo Aggregate Root (`Vehicle`) mantendo baixo acoplamento com `Customer` e zero dependências de framework no núcleo de domínio.
- Isolar a normalização e validação de placa brasileira (padrão antigo e Mercosul) e invariantes de `Vehicle` no domínio puro em Kotlin, garantindo cobertura unitária >= 80%.
- Garantir integridade relacional via FK `vehicles.customer_id -> customers.id` e unicidade global de placa no PostgreSQL via Liquibase, sem expor dados pessoais sensíveis do cliente (CPF/CNPJ) nos endpoints de veículo.
- Entregar em subsets pequenos e revisáveis com testes em cada subset.

**Non-Goals:**
- Validação externa de placas em APIs de órgãos de trânsito (Senatran/DETRAN) ou birôs pagos (fica fora do MVP).
- Autenticação/autorização JWT (será tratada em change dedicada de segurança).
- Embutir objeto completo ou dados pessoais (CPF/CNPJ) do cliente no payload de `VehicleResponse`.
- Fluxo de reativação de veículo desativado, cascata automática ao desativar `Customer` ou paginação avançada.

## Decisions

### 1. Fronteira do agregado de Cadastro: `Vehicle` como Aggregate Root separado de `Customer`
- **Decisão:** `Vehicle` é modelado como Aggregate Root independente em `domain/model/Vehicle.kt`, referenciando o proprietário exclusivamente por `customerId: UUID`. `Customer` permanece sem coleção `List<Vehicle>`.
- **Motivação:** Não existe invariante transacional entre cliente e lista de veículos (ex.: limite de veículos por cliente). Como a Onion Architecture converte `JpaEntity -> Domain` dentro do repositório e `spring.jpa.open-in-view=false`, manter `List<Vehicle>` em `Customer` forçaria carregamento implícito/N+1 em consultas de clientes. Consultas cruzadas são resolvidas explicitamente por caso de uso (`GET /api/customers/{id}/vehicles` e `GET /api/vehicles?customerId=...`).
- **Alternativa considerada:** Agregar `List<Vehicle>` dentro de `Customer`. Descartada pelo acoplamento de escrita, risco de N+1 e aumento de complexidade nos mappers.

### 2. Value Object `LicensePlate` (padrão antigo + Mercosul, validação local)
- **Decisão:** Modelar `LicensePlate` em `domain/model/LicensePlate.kt` (sem enum obrigatório de tipo ou com `LicensePlateType { OLD, MERCOSUL }` somente se útil internamente — manter simples com `value: String`). Ao construir via `LicensePlate.of(raw)`:
  - Faz `trim()`, valida que só contém caracteres permitidos (`A-Z`, `a-z`, `0-9`, `-`), converte para maiúsculas e remove `-`.
  - Valida contra `^[A-Z]{3}[0-9]{4}$` (antigo) ou `^[A-Z]{3}[0-9][A-Z][0-9]{2}$` (Mercosul), lançando `IllegalArgumentException` (mapeado para `400 Bad Request` no `GlobalExceptionHandler`).
- **Motivação:** Placas brasileiras não possuem dígito verificador matemático (Resolução CONTRAN nº 969/2022) e a API da Senatran é restrita a órgãos conveniados. A validação sintática local no VO garante consistência no domínio sem dependências externas.
- **Alternativa considerada:** Integrar com API externa paga de consulta de placas ou validar apenas com `@Pattern` no controller. Descartadas por custo/dependência externa no MVP e por evitar domínio anêmico.

### 3. Campos de `Vehicle`, ciclo de vida e transferência de proprietário
- **Decisão:** Manter os atributos alinhados ao enunciado do Tech Challenge: `id: UUID`, `customerId: UUID`, `licensePlate: LicensePlate`, `brand: String` (max 100), `model: String` (max 100), `year: Int` (`1900..Year.now().value + 1`), `active: Boolean`, `createdAt: Instant`, `updatedAt: Instant`.
  - `POST /api/vehicles` e `PUT /api/vehicles/{id}` validam via `CustomerRepository.findActiveById(customerId)` que o cliente proprietário existe e está ativo (`CustomerNotFoundException` → `404`).
  - `PUT /api/vehicles/{id}` permite alterar `customerId` (transferência de veículo para outro cliente ativo).
  - `DELETE /api/vehicles/{id}` executa soft delete independente (`active = false`), preservando histórico de OS sem alterar o cliente; `UNIQUE(license_plate)` cobre ativos e inativos (`VehicleLicensePlateAlreadyExistsException` → `409 Conflict`).
- **Alternativa considerada:** Tornar `customerId` imutável após criação ou cascatear soft delete de cliente para veículos. Descartadas porque venda de veículo entre clientes da oficina é cenário real e manter veículos intactos preserva histórico de OS.

### 4. Contrato REST e privacidade (minimização de dados)
- **Decisão:**
  - `VehicleController` em `/api/vehicles`: `POST`, `GET` (filtros `?plate=`, `?customerId=`, `?brand=`, `?model=`), `GET /{id}`, `PUT /{id}`, `DELETE /{id}`.
  - Sub-recurso de leitura `GET /api/customers/{id}/vehicles` (no `CustomerController` ou em `VehicleController` com mapeamento explícito; delega para `VehicleAppService.listByCustomerId(customerId)`).
  - `VehicleResponse` retorna `id`, `customerId`, `licensePlate`, `brand`, `model`, `year`, `active`, `createdAt`, `updatedAt` — **nunca** inclui CPF/CNPJ ou dados pessoais do cliente.
- **Alternativa considerada:** Criar rotas compostas (`/api/vehicles-with-customer`) ou embutir objeto `Customer` com `document` no `VehicleResponse`. Descartadas por violarem padrão RESTful e exporem dado pessoal sensível (LGPD) desnecessariamente.

### 5. Schema da tabela `vehicles` e Liquibase
- **Decisão:** Criar `src/main/resources/db/changelog/changes/002-create-vehicles-table.yaml` e registrá-lo em `db.changelog-master.yaml`:
  - `id UUID PRIMARY KEY NOT NULL`
  - `customer_id UUID NOT NULL` com `FOREIGN KEY (customer_id) REFERENCES customers(id)` (`fk_vehicles_customer`)
  - `license_plate VARCHAR(7) NOT NULL UNIQUE` (`uk_vehicles_license_plate`)
  - `brand VARCHAR(100) NOT NULL`
  - `model VARCHAR(100) NOT NULL`
  - `year INTEGER NOT NULL`
  - `active BOOLEAN NOT NULL DEFAULT true`
  - `created_at TIMESTAMP WITH TIME ZONE NOT NULL`
  - `updated_at TIMESTAMP WITH TIME ZONE NOT NULL`
  - Índice `idx_vehicles_customer_active` em `(customer_id, active)` para acelerar `GET /api/customers/{id}/vehicles` e filtro `?customerId=`.
- **Nota sobre JPA (`VehicleJpaEntity`):** Mapear `customerId: UUID` diretamente na coluna `customer_id` (sem `@ManyToOne`), mantendo o mapeamento simples, sem proxies Hibernate e totalmente alinhado a `open-in-view=false`.

### 6. Estrutura de camadas e estratégia de testes
- **Pacotes em `com.grupo54.autorepairshopsystem`:**
  - `domain/model/`: `Vehicle.kt`, `LicensePlate.kt`
  - `domain/repository/`: `VehicleRepository.kt`
  - `domain/exception/`: `VehicleExceptions.kt` (`VehicleNotFoundException`, `VehicleLicensePlateAlreadyExistsException`)
  - `application/dto/`: `VehicleCommands.kt` (`CreateVehicleCommand`, `UpdateVehicleCommand`, `VehicleFilter`)
  - `application/service/`: `VehicleAppService.kt` (injeta `VehicleRepository` e `CustomerRepository`)
  - `infrastructure/persistence/entity/`: `VehicleJpaEntity.kt`
  - `infrastructure/persistence/repository/`: `VehicleJpaRepository.kt`, `VehicleRepositoryImpl.kt`
  - `infrastructure/persistence/mapper/`: `VehiclePersistenceMapper.kt`
  - `web/controller/`: `VehicleController.kt` (e rota `GET /api/customers/{id}/vehicles` no `CustomerController` ou `VehicleController`)
  - `web/dto/`: `VehicleWebDtos.kt` (`VehicleRequest`, `VehicleResponse`)
- **Testes:**
  - `domain/`: testes unitários puros JUnit 5 (`LicensePlateTest`, `VehicleTest`).
  - `application/`: testes unitários puros (`VehicleAppServiceTest`) usando repositórios fake em memória para `VehicleRepository` e `CustomerRepository`.
  - `integration/`: `@IntegrationTest` com PostgreSQL 16 (Testcontainers) em `VehicleRepositoryIntegrationTest` e `VehicleControllerIntegrationTest` (`MockMvc` + `/v3/api-docs`).

## Risks / Trade-offs

- **Concorrência na unicidade de `license_plate`** → A checagem prévia em `VehicleAppService` reduz conflitos comuns e a constraint `uk_vehicles_license_plate` no PostgreSQL garante integridade em corrida simultânea (`GlobalExceptionHandler` já trata `DataIntegrityViolationException` → `409`).
- **Veículo ativo vinculado a cliente posteriormente desativado** → Como o soft delete de `Customer` não faz cascata em `vehicles`, um veículo pode permanecer ativo enquanto o dono está inativo; `GET /api/customers/{id}/vehicles` retorna `404` para cliente inativo, enquanto `GET /api/vehicles/{id}` continua exibindo o veículo e seu histórico. Se no futuro a regra de OS exigir bloquear OS para cliente inativo, a checagem ocorrerá no serviço de OS.
- **Filtro `?plate=` com placa malformada** → Tratar de forma consistente com `CustomerAppService` (`?document=`): string em branco é ignorada como filtro ausente; valor preenchido é validado/normalizado por `LicensePlate.of(...)`, retornando `400 Bad Request` se malformado.

## Migration Plan

1. Adicionar o changeset `002-create-vehicles-table.yaml` em `src/main/resources/db/changelog/changes/` e incluí-lo em `db.changelog-master.yaml`.
2. Validar execução automática via Liquibase + Hibernate `ddl-auto=validate` no `@IntegrationTest` com PostgreSQL 16 (Testcontainers).
3. Rollback (antes da existência de FKs de Ordens de Serviço apontando para `vehicles`): executar rollback via Liquibase (`rollbackCount 1`) utilizando o bloco `rollback` definido em `002-create-vehicles-table.yaml`, garantindo a remoção tanto da tabela `vehicles` quanto do registro correspondente em `DATABASECHANGELOG` (para que o changeset possa ser reaplicado sem quebrar `ddl-auto=validate`).
