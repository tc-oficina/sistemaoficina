# Design

## Context

Ver `proposal.md` para motivação e escopo. Segue o padrão de `customer-crud` e `vehicle-crud`: Onion Architecture, `ProblemDetail`, Liquibase e soft delete.

## Goals / Non-Goals

**Goals:**
- Oferecer o catálogo de serviços que a Ordem de Serviço vai usar para montar o orçamento.
- Manter o domínio em Kotlin puro, com cobertura >= 80%.

**Non-Goals:**
- Item de serviço dentro da OS, tempo médio de execução, peças e insumos, JWT e reativação.

## Decisions

### 1. Nome `ServiceItem` no código e `/api/services` na API
- **Decisão:** usar `ServiceItem` no código, como previsto em `docs/arquitetura/estrutura-onion.md`, e o recurso `/api/services`.
- **Alternativa considerada:** `Service`. Descartada por confundir com `@Service` e os `*AppService`.

### 2. Preço como `BigDecimal` / `NUMERIC(10, 2)`
- **Decisão:** preço maior que zero, com 2 casas decimais. Valores com mais casas são rejeitados com `400`, sem arredondamento silencioso.
- **Alternativa considerada:** `Double`. Descartada por erros de arredondamento em valores monetários.
- **Nota para a OS:** o preço do catálogo é uma referência. A OS deve guardar o preço no momento do orçamento, para que mudanças no catálogo não alterem orçamentos antigos.

### 3. Unicidade global do nome
- **Decisão:** nome único sem diferenciar maiúsculas/minúsculas, incluindo inativos, garantido pelo índice único `uk_service_items_name` em `UPPER(name)`. Mesmo critério de documento e placa → `409`.
- **Alternativa considerada:** permitir nomes repetidos. Descartada por gerar ambiguidade na escolha do serviço na OS.

### 4. Tempo estimado fora do cadastro
- **Decisão:** não incluir tempo estimado. O enunciado pede o tempo médio de **execução**, que será calculado a partir das OS.

### 5. Schema da tabela `service_items`
- `id UUID PRIMARY KEY`, `name VARCHAR(100) NOT NULL`, `description VARCHAR(500)`, `price NUMERIC(10, 2) NOT NULL`, `active BOOLEAN NOT NULL DEFAULT true`, `created_at` e `updated_at TIMESTAMP WITH TIME ZONE NOT NULL`.

## Risks / Trade-offs

- **Nome de serviço removido fica reservado** → recadastrar retorna `409`, avisando que o serviço está inativo. Mesmo comportamento de clientes e veículos.
- **Concorrência no cadastro do mesmo nome** → o índice único garante a integridade, e o `GlobalExceptionHandler` responde `409`.

## Migration Plan

1. Adicionar `003-create-service-items-table.yaml` e registrá-lo em `db.changelog-master.yaml`.
2. Validar via Liquibase + `ddl-auto=validate` no `@IntegrationTest`.
3. Rollback (antes da existência de FKs de Ordens de Serviço): rollback via Liquibase (`rollbackCount 1`), usando o bloco `rollback` do changeset.
