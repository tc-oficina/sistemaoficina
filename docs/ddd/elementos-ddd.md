# Elementos DDD

## Atores

## Comandos

- `CreateCustomerCommand`, `UpdateCustomerCommand` (contexto Cadastro)

## Eventos de domínio

## Políticas / regras de negócio

- Documento (CPF/CNPJ) válido e globalmente único, inclusive entre clientes inativos.
- Exclusão de cliente é lógica (soft delete) para preservar histórico.

## Agregados

- **Customer** (Aggregate Root, contexto Cadastro) — não contém veículos; `Vehicle` referenciará `customerId`.

## Entidades

- `Customer`

## Objetos de valor

- `Document` (CPF/CNPJ normalizado) e `DocumentType`

## Bounded Contexts

- **Cadastro** — clientes (e, futuramente, veículos). Fluxo: [crud-clientes.md](../fluxos/crud-clientes.md)
