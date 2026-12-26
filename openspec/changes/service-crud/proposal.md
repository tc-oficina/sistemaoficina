# Proposal

## Why

O Tech Challenge exige o CRUD de serviços, e a Ordem de Serviço precisa de um catálogo de serviços com preço para gerar o orçamento automaticamente. Hoje o contexto de **Cadastro** só tem clientes e veículos.

## What Changes

- Modelar `ServiceItem` como Aggregate Root independente no contexto de **Cadastro** (nome, descrição opcional e preço de referência).
- Criar as exceções `ServiceItemNotFoundException` e `ServiceItemNameAlreadyExistsException`, reutilizando a hierarquia base.
- Adicionar a migration `003-create-service-items-table.yaml`, com nome único sem diferenciar maiúsculas/minúsculas e soft delete.
- Implementar persistência JPA, `ServiceItemAppService` e a API REST em `/api/services`, documentada no Swagger.
- Incluir testes unitários e de integração e documentar o fluxo em `docs/fluxos/crud-servicos.md`.

Fora do escopo: inclusão de serviços na OS, tempo médio de execução, peças e insumos, autenticação JWT e reativação de serviço removido.

## Capabilities

### New Capabilities
- `service-management`: gestão do catálogo de serviços da oficina (criação, consulta por ID, listagem com filtro por nome, atualização e exclusão lógica).

### Modified Capabilities
<!-- Nenhuma capability existente está sendo modificada. -->

## Impact

- **Código-fonte**: novas classes em `domain/`, `application/`, `infrastructure/persistence/` e `web/`.
- **Banco de dados**: nova tabela `service_items`.
- **Documentação**: `docs/fluxos/crud-servicos.md` e documentos de `docs/ddd/`.
