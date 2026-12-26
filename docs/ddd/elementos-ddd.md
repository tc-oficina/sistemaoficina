# Elementos DDD

## Atores

## Comandos

- `CreateCustomerCommand`, `UpdateCustomerCommand` (contexto Cadastro)
- `CreateVehicleCommand`, `UpdateVehicleCommand` (contexto Cadastro)
- `CreateServiceItemCommand`, `UpdateServiceItemCommand` (contexto Cadastro)

## Eventos de domínio

## Políticas / regras de negócio

- Documento (CPF/CNPJ) válido e globalmente único, inclusive entre clientes inativos.
- Exclusão de cliente é lógica (soft delete) para preservar histórico.
- Placa veicular brasileira válida (padrão antigo ou Mercosul, validação sintática local) e globalmente única, inclusive entre veículos inativos.
- Veículo deve sempre estar vinculado a um cliente ativo (permitida transferência de proprietário no `PUT`); exclusão de veículo é lógica (soft delete) e independente do estado do cliente.
- Serviço do catálogo tem nome globalmente único (sem diferenciar maiúsculas/minúsculas, inclusive entre inativos) e preço maior que zero; exclusão é lógica (soft delete).

## Agregados

- **Customer** (Aggregate Root, contexto Cadastro) — não contém coleção de veículos.
- **Vehicle** (Aggregate Root, contexto Cadastro) — independente de `Customer`, referenciando o proprietário apenas por `customerId: UUID`.
- **ServiceItem** (Aggregate Root, contexto Cadastro) — serviço oferecido pela oficina, sem vínculo com cliente ou veículo.

## Entidades

- `Customer`
- `Vehicle`
- `ServiceItem`

## Objetos de valor

- `Document` (CPF/CNPJ normalizado) e `DocumentType`
- `LicensePlate` (placa brasileira antiga ou Mercosul normalizada em maiúsculas sem hífen)

## Bounded Contexts

- **Cadastro** — clientes, veículos e catálogo de serviços. Fluxos: [crud-clientes.md](../fluxos/crud-clientes.md), [crud-veiculos.md](../fluxos/crud-veiculos.md) e [crud-servicos.md](../fluxos/crud-servicos.md)
