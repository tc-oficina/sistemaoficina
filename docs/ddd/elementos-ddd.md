# Elementos DDD

## Atores

## Comandos

- `CreateCustomerCommand`, `UpdateCustomerCommand` (contexto Cadastro)
- `CreateVehicleCommand`, `UpdateVehicleCommand` (contexto Cadastro)

## Eventos de domínio

## Políticas / regras de negócio

- Documento (CPF/CNPJ) válido e globalmente único, inclusive entre clientes inativos.
- Exclusão de cliente é lógica (soft delete) para preservar histórico.
- Placa veicular brasileira válida (padrão antigo ou Mercosul, validação sintática local) e globalmente única, inclusive entre veículos inativos.
- Veículo deve sempre estar vinculado a um cliente ativo (permitida transferência de proprietário no `PUT`); exclusão de veículo é lógica (soft delete) e independente do estado do cliente.

## Agregados

- **Customer** (Aggregate Root, contexto Cadastro) — não contém coleção de veículos.
- **Vehicle** (Aggregate Root, contexto Cadastro) — independente de `Customer`, referenciando o proprietário apenas por `customerId: UUID`.

## Entidades

- `Customer`
- `Vehicle`

## Objetos de valor

- `Document` (CPF/CNPJ normalizado) e `DocumentType`
- `LicensePlate` (placa brasileira antiga ou Mercosul normalizada em maiúsculas sem hífen)

## Bounded Contexts

- **Cadastro** — clientes e veículos. Fluxos: [crud-clientes.md](../fluxos/crud-clientes.md) e [crud-veiculos.md](../fluxos/crud-veiculos.md)
